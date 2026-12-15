"""Draw the figures in README.md using the saved Kotlin benchmark (Pillow)."""
import csv
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

root = Path(__file__).resolve().parents[1]
out = root / "results"
with (out / "benchmark.csv").open() as stream:
    rows = list(csv.DictReader(stream))
sizes = ["1x1", "3x2", "6x4"]
methods = ["DIJKSTRA", "ASTAR_EUCLIDEAN", "ASTAR_MANHATTAN"]
maps = list(dict.fromkeys(r["map"] for r in rows))
colors = ["#555555", "#c26819", "#2567a1"]
lookup = {(r["map"], r["object"], r["method"]): r for r in rows}

def font(n):
    for name in ("arial.ttf", "DejaVuSans.ttf"):
        try:
            return ImageFont.truetype(name, n)
        except OSError:
            pass
    return ImageFont.load_default(size=n)

def chart(filename, title, field, series, names, units):
    image = Image.new("RGB", (420 * len(maps), 465), "white")
    d = ImageDraw.Draw(image)
    def text(x, y, s, size=20, anchor="la"):
        d.text((x,y), s, fill="#222222", font=font(size), anchor=anchor)
    text(45,20,title,32)
    for i,name in enumerate(names):
        x=50+300*i
        d.line((x,93,x+35,93), fill=colors[methods.index(series[i])],width=4)
        text(x+43,80,name)
    for panel,m in enumerate(maps):
        left=85+panel*420
        top=167
        w,h=310,190
        values=[]
        for method in series:
            values.append([float(r[field]) if r[field] else None for s in sizes
                           for r in [lookup[m,s,method]]])
        ceiling=max(v for line in values for v in line if v is not None) or 1
        step=10**int(__import__("math").floor(__import__("math").log10(ceiling/4)))
        tick=next(k*step for k in (1,2,5,10) if k*step>=ceiling/4)
        ymax=__import__("math").ceil(ceiling/tick)*tick
        text(left,top-37,m,22)
        for k in range(round(ymax/tick)+1):
            v=k*tick; y=top+h-h*v/ymax
            d.line((left,y,left+w,y), fill="#dddddd")
            text(left-10,y,format(v,",.0f") if tick>=1 else format(v,".1f"),16,"rm")
        for j,s in enumerate(sizes):
            text(left+25+(w-50)*j/2,top+h+10,s.replace("x","×"),18,"ma")
        for i,line in enumerate(values):
            last=None
            for j,v in enumerate(line):
                if v is None:
                    last=None
                    continue
                x=left+25+(w-50)*j/2;y=top+h-h*v/ymax
                if last: d.line((*last,x,y),fill=colors[methods.index(series[i])],width=3)
                d.ellipse((x-5,y-5,x+5,y+5),fill=colors[methods.index(series[i])])
                last=(x,y)
    text(48,420,units,18)
    image.save(out/filename)

for field,title,filename in [
    ("explored","Explored positions by object size","explored-by-size.png"),
    ("milliseconds","Median search time by object size","runtime-by-size.png")
]:
    chart(filename,title,field,methods,
          ["Dijkstra","A* Euclidean","A* Manhattan"],
          ("Explored anchor positions" if field=="explored" else "Milliseconds per search, median of six timed runs")
          + "   ·   Object width × height   ·   Each panel has its own vertical scale")
chart("length-by-size.png","Minimum route cost as the object grows","cost",
      [methods[0], methods[2]],["8-way (Dijkstra / Euclidean)","4-way (Manhattan)"],
      "Cardinal move = 1   ·   Diagonal move = √2   ·   Each panel has its own vertical scale")
