# Lab report: Testing and Debugging 2048

Team members:

## 1. Metrics

Fill in one row per stage. Use the figures for `Cell` and `Board` (the reports exclude `MainCLI`).

| Stage (tag) | Tests (passing / total) | Cell: instr. / branch coverage | Board: instr. / branch coverage | Cell: mutation score | Board: mutation score |
|---|---|---|---|---|---|
| Baseline (`tests-v1`) | 110 / 137 | 100.0% / 100.0% | 99.4% / 98.8% | n/a | n/a |
| After improving coverage (`tests-v2`) | 111 / 138 | 100.0% / 100.0% | 99.8% / 99.4% | n/a | n/a |
| After fixing bugs (`fixed`) | | | | | |
| Final (`final`) | | | | | |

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
| | | | | |

## 4. Reflection

Answer briefly.

1. Which bugs did your first test suite (`tests-v1`) find, and which ones did you find only later? What made
   the difference?
2. Did any bug survive a test suite with high coverage? Why could the suite execute the faulty code without
   failing?
3. Which bug was hardest to debug? How did the debugger help (or not)?
4. Which kinds of tests or test-design techniques would you use first next time?
