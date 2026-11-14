# Final Project Proposal: Finding Routes with A*

## Project Description

For my final project, I will build a route-finding program for a two-dimensional grid. A user will be able to place a start point, a destination, and blocked cells, then see the route the program finds. I will implement **Dijkstra's algorithm** as a baseline and **A*** as the main algorithm. Both algorithms will find a shortest path when one exists, but A* uses a heuristic to decide which cells to explore first. I want to see how much that guidance helps on different kinds of maps, rather than assuming A* is always faster.

I will use four-direction movement (up, down, left, and right), with each move costing one. For A*, I will compare a zero heuristic, which should behave like Dijkstra's algorithm, with Manhattan distance, which is appropriate for this movement rule. I will create maps of different sizes and obstacle densities, including maps with no possible route. For each algorithm and map, I will check the path length and measure the number of cells explored and the running time. I will also build a small interactive grid viewer in Kotlin so someone can change a map and watch the search and final path. The main goal is to understand how the heuristic changes the search while preserving the shortest-path result.

## Team

I plan to work individually.

## Learning Goals

- Understand Dijkstra's algorithm and A* well enough to explain their priority-queue behavior and why a heuristic can reduce the search.
- Learn what makes a heuristic admissible and why Manhattan distance works for a four-direction grid with unit-cost moves.
- Practice designing correctness tests and fair benchmarks, including cases where the destination cannot be reached.
- Communicate the algorithm's behavior through a visual demo and a short explanation of the results and limitations.

## Deliverables and Quality Levels

| Deliverable | A-quality | B-quality | C-quality |
|---|---|---|---|
| **Kotlin implementation and tests** | Dijkstra and A* both work on arbitrary four-direction grids; tests cover shortest-path length, start equals goal, blocked start or goal, and unreachable destinations. | Both algorithms work on typical grids, with basic correctness tests; some edge cases are missing. | A partial route-finding implementation works on a few prepared grids, with limited testing. |
| **Interactive grid viewer** | A user can edit obstacles and start/end points, run either algorithm, and see explored cells and the final path with clear labels. | A user can run both algorithms on a few selectable maps and see the resulting path. | A static or text-based display shows the path on at least one map. |
| **Experiments and explanation** | Repeatable benchmarks compare both algorithms across multiple grid sizes and obstacle densities; a table or chart reports path length, explored cells, and runtime; the write-up explains the results, tradeoffs, and limitations. | Comparisons cover several maps and report path length and explored cells, with a brief explanation. | A small comparison on one or two maps and a basic description of the algorithms. |
| **Final submission and presentation** | A README gives setup instructions, links to the code and results, and teaches a classmate how A* works; the roughly five-minute presentation shows a demo and one key finding. | The README gives basic instructions and the presentation summarizes the implementation and results. | A brief project summary identifies the code and the presentation describes what was attempted. |

## Project Schedule

The implementation, viewer, experiments, and write-up should take about **30 hours total**, excluding proposal planning and writing.

| Date | Non-stretch goals |
|---|---|
| **November 19 check-in** | Have the grid representation and Dijkstra implementation working; implement the basic A* search or have its priority-queue logic mapped out; show a few tests on small hand-made grids. |
| **December 7 check-in** | Complete and test both algorithms; finish the interactive viewer; run comparisons on several map sizes and obstacle densities; draft the results, README, and presentation. |
| **Final submission/presentation** | Polish the explanation and slides, verify that a classmate can run the project from the README, and give the demo. |

| Work | Estimated time |
|---|---:|
| Learn the algorithms and plan the grid representation | 3 hours |
| Implement Dijkstra and A* | 7 hours |
| Write correctness tests and handle edge cases | 4 hours |
| Build the interactive grid viewer | 7 hours |
| Design and run comparisons | 4 hours |
| Analyze results, write the README, and prepare slides | 5 hours |
| **Total** | **30 hours** |

**Stretch goal:** Add diagonal movement and compare how the movement rule changes the appropriate heuristic. 
