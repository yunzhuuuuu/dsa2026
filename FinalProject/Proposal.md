# Final Project Proposal: A* Route Finding in Warehouse and Boston Maps

## Project Description

For my final project, I will compare **A*** and **Dijkstra's algorithm** in two settings: a configurable warehouse simulation and city grids from the [MovingAI real-world street-map benchmark](https://www.movingai.com/benchmarks/grids.html). In the warehouse, I will generate shelves, aisles, and open floor as a grid, then let a user place a robot's start and destination. This gives me controlled layouts where I know exactly how obstacles were placed. The MovingAI maps were discretized from building and road maps. Each [`.map` file](https://movingai.com/benchmarks/formats.html) already identifies passable cells (`.`) and blocked cells (`@`). I will use `Boston_0_256`, `Boston_1_256`, and `Boston_2_256`, then `Boston_0_512` to study a larger grid. The maps are listed on the [street-map page](https://www.movingai.com/benchmarks/street/index.html).

My program will let a user choose a warehouse layout or load a Boston map, select passable start and goal cells, and see each algorithm's explored cells and final route. The warehouse view will allow changing shelf positions; the Boston maps will remain fixed so comparisons are repeatable. I will initially allow movement up, down, left, and right at a cost of one per step. A* will use Manhattan distance to estimate the remaining cost; Dijkstra's algorithm will provide the shortest-path baseline. I will run both algorithms on the same fixed start/goal pairs across the warehouse and Boston layouts and compare route length, number of cells explored, and runtime. I want to learn whether the heuristic helps differently on regular aisles and irregular city grids.

The warehouse is a **synthetic simulation**, while the Boston grids are derived from real map data; neither is a walking or driving directions app. The Boston grids do not encode traffic laws, sidewalk access, or real-world travel time. MovingAI's published scenario distances assume diagonal movement, so my four-direction results will be checked against my Dijkstra implementation rather than those published distances. As a stretch goal, I would also apply the algorithms to a **non-grid street-network graph** from OpenStreetMap, where intersections and paths are represented directly as vertices and weighted edges.

## Team

I plan to work individually.

## Learning Goals

- Understand how Dijkstra's algorithm and A* use a priority queue, and why A* can explore fewer cells while still finding a shortest route.
- Understand admissible heuristics and why Manhattan distance fits four-direction, unit-cost movement.
- Learn to parse a real benchmark map, generate a controlled warehouse layout, and design fair comparisons across both settings and multiple map sizes.
- Explain what the visualization and measurements show, including the limits of treating a city map as a simple grid.
- As a stretch goal, learn how the same algorithms apply to a weighted graph whose vertices and edges come from a real street network.

## Deliverables and Quality Levels

| Deliverable | A-quality | B-quality | C-quality |
|---|---|---|---|
| **Kotlin map loader, algorithms, and tests** | Generates warehouse layouts and loads the selected Boston maps; Dijkstra and A* return equal shortest-path lengths on the same reachable queries; tests cover blocked endpoints, start equals goal, unreachable goals, and map parsing. | Supports a warehouse layout and at least one Boston map; both algorithms work on typical reachable queries with basic tests. | Loads or creates one map and runs a partially working pathfinder on prepared queries. |
| **Interactive visualization** | A user can choose a warehouse or Boston map, edit warehouse shelves, click passable start and goal cells, run either algorithm, and see explored cells and the final route with a clear legend and result counts. | A user can choose prepared layouts and start/goal pairs and see each route. | A static or text-based view shows a route on one layout. |
| **Experiments and explanation** | Repeatable comparisons use multiple fixed queries on warehouse layouts, all three 256-by-256 Boston maps, and one 512-by-512 map; a chart or table reports route length, explored cells, and runtime; the write-up discusses patterns and limitations. | Comparisons cover a warehouse and at least one Boston map and report route length and explored cells, with a brief explanation. | A small comparison on one layout and a basic algorithm description. |
| **Final submission and presentation** | A README explains setup, map sources and attribution, how to run the demo, and how A* works; the roughly five-minute presentation demonstrates a route and one key finding. | The README gives basic setup instructions and the presentation summarizes the implementation and results. | A brief project summary identifies the code and the presentation describes what was attempted. |

## Project Schedule

The implementation, visualization, experiments, and write-up should take about **30 hours total**, excluding topic selection and proposal writing.

| Date | Non-stretch goals |
|---|---|
| **November 19 check-in** | Parse and display `Boston_0_256`; sketch a warehouse grid; have Dijkstra working and tested on small hand-made grids; outline the A* priority-queue and heuristic logic. |
| **December 7 check-in** | Finish and test both algorithms; generate warehouse layouts and load the selected Boston maps; complete the visualization; run the planned comparisons; draft the README, results, and presentation. If the core work is ahead of schedule, have an OpenStreetMap graph extract and parser ready as a stretch milestone. |
| **Final submission/presentation** | Polish the explanation and slides, verify that a classmate can run the project from the README, and give the demo. |

| Work | Estimated time |
|---|---:|
| Learn the algorithms and examine the benchmark data | 2 hours |
| Write the map parser and warehouse generator | 4 hours |
| Implement Dijkstra and A* | 6 hours |
| Test correctness and edge cases | 4 hours |
| Build the interactive visualization | 7 hours |
| Design and run repeatable comparisons | 4 hours |
| Write the README and results; prepare slides | 3 hours |
| **Total** | **30 hours** |

## Stretch Goals

These are additional goals beyond the 30-hour core schedule above. I will prioritize the non-grid graph extension because it investigates a different representation of the environment.

1. **Route finding on a real street-network graph (about 10–12 additional hours).** Export a small, fixed OpenStreetMap area using [Overpass](https://wiki.openstreetmap.org/wiki/Overpass_API/Language_Guide). Convert connected street or path nodes into a graph, using geographic segment lengths as edge weights. Run Dijkstra and A* between several vertex pairs, with straight-line distance as A*'s lower-bound heuristic. Show the network, explored vertices, and route; compare path cost and vertices explored. I will explain that grid and graph results describe different route spaces and cannot be compared as if they were identical maps.
2. **Diagonal grid movement (about 4–5 additional hours).** Add eight-direction movement with diagonal cost `sqrt(2)` and an octile-distance heuristic. Then check route lengths against MovingAI's published scenario values and discuss how allowing diagonals changes the route and search effort.
3. **Route closures and replanning (about 3–4 additional hours).** Block a few previously passable grid cells or graph edges, rerun A*, and show how the best route and explored region change. This is a new search after each closure, not an implementation of an incremental algorithm such as D* Lite.
