"""Create three SVG graphs from the benchmark CSV files (Python standard library only)."""

import csv
import math
from html import escape
from pathlib import Path


ROOT = Path(__file__).resolve().parent
ASSETS = ROOT / "assets"
SIZES = [1000, 10000, 100000, 500000]
PATTERNS = ["Random", "Sorted", "Reverse sorted", "Duplicate-heavy"]
ALGORITHMS = ["Introsort", "Quick sort", "Heap sort", "Merge sort"]
COLORS = ["#2563eb", "#e07628", "#169c77", "#b04ac9"]
W, H = 1050, 620
LEFT, RIGHT, TOP, BOTTOM = 92, 35, 125, 105
PW, PH = W - LEFT - RIGHT, H - TOP - BOTTOM


def read_csv(name):
    with (ASSETS / name).open(newline="", encoding="utf-8") as file:
        return list(csv.DictReader(file))


def text(x, y, value, size=15, anchor="middle", color="#263245", weight="normal"):
    return (f'<text x="{x}" y="{y}" text-anchor="{anchor}" fill="{color}" '
            f'font-size="{size}" font-weight="{weight}">{escape(str(value))}</text>')


def base(title, subtitle):
    parts = [f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}">',
             '<rect width="100%" height="100%" fill="#ffffff"/>',
             text(LEFT, 42, title, 24, "start", weight="bold"),
             text(LEFT, 68, subtitle, 14, "start", "#586579")]
    return parts


def legend(parts, names):
    for index, name in enumerate(names):
        x = LEFT + index * 220
        parts.append(f'<rect x="{x}" y="88" width="15" height="15" rx="3" fill="{COLORS[index]}"/>')
        parts.append(text(x + 22, 101, name, 14, "start"))


def axes(parts, y_ticks, y_coord, y_title):
    for tick in y_ticks:
        y = y_coord(tick)
        parts.append(f'<line x1="{LEFT}" y1="{y:.1f}" x2="{W - RIGHT}" y2="{y:.1f}" stroke="#e1e7ef"/>')
        parts.append(text(LEFT - 12, y + 5, f"{tick:g}", 13, "end", "#586579"))
    parts.append(f'<line x1="{LEFT}" y1="{TOP}" x2="{LEFT}" y2="{TOP + PH}" stroke="#8090a3"/>')
    parts.append(f'<line x1="{LEFT}" y1="{TOP + PH}" x2="{W - RIGHT}" y2="{TOP + PH}" stroke="#8090a3"/>')
    parts.append(f'<text transform="translate(26 {TOP + PH / 2}) rotate(-90)" text-anchor="middle" fill="#263245" font-size="15">{escape(y_title)}</text>')


def save(parts, name):
    parts.append('</svg>')
    (ASSETS / name).write_text("\n".join(parts), encoding="utf-8")


def write_table(name, header, rows):
    with (ASSETS / name).open("w", newline="", encoding="utf-8") as file:
        writer = csv.writer(file)
        writer.writerow(header)
        writer.writerows([[f"{value:.3f}" if isinstance(value, float) else value for value in row]
                          for row in rows])


def log_axis(values):
    floor = math.floor(math.log10(min(values)))
    ceiling = math.ceil(math.log10(max(values)))
    if floor == ceiling:
        ceiling += 1
    ticks = [10 ** exponent for exponent in range(floor, ceiling + 1)]

    def position(value):
        return TOP + PH * (ceiling - math.log10(value)) / (ceiling - floor)

    return ticks, position


def line_chart(filename, title, subtitle, series, y_title):
    all_values = [value for row in series.values() for value in row]
    ticks, y = log_axis(all_values)
    parts = base(title, subtitle)
    legend(parts, list(series))
    axes(parts, ticks, y, y_title)
    xs = [LEFT + PW * index / (len(SIZES) - 1) for index in range(len(SIZES))]
    for x, size in zip(xs, SIZES):
        parts.append(text(x, TOP + PH + 28, f"{size:,}", 14))
    parts.append(text(LEFT + PW / 2, H - 28, "Input size (elements)", 15))
    for index, (name, values) in enumerate(series.items()):
        points = " ".join(f"{x:.1f},{y(value):.1f}" for x, value in zip(xs, values))
        parts.append(f'<polyline points="{points}" fill="none" stroke="{COLORS[index]}" stroke-width="3"/>')
        for x, value in zip(xs, values):
            parts.append(f'<circle cx="{x:.1f}" cy="{y(value):.1f}" r="5" fill="{COLORS[index]}"/>')
    parts.append(text(W - RIGHT, H - 28, "Log runtime scale", 12, "end", "#586579"))
    save(parts, filename)


def bar_chart(filename, title, subtitle, categories, series, y_title):
    maximum = math.ceil(max(value for values in series.values() for value in values) / 50) * 50
    maximum = max(maximum, 50)
    parts = base(title, subtitle)
    legend(parts, list(series))
    axes(parts, list(range(0, maximum + 1, 50)),
         lambda value: TOP + PH * (1 - value / maximum), y_title)
    group_width = PW / len(categories)
    bar_width = group_width / (len(series) + 1.5)
    for group, category in enumerate(categories):
        center = LEFT + group_width * (group + 0.5)
        for index, values in enumerate(series.values()):
            value = values[group]
            x = center + (index - (len(series) - 1) / 2) * bar_width
            y = TOP + PH * (1 - value / maximum)
            parts.append(f'<rect x="{x - bar_width * .45:.1f}" y="{y:.1f}" '
                         f'width="{bar_width * .9:.1f}" height="{TOP + PH - y:.1f}" '
                         f'fill="{COLORS[index]}"/>')
        parts.append(text(center, TOP + PH + 28, category, 14))
    parts.append(text(LEFT + PW / 2, H - 28, "Input pattern", 15))
    save(parts, filename)


def main():
    comparison = read_csv("benchmark_results.csv")
    cutoff = read_csv("cutoff_results.csv")
    lookup = {(int(row["size"]), row["pattern"], row["algorithm"]): float(row["median_ms"])
              for row in comparison}
    cutoff_lookup = {(int(row["size"]), row["pattern"], int(row["cutoff"])): float(row["median_ms"])
                     for row in cutoff}

    random_by_size = {algorithm: [lookup[size, "Random", algorithm] for size in SIZES]
                      for algorithm in ALGORITHMS}
    write_table("random_by_size.csv", ["size"] + ALGORITHMS,
                [[size] + [random_by_size[algorithm][index] for algorithm in ALGORITHMS]
                 for index, size in enumerate(SIZES)])
    line_chart("random_by_size.svg", "Sorting algorithms on random input",
               "Median of seven runs at each size",
               random_by_size, "Median time (ms)")

    comparison_50k = {algorithm: [lookup[50000, pattern, algorithm] for pattern in PATTERNS]
                      for algorithm in ALGORITHMS}
    write_table("comparison_50k.csv", ["pattern"] + ALGORITHMS,
                [[pattern] + [comparison_50k[algorithm][index] for algorithm in ALGORITHMS]
                 for index, pattern in enumerate(PATTERNS)])
    bar_chart("comparison_50k.svg", "Sorting algorithms at 50,000 elements",
              "Median of seven runs for each input pattern",
              PATTERNS, comparison_50k, "Median time (ms)")

    cutoff_by_pattern = {
        f"Cutoff {value}": [sum(cutoff_lookup[size, pattern, value] for size in SIZES) / len(SIZES)
                            for pattern in PATTERNS]
        for value in [8, 16, 32, 64]
    }
    write_table("cutoff_by_pattern.csv", ["pattern"] + list(cutoff_by_pattern),
                [[pattern] + [values[index] for values in cutoff_by_pattern.values()]
                 for index, pattern in enumerate(PATTERNS)])
    bar_chart("cutoff_by_pattern.svg", "Introsort cutoff by input pattern",
              "Each bar averages the four input sizes; median of seven runs per size",
              PATTERNS, cutoff_by_pattern, "Size-average time (ms)")
    print("Created random_by_size.svg, comparison_50k.svg, cutoff_by_pattern.svg")


if __name__ == "__main__":
    main()
