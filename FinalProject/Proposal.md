# Final Project Proposal: A* Route Finding on Boston Maps

## Project Description

For my final project, I will compare **A*** and **Dijkstra's algorithm** on city grids from the [MovingAI real-world street-map benchmark](https://www.movingai.com/benchmarks/grids.html). These maps were already discretized from building and road maps. Each [`.map` file](https://movingai.com/benchmarks/formats.html) marks passable and blocked cells. I will begin with `Boston_0_256`, then use `Boston_1_256` and `Boston_2_256` to test other layouts. A user will choose a passable start and goal, then see the cells each algorithm explores and the route it finds.

I will initially allow four-direction movement at a cost of one per step. Dijkstra's algorithm will be the shortest-path baseline. For A*, I will implement both **Manhattan distance** and **Euclidean distance** as heuristics, then compare their route lengths, explored-cell counts, and runtimes on the same queries. Both heuristics are lower bounds under this movement rule, but they give different estimates. One target result is to explain how the heuristic choice changes the amount of search while preserving the shortest route.

I will also add a **fixed-size moving object** instead of assuming that every traveler occupies one cell. For example, a 3-by-2 object can enter a position only if all six cells in its footprint are passable. It cannot squeeze through a narrower opening even when a single-cell route exists. I will start with a fixed orientation and compare several sizes, such as 1-by-1, 3-by-2, and 6-by-4. I want to measure when increasing size changes the route or makes the goal unreachable. These are grid-based experiments, not real walking or driving directions: the maps do not encode traffic laws, sidewalk access, or travel time. MovingAI's published scenario distances assume diagonal movement, so I will check my four-direction results against my Dijkstra implementation instead.

## Team

I plan to work individually.

## Learning Goals

- Understand Dijkstra's algorithm and A* well enough to explain their priority-queue behavior and why an admissible heuristic preserves shortest paths.
- Compare Manhattan and Euclidean heuristics on the same four-direction maps, and explain differences in search effort.
- Model a moving object's full rectangular footprint and check every covered cell before a move.
- Parse real benchmark maps, test correctness and unreachable cases, and design repeatable comparisons across map layouts and object sizes.
- Explain what the visualization and measurements show, including the limits of representing a city as a grid.

## Deliverables and Quality Levels

| Deliverable | A-quality | B-quality | C-quality |
|---|---|---|---|
| **Kotlin map loader, algorithms, and tests** | Loads the selected Boston maps; Dijkstra and A* with both heuristics agree on shortest-path length; supports multiple rectangular object sizes and tests blocked endpoints, tight passages, unreachable goals, and map parsing. | Loads at least one Boston map; both algorithms and heuristics work for typical single-cell routes; includes a basic footprint check and tests. | Loads one map and runs a partially working pathfinder on prepared queries. |
| **Visualization** | A user can choose a Boston map, start, goal, object size, and search method, then see explored cells, the route, and a clear indication when the object cannot fit. | A user can run prepared routes for several methods or sizes and see the resulting paths. | A static or text-based view shows a route on one map. |
| **Experiments and explanation** | Repeatable queries cover all three 256-by-256 Boston maps, both A* heuristics, Dijkstra, and several object sizes; a chart or table reports path length, explored cells, runtime, and unreachable cases; the write-up explains the patterns and limitations. | Comparisons cover at least one Boston map, both heuristics, and two object sizes, with a brief explanation. | A small comparison on one map and a basic algorithm description. |
| **Final submission and presentation** | A README explains setup, map source and attribution, how to run the demo, and the main algorithm and footprint ideas; the roughly five-minute presentation demonstrates one route and one key finding. | The README gives basic setup instructions and the presentation summarizes the implementation and results. | A brief project summary identifies the code and describes what was attempted. |

## Project Schedule

The implementation, visualization, experiments, and write-up should take about **30 hours total**, excluding topic selection and proposal writing.

| Date | Goal |
|---|---|
| **November 19 check-in** | Parse and display `Boston_0_256`; have Dijkstra working and tested on small hand-made grids; outline the A* priority-queue and heuristic logic. |
| **December 7 check-in** | Finish and test A* with Manhattan and Euclidean heuristics; add fixed-size footprint checks; load the selected Boston maps; complete the visualization and comparisons; draft the README, results, and presentation. |
| **Final submission/presentation** | Polish the explanation and slides, verify that a classmate can run the project from the README, and give the demo. |

| Work | Estimated time |
|---|---:|
| Learn the algorithms and examine the benchmark data | 2 hours |
| Load and validate the Boston maps | 3 hours |
| Implement Dijkstra and A* with both heuristics | 7 hours |
| Implement object footprints and movement checks | 5 hours |
| Test correctness and edge cases | 4 hours |
| Build the visualization | 5 hours |
| Run repeatable comparisons and analyze results | 2 hours |
| Write the README and prepare slides | 2 hours |
| **Total** | **30 hours** |

## Stretch Goals

These are additional goals beyond the 30-hour core schedule.

1. **Route finding on a non-grid street-network graph.** Export a small, fixed OpenStreetMap area using [Overpass](https://wiki.openstreetmap.org/wiki/Overpass_API/Language_Guide). Represent connected street or path nodes as vertices and geographic segment lengths as edge weights. Compare Dijkstra and A* on several vertex pairs, while explaining that this graph and the benchmark grid describe different route spaces.
2. **Diagonal grid movement.** Add eight-direction movement with diagonal cost `sqrt(2)` and an octile-distance heuristic. Check route lengths against MovingAI's published scenario values. For larger footprints, also check the swept space so diagonal moves cannot cut through blocked corners.
3. **Closures and replanning.** Block some previously passable grid cells, rerun the search, and show how the best route changes. This would be a new search after each closure, not an incremental algorithm such as D* Lite.
