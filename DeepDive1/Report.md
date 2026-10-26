# Deep Dive 1: Introsort

## How it works

My `introSort` function returns a sorted copy of an integer list. It starts with quicksort-style partitioning. I choose the median of the first, middle, and last values as the pivot and split each range into smaller, equal, and larger values. Keeping equal values together helps with duplicate-heavy input.

The initial depth limit is `2 × floor(log2(n))`. Each partition step reduces the limit by one. If it reaches zero, the current range switches to heap sort. This prevents a long sequence of bad partitions from making the algorithm quadratic. Ranges with at most 16 elements use insertion sort by default. The cutoff can be changed by calling `introSort(values, cutoff)`.

The sorting work is O(n log n) in the worst case because of the heap fallback. The returned copy uses O(n) space; recursion uses O(log n) stack space because the smaller partition is processed recursively.

## Tests and experiment

Four JUnit tests passed with no failures. They check empty and small lists, negative and extreme values, sorted and reverse-sorted lists, all-equal and duplicate-heavy lists, 300 seeded small random lists, five cutoff values, unchanged input, invalid arguments, and the heap fallback with a forced depth limit.

For timing, I used the quick, heap, and merge sorts from my Class04 work as baselines. I tested **1,000, 10,000, 100,000, and 500,000 elements** for the size study, plus **50,000 elements** for a separate comparison of input patterns. The random generator uses seed `20261025 + input size`. I ran three small warmups, then took the median of seven timed runs for each algorithm, pattern, and size. Every timed result was checked against Kotlin's `sorted()`. Times below are milliseconds from one benchmark session on this computer (JBR 25.0.4).

### Form 1: Algorithms on random input by size

Each cell is the median of seven runs on random input at that size. Full measurements and the table data are in [assets](assets).

| Input size | Introsort | Quick sort | Heap sort | Merge sort |
|---:|---:|---:|---:|---:|
| 1,000 | 0.282 | 0.125 | 0.674 | 0.721 |
| 10,000 | 3.803 | 1.580 | 4.135 | 10.391 |
| 100,000 | 31.444 | 22.964 | 66.405 | 38.621 |
| 500,000 | 190.206 | 133.744 | 575.126 | 237.871 |

![Graph comparing algorithms on random input by size](assets/random_by_size.png)

### Form B: Algorithms by input pattern at 50,000 elements

Each cell is the median of seven runs on one input pattern at 50,000 elements.

| Input pattern | Introsort | Quick sort | Heap sort | Merge sort |
|---|---:|---:|---:|---:|
| Random | 12.870 | 9.974 | 27.097 | 44.251 |
| Sorted | 23.344 | 1.361 | 13.076 | 7.036 |
| Reverse sorted | 21.912 | 1.752 | 13.795 | 6.229 |
| Duplicate-heavy | 1.994 | 4.179 | 9.128 | 10.537 |

![Graph comparing algorithms across input patterns at 50,000 elements](assets/comparison_50k.png)

### Form 3: Introsort by input pattern and cutoff

I tested each cutoff on every input pattern at all four sizes. Each cell averages the four size medians, so the larger inputs contribute most of the time shown.

| Input pattern | Cutoff 8 | Cutoff 16 | Cutoff 32 | Cutoff 64 |
|---|---:|---:|---:|---:|
| Random | 57.526 | 56.030 | 55.053 | 52.939 |
| Sorted | 125.585 | 144.984 | 141.944 | 141.332 |
| Reverse sorted | 158.356 | 151.445 | 164.654 | 148.445 |
| Duplicate-heavy | 10.430 | 9.886 | 9.878 | 9.674 |

![Graph of Introsort time by pattern and cutoff](assets/cutoff_by_pattern.png)

## Conclusion and limits

Introsort's strongest result was duplicate-heavy input. Its three-way partition puts values equal to the pivot in one middle group and avoids sorting them again. At 50,000 elements, it took 1.994 ms versus 4.179 ms for quick sort. At 500,000 elements, the gap was 34.436 ms versus 100.743 ms. Introsort also has an O(n log n) worst-case bound through its heap-sort fallback.

On random lists, Introsort was faster than my heap and merge sorts at every tested size, but slower than my Class04 quick sort. At 500,000 elements, it took 190.206 ms versus 133.744 ms for quick sort. My quick sort has a simpler partition loop. Introsort spends extra work choosing a median-of-three pivot, separating equal values, and checking the depth limit; those steps help less when values are mostly distinct and quick sort's partitions stay balanced. Random input is an important practical criterion for a general-purpose sort, so this gap matters even though Introsort did well compared with heap and merge sort.

For random input, cutoff 64 had the lowest four-size average (52.939 ms), followed by cutoff 32 (55.053 ms). The difference comes from one benchmark session, so I would not treat it as a universal setting. JVM warmup, garbage collection, run order, and hardware can change the measured times.
