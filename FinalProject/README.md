# Boston route finding

This project compares Dijkstra with A* using Manhattan and Euclidean distance on three MovingAI Boston grids. It also checks whether a fixed-size rectangular object fits through each part of a route. The code uses four-direction, unit-cost moves; a position is the **upper-left cell** of the object's footprint, and every cell under the footprint must be passable. Objects do not rotate.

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

![Shortest path length for each size and map](results/length-by-size.png)

On Boston_0_256, the route grows from 428 steps to 436 and then 458 as the object gets wider and taller. On Boston_2_256, the route stays at 400 steps for all three sizes. Increasing the footprint removes possible placements. Whether that costs extra steps depends on whether a shortest path still has enough clearance.

### Where the heuristic helps

![Explored positions by algorithm on each map](results/explored-by-size.png)

On Boston_2_256 with a 6×4 object, Manhattan A* expands 2,867 positions and Euclidean A* expands 26,434 for the same 400-step route. Moving one column and one row costs two moves here. Manhattan counts both moves, while Euclidean estimates the straight-line distance. Manhattan therefore gives the queue a tighter lower bound when both coordinates differ. Neither estimate accounts for walls.

### How that translates into time

![Median search time by algorithm on each map](results/runtime-by-size.png)

Manhattan expands fewer positions than Euclidean at every tested size on Boston_0_256. Runtime also includes queue operations and footprint checks, and can vary between runs.

### Reproducing the experiment

Each condition uses four-direction unit-cost moves and a fixed rectangular footprint anchored at its upper-left corner. For the configured route on each map, the program chooses the nearest endpoint placements that fit 6×4, then keeps those coordinates fixed for all sizes and methods. All three methods agreed on reachability and shortest length in every searched condition.

The benchmark uses three endpoint pairs, three sizes and three methods. For valid endpoints, each method gets two warmups and six timed runs with rotating method order. Times are medians and exclude map loading and drawing. The effort and timing figures show the configured routes; all measurements, exact coordinates and statuses are in [the CSV](results/benchmark.csv). An unsuccessful search still has a runtime, but the search API does not return its explored count.

## Algorithm and limits

`GridMap.kt` parses MovingAI `.map` files into passable/blocked cells. `SearchAlgorithms.kt` uses one priority-queue search: Dijkstra assigns every cell a zero heuristic; Manhattan A* uses `|dx| + |dy|`; Euclidean A* uses `sqrt(dx² + dy²)`. Both heuristics are admissible for four-direction unit-cost movement, so all three methods should return the same shortest length when a route exists. The original single-cell `dijkstra()` function remains as an independent baseline; a test checks it against `SearchAlgorithms.kt`'s Dijkstra mode. Other tests cover a passage that fits a single cell but not a 3x2 object.

The current viewer is a grid model, not real walking or driving directions. It does not model sidewalks, one-way streets, traffic rules, object rotation, or real travel time. A yellow route covers every cell occupied by the object along the path, while the start and goal rectangles show its full size.

## Data source and attribution

The `Boston_0_256`, `Boston_1_256`, and `Boston_2_256` grids came from the [MovingAI street-map benchmark](https://www.movingai.com/benchmarks/street/index.html), part of Nathan Sturtevant's [2D pathfinding benchmarks](https://www.movingai.com/benchmarks/grids.html). The street maps were provided by Konstantin Yakovlev and Anton Andreychuk and discretized from building and road maps. The benchmark page asks users to cite Sturtevant, *Benchmarks for Grid-Based Pathfinding* (2012), and states that the data is available under the Open Data Commons Attribution License. See the [map format](https://movingai.com/benchmarks/formats.html) for terrain characters. Its published scenario lengths assume diagonal movement and therefore cannot be used as expected lengths for this four-direction implementation.
