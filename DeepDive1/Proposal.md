# Deep Dive Project Proposal: Introsort

## Project Description

For my deep dive project, I will learn about and implement **Introsort**, a hybrid sorting algorithm that combines quick sort, heap sort, and insertion sort.

Introsort normally uses quick sort because it performs well on most inputs. However, quick sort can take \(O(n^2)\) time when its partitions are consistently unbalanced. Introsort tracks the recursion depth and switches to heap sort when the recursion becomes too deep. It also uses insertion sort for small partitions because insertion sort often performs well on small inputs.

I will implement Introsort in Kotlin and test it for correctness. I will then compare its performance with my existing quick sort, heap sort, and merge sort implementations. The benchmarks will use several input patterns, including random, sorted, reverse-sorted, and duplicate-heavy lists.

I will also experiment with different small-partition cutoff values, such as 8, 16, 32, and 64, to determine which cutoff works best in my implementation.

## Deliverables

- A commented Kotlin implementation of Introsort
- Unit tests covering empty, small, sorted, reverse-sorted, duplicate-heavy, and random inputs
- Benchmarks comparing Introsort with quick sort, heap sort, and merge sort
- Experiments with different insertion-sort cutoff values
- A short report explaining how Introsort works
- A table or graph showing the benchmark results
- A conclusion discussing when Introsort performs well and which cutoff appears best

## Estimated Time

| Task | Estimated time |
|---|---:|
| Research Introsort and plan the implementation | 1 hour |
| Implement insertion sort and the Introsort switching logic | 4 hours |
| Write and run unit tests | 1 hour |
| Create benchmark inputs and run performance experiments | 1.5 hours |
| Analyze the results and select a cutoff | 0.5 hour |
| Write the final explanation and clean up the submission | 1 hour |
| **Total** | **9 hours** |

## Grading Levels

### A-level project

- Implements Introsort correctly using quick sort, heap sort, and insertion sort
- Includes thorough unit tests covering several input types and edge cases
- Benchmarks Introsort against quick sort, heap sort, and merge sort
- Clearly explains the algorithm, experimental method, results, and limitations
- Includes organized benchmark results and a justified conclusion

### B-level project

- Implements Introsort almost correctly using quick sort and heap sort
- Includes basic unit tests and benchmarks
- Provides a short explanation of the algorithm and benchmark results
- May not test multiple cutoff values or cover as many input patterns

### C-level project

- Produces a partially working hybrid sorting implementation
- Includes only limited testing or benchmarking
- Tests mostly random inputs
- Provides a basic description but does not thoroughly explain the switching logic or analyze the results