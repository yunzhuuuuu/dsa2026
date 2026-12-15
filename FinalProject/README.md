# Boston route finding

I built a Kotlin route finder to answer two questions. How much of a city grid can A* skip while still finding a minimum-cost route? How does the route change when a rectangular object has to fit through every gap?

I used three 256×256 Boston maps from MovingAI, built a viewer to show the search, and ran 27 comparisons across three maps, three object sizes and three search methods. On one map, Euclidean A* explored about 82% fewer positions than Dijkstra for the same route cost. You can reproduce that result below.

## Quick start

Open [pom.xml](pom.xml) as a Maven project in IntelliJ, let it load the dependencies, and run [Main.kt](src/main/kotlin/Main.kt) with `FinalProject` as the working directory. I tested with JDK 25. Set **Program arguments** to one of the following options.

| Argument | What it runs |
| --- | --- |
| `--gui` | Open the interactive viewer. |
| *(none)* | Run the demo on Boston_0_256 and save images to `output/`. The default goal has too little room for 6×4, so the demo skips that case. |
| `--benchmark` | Regenerate [benchmark.csv](results/benchmark.csv). To redraw the figures, run `python scripts/plot_benchmark.py` with Pillow installed. |

## Try it yourself

1. Open the viewer with `--gui`. Select `Boston_2_256`, object size `6x4`, start `(20, 25)` and goal `(225, 220)`. Coordinates count columns and rows from zero at the top left.
2. Choose **Dijkstra** and click **Find route**. Record the cost and explored count. Click **Save PNG** if you want to compare images side by side.
3. Switch to **A* Euclidean** and click **Find route** again. Look at how much of the blue area disappears. Which number stayed the same?
4. Try **A* Manhattan**. Look for the horizontal and vertical turns in the yellow route. Why might it explore fewer positions yet return a more expensive route?

Blue marks explored positions. Yellow covers the area swept by the object. Green and red show its starting and ending footprints. Dark gray cells are blocked.

| Method | Allowed directions | Moves | Cost | Positions explored |
| --- | ---: | ---: | ---: | ---: |
| Dijkstra | 8 | 221 | 295.14 | 38,460 |
| A* Euclidean | 8 | 221 | 295.14 | 7,044 |
| A* Manhattan | 4 | 400 | 400.00 | 2,867 |

Dijkstra and Euclidean A* can take the same shortcuts. A diagonal costs √2, so it saves about 0.59 compared with two straight moves. Manhattan A* can only move horizontally or vertically. Its higher cost reflects that restriction. To isolate the effect of the heuristic, compare the first two rows.

## Where to find the work

| Files | What to look for |
| --- | --- |
| [Proposal](Proposal.md) and [map data](data/) | Project goals, scope and the three original Boston grids. |
| [GridMap.kt](src/main/kotlin/GridMap.kt) and [SearchAlgorithms.kt](src/main/kotlin/SearchAlgorithms.kt) | Follow `neighbors()` to see which moves fit, then `findRoute()` to see how the queue selects the next position. |
| [RouteViewer.kt](src/main/kotlin/RouteViewer.kt), [MapRenderer.kt](src/main/kotlin/MapRenderer.kt) and [boston.csv](config/boston.csv) | Interactive controls, drawing code and editable endpoints. Compare saved [1×1](results/boston-astar-manhattan.png) and [3×2](results/boston-astar-manhattan-3x2.png) routes. |
| [Benchmark.kt](src/main/kotlin/Benchmark.kt), [plot_benchmark.py](scripts/plot_benchmark.py) and [results](results/) | Experiment setup, chart generation, raw measurements and figures. |
| [Kotlin tests](src/test/kotlin/) | Run `mvn test` from `FinalProject`. Start with `diagonalCostAndCornerClearance` in [SearchTest.kt](src/test/kotlin/SearchTest.kt) to see how a blocked corner changes a route. |

## Benchmark results

Each map uses one upper-left start and one lower-right goal for the comparisons below. Object size and search method vary while the endpoints stay fixed.

### Routes that get longer

![Minimum route cost for each size and movement rule](results/length-by-size.png)

On Boston_0_256 the minimum eight-direction cost rises from 329.24 for 1×1 to 330.70 for 3×2 and 349.04 for 6×4. The first two routes take 258 and 252 moves respectively. The second route uses more diagonals, so its cost increases even though its move count falls. The four-direction costs are 428, 436 and 458.

### Where the heuristic helps

![Explored positions by algorithm on each map](results/explored-by-size.png)

The savings depend on the map. For a 6×4 object on Boston_0_256, Euclidean A* explores 8,555 positions compared with 19,758 for Dijkstra, a reduction of about 57%. On Boston_2_256 the reduction reaches 82%.

### How that translates into time

![Median search time by algorithm on each map](results/runtime-by-size.png)

For the 6×4 search on Boston_2_256, Dijkstra takes 82.7 ms and Euclidean A* takes 21.2 ms in this run. Both times include checking the footprint for each candidate move. On Boston_1_256, the 6×4 object fits at both endpoints but cannot get through. The runtime chart includes the time spent exhausting the search. The other charts leave those points blank.

### Reproducing the experiment

For the configured route on each map, the program chooses the nearest endpoint placements that fit 6×4, then keeps those coordinates fixed for all sizes and methods. Dijkstra and Euclidean A* agreed on the minimum cost for every solved case.

The benchmark uses three endpoint pairs, three sizes and three methods. For valid endpoints, each method gets two warmups and six timed runs with rotating method order. Times are medians and exclude map loading and drawing. The effort and timing figures show the configured routes; all measurements, exact coordinates and statuses are in [the CSV](results/benchmark.csv). An unsuccessful search still has a runtime, but the search API does not return its explored count.

## How the search works

The priority queue selects the position with the lowest `f = g + h`. Here `g` is the cheapest known cost from the start and `h` estimates the remaining cost. When a cheaper path to a position turns up, the search records its new cost and predecessor. Once the goal comes off the queue, following those predecessors backward reconstructs the route.

Dijkstra sets `h = 0`. Euclidean A* uses the straight-line distance `sqrt(dx² + dy²)`. Manhattan A* uses `|dx| + |dy|`. Each estimate is a lower bound under its own movement rules. For example, a goal one column and one row away takes two straight moves on a four-direction grid. With diagonal movement it can cost just √2, so the Manhattan estimate of 2 would overestimate that cost.

Each position represents the upper-left cell of a fixed rectangle. A 3×2 move needs all six destination cells to be clear. For a diagonal, the rectangle must also fit at both adjacent side positions so it cannot clip a blocked corner. Objects keep their orientation. The maps model grid clearance and omit traffic rules, sidewalk access and travel times.

## Data source and attribution

The `Boston_0_256`, `Boston_1_256`, and `Boston_2_256` grids came from the [MovingAI street-map benchmark](https://www.movingai.com/benchmarks/street/index.html), part of Nathan Sturtevant's [2D pathfinding benchmarks](https://www.movingai.com/benchmarks/grids.html). The street maps were provided by Konstantin Yakovlev and Anton Andreychuk and discretized from building and road maps. The benchmark page asks users to cite Sturtevant, *Benchmarks for Grid-Based Pathfinding* (2012), and states that the data is available under the Open Data Commons Attribution License. See the [map format](https://movingai.com/benchmarks/formats.html) for terrain characters.
