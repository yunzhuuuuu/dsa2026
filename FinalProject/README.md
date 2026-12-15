# Boston route finding

This project compares Dijkstra with A* using Manhattan and Euclidean distance on three MovingAI Boston grids. It also checks whether a fixed-size rectangular object fits through each part of a route. Dijkstra and Euclidean A* can move in eight directions. A horizontal or vertical move costs 1, and a diagonal move costs √2. Manhattan A* uses the four horizontal and vertical moves. The **upper-left cell** anchors the footprint. A diagonal move requires enough space at the destination and at both adjacent side placements to clear the corner. Objects do not rotate.

## Quick start

In IntelliJ, run `org.example.MainKt` with `FinalProject` as the working directory. Choose a program argument:

| Argument | What it runs |
| --- | --- |
| `--gui` | Open the viewer, choose a map, algorithm and object size, then click **Find route**. |
| *(none)* | Run the demo with the endpoints in [config/boston.csv](config/boston.csv) and save route images to `output/`. |
| `--benchmark` | Measure all three methods and sizes on each map. Run `python scripts/plot_benchmark.py` with Pillow installed to refresh the charts. |

Blue shows explored positions, yellow shows the area swept by the object, and green and red mark the start and goal. Compare the saved [1×1 example](results/boston-astar-manhattan.png) and [3×2 example](results/boston-astar-manhattan-3x2.png).

## Benchmark results

Each map uses one upper-left start and one lower-right goal for the comparisons below. Object size and search method vary while the endpoints stay fixed.

### Routes that get longer

![Minimum route cost for each size and movement rule](results/length-by-size.png)

On Boston_0_256 the minimum eight-direction cost rises from 329.24 for 1×1 to 330.70 for 3×2 and 349.04 for 6×4. The first two routes take 258 and 252 moves respectively. The second route uses more diagonals, so its cost increases even though its move count falls. The four-direction costs are 428, 436 and 458.

### Where the heuristic helps

![Explored positions by algorithm on each map](results/explored-by-size.png)

On Boston_2_256 with a 6×4 object, Dijkstra explores 38,460 positions and Euclidean A* explores 7,044. Both find a route costing 295.14. They have the same legal moves, so this comparison shows the effect of the heuristic. Manhattan A* explores 2,867 positions on its four-direction grid and finds a route costing 400. Its comparison with Euclidean A* changes both the heuristic and the available moves.

### How that translates into time

![Median search time by algorithm on each map](results/runtime-by-size.png)

For the same 6×4 search on Boston_2_256, Dijkstra takes 82.7 ms and Euclidean A* takes 21.2 ms in this run. Both times include checking the footprint for each candidate move. The times for Boston_1_256 at 6×4 measure how long each method takes to exhaust the search.

### Reproducing the experiment

For the configured route on each map, the program chooses the nearest endpoint placements that fit 6×4, then keeps those coordinates fixed for all sizes and methods. Dijkstra and Euclidean A* agreed on the minimum cost for every solved case.

The benchmark uses three endpoint pairs, three sizes and three methods. For valid endpoints, each method gets two warmups and six timed runs with rotating method order. Times are medians and exclude map loading and drawing. The effort and timing figures show the configured routes; all measurements, exact coordinates and statuses are in [the CSV](results/benchmark.csv). An unsuccessful search still has a runtime, but the search API does not return its explored count.

## Algorithm and limits

`GridMap.kt` parses MovingAI `.map` files into passable/blocked cells. `SearchAlgorithms.kt` uses one priority-queue search: Dijkstra assigns every cell a zero heuristic; Manhattan A* uses `|dx| + |dy|`; Euclidean A* uses `sqrt(dx² + dy²)`. Each A* estimate is a lower bound for its movement rules. The original single-cell `dijkstra()` function remains as an independent baseline; a test checks it against `SearchAlgorithms.kt`'s Dijkstra mode. Other tests cover a passage that fits a single cell but not a 3x2 object.

The current viewer is a grid model, not real walking or driving directions. It does not model sidewalks, one-way streets, traffic rules, object rotation, or real travel time. A yellow route covers every cell occupied by the object along the path, while the start and goal rectangles show its full size.

## Data source and attribution

The `Boston_0_256`, `Boston_1_256`, and `Boston_2_256` grids came from the [MovingAI street-map benchmark](https://www.movingai.com/benchmarks/street/index.html), part of Nathan Sturtevant's [2D pathfinding benchmarks](https://www.movingai.com/benchmarks/grids.html). The street maps were provided by Konstantin Yakovlev and Anton Andreychuk and discretized from building and road maps. The benchmark page asks users to cite Sturtevant, *Benchmarks for Grid-Based Pathfinding* (2012), and states that the data is available under the Open Data Commons Attribution License. See the [map format](https://movingai.com/benchmarks/formats.html) for terrain characters.
