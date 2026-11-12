# Assignment 8: K-D Trees and Nearest Neighbor Search

## Implementation

`src/main/kotlin/Main.kt` provides:

- `KDTree(points)`: constructs a median-split tree from k-dimensional points. Each node stores one point and splits on `depth % k`. Duplicate coordinate values are allowed because the median is selected by position in the sorted list.
- `nearestNeighbor(query)`: searches the likely branch first, then searches the other branch when the squared distance to the splitting plane is no greater than the best squared distance found so far. This returns an exact Euclidean nearest neighbor.
- `bruteForceNearest(points, query)`: computes the distance to every point.
- `runExperiment(k, numPoints)`: returns the tree build time, time for 1,000 tree queries, and time for the same 1,000 brute-force queries as a `Triple<Duration, Duration, Duration>`.

The tree copies input points and returns copies, so later caller changes do not alter it. An empty tree returns `null`. Points must have the same positive dimension and finite coordinates. Build time is O(n log² n) because each recursive level sorts its sublists; storage is O(n). Exact query time can be O(n) in the worst case, but is often much less in low dimensions.

## Benchmark

The benchmark used uniformly random coordinates in [0, 1), a fixed seed, and 1,000 queries per dataset. Both methods searched the same points for the same queries. The JVM was warmed up once per dimension. Each row reports the median of three runs in milliseconds, measured on this computer with JetBrains Runtime OpenJDK 25.0.4. The build time is separate from query time.

| Dimensions k | Points n | Build | Tree: 1,000 queries | Brute force: 1,000 queries |
| ---: | ---: | ---: | ---: | ---: |
| 2 | 10 | 0.037 | 0.222 | 0.338 |
| 2 | 100 | 0.311 | 0.432 | 0.806 |
| 2 | 1,000 | 3.024 | 0.375 | 3.431 |
| 2 | 10,000 | 31.236 | 0.991 | 41.531 |
| 5 | 10 | 0.080 | 0.198 | 0.140 |
| 5 | 100 | 0.146 | 0.823 | 0.920 |
| 5 | 1,000 | 2.860 | 2.128 | 5.810 |
| 5 | 10,000 | 25.420 | 2.884 | 46.672 |
| 10 | 10 | 0.021 | 0.163 | 0.123 |
| 10 | 100 | 0.065 | 1.422 | 0.768 |
| 10 | 1,000 | 1.139 | 13.971 | 6.318 |
| 10 | 10,000 | 16.745 | 71.136 | 67.670 |

## Discussion

The tree is most useful for repeated queries against a large, fixed, low-dimensional dataset. At 10,000 points in 2D, its 1,000 queries took about 1.0 ms versus 41.5 ms for brute force. Including its 31.2 ms build time, it still finished these 1,000 queries sooner. Reusing the tree for more query batches would spread the build cost further.

With only 10 points, construction and traversal overhead make brute force competitive. At 10 dimensions, the tree searched more branches and was slower than brute force at 1,000 and 10,000 points in this run. These results are specific to uniformly random data and this JVM; different point distributions, hardware, and query counts can change the crossover. The exact tree search still has a linear worst case.
