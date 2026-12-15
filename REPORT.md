# Lab report: Testing and Debugging 2048

Team members:

## 1. Metrics

Fill in one row per stage. Use the figures for `Cell` and `Board` (the reports exclude `MainCLI`).

| Stage (tag) | Tests (passing / total) | Cell: instr. / branch coverage | Board: instr. / branch coverage | Cell: mutation score | Board: mutation score |
|---|---|---|---|---|---|
| Baseline (`tests-v1`) | 110 / 137 | 100.0% / 100.0% | 99.4% / 98.8% | n/a | n/a |
| After improving coverage (`tests-v2`) | 111 / 138 | 100.0% / 100.0% | 99.8% / 99.4% | n/a | n/a |
| After fixing bugs (`fixed`) | 138 / 138 | 100.0% / 100.0% | 100.0% / 100.0% | 90% (26/29) | 95% (179/189) |
| Final (`final`) | 138 / 138 | 100.0% / 100.0% | 100.0% / 100.0% | 90% (26/29) | 95% (179/189) |

## 2. Bugs found

| Issue | Summary | Class and method | Found by (test) | Hardest part of locating it |
|---|---|---|---|---|
| #1 | Cell constructor accepts even values that are not powers of two (6, 12, 100) | `Cell(int)` | `CellTest$Constructor.rejectsNegativeValuesAndValuesThatAreNotAPowerOfTwoGreaterThanOrEqualToTwo`; `BoardTest$Of.ofRejectsInvalidCellValues` | Recognising that checking parity is not enough; jdb showed value 6 passed the condition and reached the assignment. |
| #2 | Board constructors accept size 0 | `Board(int, Random)` | `BoardTest$Constructors.constructorsRejectNonPositiveSizes` | The boundary is 0 rather than a negative value; jdb showed `size < 0` is false and construction continues. |
| #3 | Copy constructor shares grid rows, breaking independence and slide move results | `Board(Board)` | `BoardTest$Constructors.copyIsIndependentOfTheOriginal`; `BoardTest$MoveLeft.slidesTilesToTheLeft` | Explaining why slide-only moves returned false led to `previous` sharing rows; jdb showed `this.grid[0] == previous.grid[0]`. |
| #4 | `moveRight` adds the old tile value to the score | `Board.moveRight` | `BoardTest$MoveRight.mergesTwoEqualTiles` | The board result was correct and only the score was wrong; jdb showed `mergedCell = 4` while the score became 2. |
| #5 | `moveUp` merges a tile produced by a merge in the same move | `Board.moveUp` | `BoardTest$MoveUp.doesNotMergeATileProducedInTheSameMove` | It only appears for sequences such as `[2, 2, 4]`; jdb showed `merged = [4]` and tile 4 merging again into 8. |
| #6 | `moveDown` collects columns from top to bottom | `Board.moveDown` | `BoardTest$MoveDown.slidesTilesDown` | The loop contradicted its comment and needed distinct or gapped tiles; jdb showed the first collected tile had `row = 0`. |
| #7 | `addRandomTile` never produces a 4 | `Board.addRandomTile` | `BoardTest$AddRandomTile.producesFoursAboutOneTenthOfTheTime` | Spotting the impossible `nextInt(10) > 9` boundary; jdb showed `value = 2` after stepping over the ternary. |
| #8 | `hashCode` is inconsistent with `equals` | `Board.hashCode` | `BoardTest$ObjectMethods.hashCodeIsConsistentWithEquals` | Remembering that arrays inherit identity `hashCode`; jdb showed equal boards with different hash values. |
| #9 | `isLosingBoard` misses vertical merges in the last column | `Board.isLosingBoard` | `BoardTest$Queries.isLosingBoardChecksTheLastColumn` | The `c < size - 1` bound only affects the lower-neighbour check; jdb showed `c` never reached 1. |

## 3. Surviving mutants

| Class | Line | Mutation (as reported by PIT) | Killed by a new test, or equivalent? | Explanation |
|---|---|---|---|---|
| `Board` | 568 | `addRandomTile`: removed call to `java/util/List::sort` | Equivalent | Sorting only canonicalises the order of the empty positions. `HashSet` iteration order is deterministic for a fixed set of `Position`s and `nextInt(empty.size())` is still uniform, so randomness, distribution and seeded reproducibility promised by the specification are unchanged. |
| `Board` | 221 | `getCell`: removed call to `Board::validatePosition` | Equivalent | For an out-of-bounds position, the raw array access `grid[row][col]` still throws `ArrayIndexOutOfBoundsException`, which is a subclass of `IndexOutOfBoundsException`, so the promised exception type is still thrown. |
| `Board` | 235 | `setCell`: removed call to `Board::validatePosition` | Equivalent | With a non-null cell, the out-of-bounds array assignment still throws `ArrayIndexOutOfBoundsException` (a subclass of `IndexOutOfBoundsException`); with a null cell and an in-bounds position, `IllegalArgumentException` is still thrown. The precedence when both arguments are invalid is not specified. |
| `Board` | 248 | `validatePosition`: changed conditional boundary (`row >= size` to `row > size`) | Equivalent | For `row == size` the guard is skipped, but the following `grid[row][col]` access throws `ArrayIndexOutOfBoundsException`, a subclass of `IndexOutOfBoundsException`; the observable exception contract is unchanged. |
| `Board` | 248 | `validatePosition`: changed conditional boundary (`col >= size` to `col > size`) | Equivalent | For `col == size` the guard is skipped, but the array access throws `ArrayIndexOutOfBoundsException`, a subclass of `IndexOutOfBoundsException`; the observable exception contract is unchanged. |
| `Board` | 408 | `moveLeft`: changed conditional boundary in `while (merged.size() < size)` | Equivalent | The mutated loop appends one extra `Cell.EMPTY` to `merged`, but the write-back loop only reads the first `size` entries, so the extra element is never observable. |
| `Board` | 454 | `moveRight`: changed conditional boundary in `while (merged.size() < size)` | Equivalent | Same as line 408: one extra `Cell.EMPTY` is appended to `merged` but the write-back loop only reads indices `0` to `size - 1`. |
| `Board` | 496 | `moveUp`: changed conditional boundary in `while (merged.size() < size)` | Equivalent | Same as line 408: the extra `Cell.EMPTY` is outside the range read when writing the column back. |
| `Board` | 542 | `moveDown`: changed conditional boundary in `while (merged.size() < size)` | Equivalent | Same as line 408: the extra `Cell.EMPTY` is outside the range read when writing the column back. |
| `Board` | 605 | `hashCode`: replaced int return with 0 | Equivalent | A constant 0 is consistent with `equals`: equal boards have the same hash code. The `hashCode` contract does not require unequal boards to have different hash codes. |
| `Cell` | 39 | `Cell(int)`: changed conditional boundary (`value > 0` to `value >= 0`) | Equivalent | For `value == 0`, the rest of the condition `value == 1 \|\| (value & (value - 1)) != 0` is false, so 0 is still accepted exactly as before; for all other values the guard behaves the same. |
| `Cell` | 92 | `mergeWith`: changed conditional boundary (`mergedValue > Integer.MAX_VALUE` to `>=`) | Equivalent | `mergedValue` is `2L * value`, an even number (twice a power of two), and `Integer.MAX_VALUE` is odd, so the equality case can never occur. |
| `Cell` | 123 | `hashCode`: replaced int return with 0 | Equivalent | As for `Board.hashCode`, the constant hash 0 is consistent with `equals` and satisfies the specification. |

PIT also timed out on three mutants that negate the `while (merged.size() < size)` loops in `moveLeft`, `moveUp` and `moveDown`; the negated conditions create an infinite loop. PIT counts timeouts as detected mutants, so they are not in the surviving table above.

## 4. Reflection

**1. Which bugs did your first test suite (`tests-v1`) find, and which ones did you find only later? What made the difference?**
ANSWER: The first test suite (`tests-v1`) already exposed all nine bug root causes (through 27 failing test cases). The tests were designed from the specification, with complete oracles for the resulting cells, score, return value, exceptions and unchanged state. The cases that made the difference were boundary and state cases: `new Cell(6)`, size-0 boards, copy independence, slide-only moves, a merge followed by another tile (`[2, 2, 4]`), checks of the score after `moveRight`, many-trial frequency checks for random tiles, the `equals`/`hashCode` contract, and the last-column adjacency check. Later phases did not reveal any additional bug; Phase 5's surviving mutants were all equivalent or not killable by specification-based tests.

**2. Did any bug survive a test suite with high coverage? Why could the suite execute the faulty code without failing?**
ANSWER: High coverage alone was not enough to rule out bugs. At `tests-v1` coverage was already 100% for `Cell` and 98.8% for `Board`, yet 27 tests failed. Coverage only records that code was executed, not that the test checked what the specification promises. For example, the `moveRight` score bug executes every merge line, but a test that only checks the resulting cells (not the score) would pass; the `hashCode` bug executes the return statement, but only an equality/hashCode consistency test detects it; the `addRandomTile` probability bug only shows up when many random outcomes are checked statistically. Precise oracles and dedicated contract tests, not coverage, revealed these faults.

**3. Which bug was hardest to debug? How did the debugger help (or not)?**
ANSWER: The hardest bug to debug was #3, the shallow copy constructor. The failure appeared in `moveLeft`/`moveRight`/`moveUp`/`moveDown` returning `false`, far from the copy constructor. Setting a breakpoint in the copy constructor and in `moveLeft`'s `return` and printing variables with `jdb` showed that `this.grid[0] == previous.grid[0]` was `true` and that `previous` had already been mutated; this explained why `equals(previous)` was true and the move returned `false`. For most of the other bugs, `jdb` confirmed a hypothesis quickly by stopping at the faulty line and printing the local values (for example `merged = [4]` with `tile = 4` in `moveUp`, or `value = 2` in `addRandomTile`). Simple boundary bugs (#1, #2) were visible from the code, but the debugger still confirmed the wrong state.

**4. Which kinds of tests or test-design techniques would you use first next time?**
ANSWER: Next time I would start with equivalence-partition and boundary-value tests for every parameter (including invalid values and zero/negative boundaries), and for every method write an oracle over everything the specification promises: return value, all resulting state, score, exceptions, and what must stay unchanged. I would include copy/aliasing independence tests, `equals`/`hashCode` contract tests, deterministic property tests plus many-trial statistical checks for randomness, and multi-step sequences (merge followed by another tile, slide without merge). Finally, mutation analysis is a useful check on assertion quality after coverage is high.
