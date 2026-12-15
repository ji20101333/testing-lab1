package cn.edu.gtiit.game2048;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link Board}. Extend this class with your own tests (Phase 2).
 *
 * <p>Tip: {@link Board#of(int[][])} builds a board with exactly the cells you want and no
 * random tiles, so the expected result of a move is fully determined.
 */
@DisplayName("Board")
class BoardTest {

    /** Returns the values of all cells of a board, row by row. */
    private static int[][] valuesOf(Board board) {
        int n = board.getSize();
        int[][] values = new int[n][n];
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                values[r][c] = board.getCell(r, c).getValue();
            }
        }
        return values;
    }

    /** Counts the non-empty cells of a board. */
    private static int nonEmptyCount(Board board) {
        int count = 0;
        for (int r = 0; r < board.getSize(); r++) {
            for (int c = 0; c < board.getSize(); c++) {
                if (!board.getCell(r, c).isEmpty()) {
                    count++;
                }
            }
        }
        return count;
    }

    /** Builds a set of positions. */
    private static Set<Board.Position> positions(Board.Position... positions) {
        Set<Board.Position> set = new HashSet<>();
        for (Board.Position position : positions) {
            set.add(position);
        }
        return set;
    }

    @Test
    @DisplayName("Board.of creates a board with exactly the given cells and score 0")
    void ofCreatesTheGivenBoard() {
        int[][] values = {
                {2, 0, 0, 0},
                {0, 4, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 8},
        };
        Board board = Board.of(values);
        assertEquals(4, board.getSize());
        assertEquals(0, board.getScore());
        assertArrayEquals(values, valuesOf(board));
    }

    @Test
    @DisplayName("moving left merges two equal tiles and adds the new tile to the score")
    void moveLeftMergesTwoEqualTiles() {
        Board board = Board.of(new int[][]{
                {2, 2, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        });

        boolean changed = board.moveLeft();

        assertTrue(changed);
        assertArrayEquals(new int[][]{
                {4, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        }, valuesOf(board));
        assertEquals(4, board.getScore());
    }

    @Nested
    @DisplayName("constructors")
    class Constructors {

        @Test
        @DisplayName("the default constructor creates a 4 x 4 board with two random tiles and score 0")
        void defaultConstructorCreatesA4x4BoardWithTwoRandomTiles() {
            Board board = new Board();
            assertEquals(4, board.getSize());
            assertEquals(0, board.getScore());
            assertEquals(2, nonEmptyCount(board));
            for (int r = 0; r < board.getSize(); r++) {
                for (int c = 0; c < board.getSize(); c++) {
                    int value = board.getCell(r, c).getValue();
                    assertTrue(value == 0 || value == 2 || value == 4,
                            "unexpected cell value " + value);
                }
            }
        }

        @Test
        @DisplayName("the sized constructor creates a size x size board with two random tiles and score 0")
        void sizedConstructorCreatesASizeBySizeBoardWithTwoRandomTiles() {
            Board board = new Board(3, new Random(42));
            assertEquals(3, board.getSize());
            assertEquals(0, board.getScore());
            assertEquals(2, nonEmptyCount(board));
            for (int r = 0; r < board.getSize(); r++) {
                for (int c = 0; c < board.getSize(); c++) {
                    int value = board.getCell(r, c).getValue();
                    assertTrue(value == 0 || value == 2 || value == 4,
                            "unexpected cell value " + value);
                }
            }
        }

        @Test
        @DisplayName("a 1 x 1 board holds only one random tile")
        void sizeOneBoardHoldsOnlyOneTile() {
            Board board = new Board(1, new Random(7));
            assertEquals(1, board.getSize());
            assertEquals(0, board.getScore());
            assertEquals(1, nonEmptyCount(board));
            int value = board.getCell(0, 0).getValue();
            assertTrue(value == 2 || value == 4);
        }

        @Test
        @DisplayName("two boards created with the same seed are equal and evolve identically")
        void seededConstructorsAreReproducible() {
            Board first = new Board(4, new Random(2024));
            Board second = new Board(4, new Random(2024));

            assertArrayEquals(valuesOf(first), valuesOf(second));
            assertEquals(first, second);

            assertTrue(first.addRandomTile());
            assertTrue(second.addRandomTile());
            assertArrayEquals(valuesOf(first), valuesOf(second));
        }

        @Test
        @DisplayName("constructors reject sizes zero or negative")
        void constructorsRejectNonPositiveSizes() {
            assertThrows(IllegalArgumentException.class, () -> new Board(0, new Random(1)));
            assertThrows(IllegalArgumentException.class, () -> new Board(-1, new Random(1)));
            assertThrows(IllegalArgumentException.class, () -> new Board(0));
            assertThrows(IllegalArgumentException.class, () -> new Board(-4));
        }

        @Test
        @DisplayName("constructors reject negative sizes")
        void constructorsRejectNegativeSizes() {
            assertThrows(IllegalArgumentException.class, () -> new Board(-1, new Random(1)));
            assertThrows(IllegalArgumentException.class, () -> new Board(-4));
        }

        @Test
        @DisplayName("the constructor rejects a null random generator")
        void constructorRejectsNullRandom() {
            assertThrows(NullPointerException.class, () -> new Board(4, (Random) null));
        }

        @Test
        @DisplayName("the copy constructor copies the size, cells and score")
        void copyConstructorCopiesSizeCellsAndScore() {
            Board original = Board.of(new int[][]{
                    {2, 2, 0, 0},
                    {0, 4, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            });
            original.moveLeft();

            Board copy = new Board(original);

            assertNotSame(original, copy);
            assertEquals(original.getSize(), copy.getSize());
            assertEquals(original.getScore(), copy.getScore());
            assertEquals(4, copy.getScore());
            assertArrayEquals(valuesOf(original), valuesOf(copy));
        }

        @Test
        @DisplayName("the copy constructor rejects null")
        void copyConstructorRejectsNull() {
            assertThrows(NullPointerException.class, () -> new Board((Board) null));
        }

        @Test
        @DisplayName("changing a copy does not change the original and vice versa")
        void copyIsIndependentOfTheOriginal() {
            Board original = Board.of(new int[][]{{2, 0}, {0, 0}});
            Board copy = new Board(original);

            copy.setCell(0, 0, new Cell(8));
            assertEquals(2, original.getCell(0, 0).getValue());

            original.setCell(1, 1, new Cell(4));
            assertEquals(0, copy.getCell(1, 1).getValue());
        }
    }

    @Nested
    @DisplayName("Board.of")
    class Of {

        @Test
        @DisplayName("creates a 1 x 1 board")
        void ofSupportsOneByOneBoards() {
            Board board = Board.of(new int[][]{{2}});
            assertEquals(1, board.getSize());
            assertEquals(0, board.getScore());
            assertEquals(new Cell(2), board.getCell(0, 0));
        }

        @Test
        @DisplayName("accepts any square size")
        void ofAcceptsAnySquareSize() {
            int[][] values = {
                    {2, 4, 8},
                    {0, 0, 0},
                    {16, 0, 32},
            };
            Board board = Board.of(values);
            assertEquals(3, board.getSize());
            assertArrayEquals(values, valuesOf(board));
        }

        @Test
        @DisplayName("rejects a null matrix")
        void ofRejectsNullMatrix() {
            assertThrows(NullPointerException.class, () -> Board.of((int[][]) null));
        }

        @Test
        @DisplayName("rejects a null row")
        void ofRejectsNullRow() {
            int[][] values = {{2, 0}, {0, 0}};
            values[1] = null;
            assertThrows(NullPointerException.class, () -> Board.of(values));
        }

        @Test
        @DisplayName("rejects an empty matrix")
        void ofRejectsEmptyMatrix() {
            assertThrows(IllegalArgumentException.class, () -> Board.of(new int[0][0]));
        }

        @Test
        @DisplayName("rejects a non-square matrix")
        void ofRejectsNonSquareMatrix() {
            assertThrows(IllegalArgumentException.class,
                    () -> Board.of(new int[][]{{2, 0}, {2}}));
            assertThrows(IllegalArgumentException.class,
                    () -> Board.of(new int[][]{{2, 0, 0}, {0, 0, 0}}));
        }

        @ParameterizedTest(name = "rejects invalid cell value {0}")
        @ValueSource(ints = {-1, -2, 1, 3, 6, 12, 100})
        void ofRejectsInvalidCellValues(int value) {
            assertThrows(IllegalArgumentException.class,
                    () -> Board.of(new int[][]{{value}}));
        }

        @Test
        @DisplayName("the seeded factory rejects a null random generator")
        void ofWithRandomRejectsNullRandom() {
            assertThrows(NullPointerException.class,
                    () -> Board.of(new int[][]{{0}}, null));
        }

        @Test
        @DisplayName("boards created with the same seed and cells evolve identically")
        void ofWithSeededRandomIsReproducible() {
            Board first = Board.of(new int[4][4], new Random(31));
            Board second = Board.of(new int[4][4], new Random(31));
            for (int i = 0; i < 5; i++) {
                assertTrue(first.addRandomTile());
                assertTrue(second.addRandomTile());
                assertArrayEquals(valuesOf(first), valuesOf(second));
            }
        }
    }

    @Nested
    @DisplayName("queries")
    class Queries {

        @Test
        @DisplayName("getSize returns the side length")
        void getSizeReturnsTheSideLength() {
            assertEquals(1, Board.of(new int[1][1]).getSize());
            assertEquals(2, Board.of(new int[2][2]).getSize());
            assertEquals(4, Board.of(new int[4][4]).getSize());
        }

        @Test
        @DisplayName("a new board has score 0")
        void getScoreIsZeroForANewBoard() {
            assertEquals(0, Board.of(new int[][]{{2, 4}, {8, 16}}).getScore());
            assertEquals(0, new Board(2, new Random(1)).getScore());
        }

        @Test
        @DisplayName("getCell returns the cell at each position")
        void getCellReturnsTheCellAtTheGivenPosition() {
            Board board = Board.of(new int[][]{{2, 4}, {8, 16}});
            assertEquals(new Cell(2), board.getCell(0, 0));
            assertEquals(new Cell(4), board.getCell(0, 1));
            assertEquals(new Cell(8), board.getCell(1, 0));
            assertEquals(new Cell(16), board.getCell(1, 1));
        }

        @Test
        @DisplayName("getCell rejects positions outside the board")
        void getCellRejectsPositionsOutsideTheBoard() {
            Board board = Board.of(new int[2][2]);
            assertThrows(IndexOutOfBoundsException.class, () -> board.getCell(-1, 0));
            assertThrows(IndexOutOfBoundsException.class, () -> board.getCell(0, -1));
            assertThrows(IndexOutOfBoundsException.class, () -> board.getCell(2, 0));
            assertThrows(IndexOutOfBoundsException.class, () -> board.getCell(0, 2));
        }

        @Test
        @DisplayName("setCell replaces the cell and does not change the score")
        void setCellReplacesTheCellWithoutChangingTheScore() {
            Board board = Board.of(new int[][]{{2, 4}, {8, 16}});

            board.setCell(0, 0, new Cell(32));
            assertEquals(new Cell(32), board.getCell(0, 0));
            assertEquals(0, board.getScore());

            board.setCell(1, 1, Cell.EMPTY);
            assertEquals(Cell.EMPTY, board.getCell(1, 1));
            assertEquals(0, board.getScore());
        }

        @Test
        @DisplayName("setCell rejects a null cell with IllegalArgumentException")
        void setCellRejectsNullCell() {
            Board board = Board.of(new int[][]{{0}});
            assertThrows(IllegalArgumentException.class, () -> board.setCell(0, 0, null));
            assertEquals(Cell.EMPTY, board.getCell(0, 0));
        }

        @Test
        @DisplayName("setCell rejects positions outside the board")
        void setCellRejectsPositionsOutsideTheBoard() {
            Board board = Board.of(new int[2][2]);
            assertThrows(IndexOutOfBoundsException.class,
                    () -> board.setCell(-1, 0, new Cell(2)));
            assertThrows(IndexOutOfBoundsException.class,
                    () -> board.setCell(0, -1, new Cell(2)));
            assertThrows(IndexOutOfBoundsException.class,
                    () -> board.setCell(2, 0, new Cell(2)));
            assertThrows(IndexOutOfBoundsException.class,
                    () -> board.setCell(0, 2, new Cell(2)));
        }

        @Test
        @DisplayName("getEmptyPositions returns exactly the empty cells")
        void getEmptyPositionsReturnsExactlyTheEmptyCells() {
            Board board = Board.of(new int[][]{{0, 2}, {4, 0}});
            assertEquals(
                    positions(new Board.Position(0, 0), new Board.Position(1, 1)),
                    board.getEmptyPositions());
        }

        @Test
        @DisplayName("getEmptyPositions returns all positions of an empty board")
        void getEmptyPositionsReturnsAllCellsOfAnEmptyBoard() {
            Board board = Board.of(new int[2][2]);
            assertEquals(
                    positions(
                            new Board.Position(0, 0),
                            new Board.Position(0, 1),
                            new Board.Position(1, 0),
                            new Board.Position(1, 1)),
                    board.getEmptyPositions());
        }

        @Test
        @DisplayName("getEmptyPositions returns an empty set when the board is full")
        void getEmptyPositionsIsEmptyWhenTheBoardIsFull() {
            Board board = Board.of(new int[][]{{2, 4}, {8, 16}});
            assertTrue(board.getEmptyPositions().isEmpty());
        }

        @Test
        @DisplayName("getEmptyPositions returns a new set on every call")
        void getEmptyPositionsReturnsANewSet() {
            Board board = Board.of(new int[2][2]);
            Set<Board.Position> first = board.getEmptyPositions();
            first.clear();
            assertEquals(4, board.getEmptyPositions().size());
        }

        @Test
        @DisplayName("hasEmptyCells is true if and only if some cell is empty")
        void hasEmptyCellsReflectsTheBoard() {
            assertTrue(Board.of(new int[][]{{2, 0}, {4, 8}}).hasEmptyCells());
            assertTrue(Board.of(new int[2][2]).hasEmptyCells());
            assertFalse(Board.of(new int[][]{{2, 4}, {8, 16}}).hasEmptyCells());
        }

        @Test
        @DisplayName("isFull is true if and only if no cell is empty")
        void isFullReflectsTheBoard() {
            assertTrue(Board.of(new int[][]{{2, 4}, {8, 16}}).isFull());
            assertFalse(Board.of(new int[][]{{2, 0}, {8, 16}}).isFull());
            assertFalse(Board.of(new int[2][2]).isFull());
        }

        @Test
        @DisplayName("getMaxValue is 0 when every cell is empty")
        void getMaxValueIsZeroOnAnEmptyBoard() {
            assertEquals(0, Board.of(new int[3][3]).getMaxValue());
        }

        @Test
        @DisplayName("getMaxValue returns the largest value wherever it is")
        void getMaxValueReturnsTheLargestValue() {
            Board board = Board.of(new int[][]{
                    {2, 4, 8},
                    {16, 32, 0},
                    {0, 0, 64},
            });
            assertEquals(64, board.getMaxValue());
            assertEquals(1024, Board.of(new int[][]{{1024, 2}, {4, 8}}).getMaxValue());
        }

        @Test
        @DisplayName("isWinningBoard is false when every tile is below 2048")
        void isWinningBoardIsFalseBelow2048() {
            Board board = Board.of(new int[][]{{1024, 512}, {2, 4}});
            assertFalse(board.isWinningBoard());
        }

        @Test
        @DisplayName("isWinningBoard is true at 2048 and above")
        void isWinningBoardIsTrueAt2048AndAbove() {
            assertTrue(Board.of(new int[][]{{2048}}).isWinningBoard());
            assertTrue(Board.of(new int[][]{{2, 2048}, {4, 8}}).isWinningBoard());
            assertTrue(Board.of(new int[][]{{2, 0}, {0, 4096}}).isWinningBoard());
        }

        @Test
        @DisplayName("isLosingBoard is true on a full board with no equal neighbours")
        void isLosingBoardIsTrueOnAFullBoardWithNoMergeableNeighbours() {
            Board board = Board.of(new int[][]{
                    {2, 4, 2, 4},
                    {4, 2, 4, 2},
                    {2, 4, 2, 4},
                    {4, 2, 4, 2},
            });
            assertTrue(board.isLosingBoard());
            assertTrue(Board.of(new int[][]{{2, 4}, {4, 2}}).isLosingBoard());
            assertTrue(Board.of(new int[][]{{2}}).isLosingBoard());
        }

        @Test
        @DisplayName("isLosingBoard is false when the board has an empty cell")
        void isLosingBoardIsFalseWithAnEmptyCell() {
            Board board = Board.of(new int[][]{
                    {2, 4, 2, 4},
                    {4, 2, 4, 2},
                    {2, 4, 2, 4},
                    {4, 2, 4, 0},
            });
            assertFalse(board.isLosingBoard());
        }

        @Test
        @DisplayName("isLosingBoard is false when two horizontal neighbours can merge")
        void isLosingBoardIsFalseWithHorizontalNeighbours() {
            assertFalse(Board.of(new int[][]{{2, 2}, {4, 8}}).isLosingBoard());
            Board lastTwoColumns = Board.of(new int[][]{
                    {4, 8, 2, 2},
                    {8, 16, 32, 64},
                    {2, 4, 8, 16},
                    {4, 8, 16, 32},
            });
            assertFalse(lastTwoColumns.isLosingBoard());
        }

        @Test
        @DisplayName("isLosingBoard is false when two vertical neighbours can merge")
        void isLosingBoardIsFalseWithVerticalNeighbours() {
            assertFalse(Board.of(new int[][]{{2, 4}, {2, 8}}).isLosingBoard());
        }

        @Test
        @DisplayName("isLosingBoard checks vertical neighbours in the last column")
        void isLosingBoardChecksTheLastColumn() {
            assertFalse(Board.of(new int[][]{{4, 2}, {8, 2}}).isLosingBoard());
        }

        @Test
        @DisplayName("Position.toString returns (row, col)")
        void positionToStringIsRowAndColumn() {
            assertEquals("(1, 2)", new Board.Position(1, 2).toString());
        }
    }

    @Nested
    @DisplayName("move")
    class MoveDispatch {

        @Test
        @DisplayName("move rejects a null direction")
        void moveRejectsNullDirection() {
            Board board = Board.of(new int[2][2]);
            assertThrows(NullPointerException.class, () -> board.move(null));
        }

        @Test
        @DisplayName("move LEFT moves the tiles left")
        void moveLeftDispatchesToMoveLeft() {
            Board board = Board.of(new int[][]{{0, 0}, {2, 2}});
            assertTrue(board.move(Board.Direction.LEFT));
            assertArrayEquals(new int[][]{{0, 0}, {4, 0}}, valuesOf(board));
            assertEquals(4, board.getScore());
        }

        @Test
        @DisplayName("move RIGHT moves the tiles right")
        void moveRightDispatchesToMoveRight() {
            Board board = Board.of(new int[][]{{2, 2}, {0, 0}});
            assertTrue(board.move(Board.Direction.RIGHT));
            assertArrayEquals(new int[][]{{0, 4}, {0, 0}}, valuesOf(board));
            assertEquals(4, board.getScore());
        }

        @Test
        @DisplayName("move UP moves the tiles up")
        void moveUpDispatchesToMoveUp() {
            Board board = Board.of(new int[][]{{2, 0}, {2, 0}});
            assertTrue(board.move(Board.Direction.UP));
            assertArrayEquals(new int[][]{{4, 0}, {0, 0}}, valuesOf(board));
            assertEquals(4, board.getScore());
        }

        @Test
        @DisplayName("move DOWN moves the tiles down")
        void moveDownDispatchesToMoveDown() {
            Board board = Board.of(new int[][]{{2, 0}, {2, 0}});
            assertTrue(board.move(Board.Direction.DOWN));
            assertArrayEquals(new int[][]{{0, 0}, {4, 0}}, valuesOf(board));
            assertEquals(4, board.getScore());
        }

        @Test
        @DisplayName("moves that cannot change the board return false and leave it unchanged")
        void movesThatChangeNothingReturnFalse() {
            Board board = Board.of(new int[][]{{2, 4}, {8, 16}});
            int[][] before = valuesOf(board);
            for (Board.Direction direction : Board.Direction.values()) {
                assertFalse(board.move(direction));
                assertArrayEquals(before, valuesOf(board));
                assertEquals(0, board.getScore());
            }
        }
    }

    @Nested
    @DisplayName("moveLeft")
    class MoveLeft {

        @Test
        @DisplayName("slides tiles to the left without merging")
        void slidesTilesToTheLeft() {
            Board board = Board.of(new int[][]{{0, 2}, {4, 0}});
            assertTrue(board.moveLeft());
            assertArrayEquals(new int[][]{{2, 0}, {4, 0}}, valuesOf(board));
            assertEquals(0, board.getScore());
        }

        @Test
        @DisplayName("does not merge a tile produced by a merge in the same move")
        void doesNotMergeATileProducedInTheSameMove() {
            Board board = Board.of(new int[][]{
                    {2, 2, 4, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            });
            assertTrue(board.moveLeft());
            assertArrayEquals(new int[][]{
                    {4, 4, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(4, board.getScore());
        }

        @Test
        @DisplayName("merges the tiles closest to the left edge first")
        void mergesTheTilesClosestToTheLeftEdgeFirst() {
            Board board = Board.of(new int[][]{
                    {2, 2, 2, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            });
            assertTrue(board.moveLeft());
            assertArrayEquals(new int[][]{
                    {4, 2, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(4, board.getScore());
        }

        @Test
        @DisplayName("merges four equal tiles into two pairs")
        void mergesFourEqualTilesIntoTwoPairs() {
            Board board = Board.of(new int[][]{
                    {2, 2, 2, 2},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            });
            assertTrue(board.moveLeft());
            assertArrayEquals(new int[][]{
                    {4, 4, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(8, board.getScore());
        }

        @Test
        @DisplayName("merges equal tiles separated by gaps")
        void mergesTilesAcrossGaps() {
            Board board = Board.of(new int[][]{
                    {2, 0, 2, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            });
            assertTrue(board.moveLeft());
            assertArrayEquals(new int[][]{
                    {4, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(4, board.getScore());
        }

        @Test
        @DisplayName("does not merge different neighbours")
        void doesNotMergeDifferentNeighbours() {
            Board board = Board.of(new int[][]{
                    {2, 4, 8, 16},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            });
            assertFalse(board.moveLeft());
            assertArrayEquals(new int[][]{
                    {2, 4, 8, 16},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(0, board.getScore());
        }

        @Test
        @DisplayName("applies independently to every row")
        void appliesIndependentlyToEveryRow() {
            Board board = Board.of(new int[][]{
                    {0, 2, 0, 2},
                    {4, 4, 8, 8},
                    {0, 0, 0, 2},
                    {2, 4, 0, 0},
            });
            assertTrue(board.moveLeft());
            assertArrayEquals(new int[][]{
                    {4, 0, 0, 0},
                    {8, 16, 0, 0},
                    {2, 0, 0, 0},
                    {2, 4, 0, 0},
            }, valuesOf(board));
            assertEquals(28, board.getScore());
        }

        @Test
        @DisplayName("does nothing on a 1 x 1 board")
        void doesNothingOnAOneByOneBoard() {
            Board board = Board.of(new int[][]{{2}});
            assertFalse(board.moveLeft());
            assertArrayEquals(new int[][]{{2}}, valuesOf(board));
            assertEquals(0, board.getScore());
        }
    }

    @Nested
    @DisplayName("moveRight")
    class MoveRight {

        @Test
        @DisplayName("slides tiles to the right without merging")
        void slidesTilesToTheRight() {
            Board board = Board.of(new int[][]{{2, 0}, {4, 0}});
            assertTrue(board.moveRight());
            assertArrayEquals(new int[][]{{0, 2}, {0, 4}}, valuesOf(board));
            assertEquals(0, board.getScore());
        }

        @Test
        @DisplayName("merges two equal tiles and adds the new value to the score")
        void mergesTwoEqualTiles() {
            Board board = Board.of(new int[][]{
                    {0, 0, 2, 2},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            });
            assertTrue(board.moveRight());
            assertArrayEquals(new int[][]{
                    {0, 0, 0, 4},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(4, board.getScore());
        }

        @Test
        @DisplayName("does not merge a tile produced by a merge in the same move")
        void doesNotMergeATileProducedInTheSameMove() {
            Board board = Board.of(new int[][]{
                    {0, 2, 2, 4},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            });
            assertTrue(board.moveRight());
            assertArrayEquals(new int[][]{
                    {0, 0, 4, 4},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(4, board.getScore());
        }

        @Test
        @DisplayName("merges the tiles closest to the right edge first")
        void mergesTheTilesClosestToTheRightEdgeFirst() {
            Board board = Board.of(new int[][]{
                    {0, 2, 2, 2},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            });
            assertTrue(board.moveRight());
            assertArrayEquals(new int[][]{
                    {0, 0, 2, 4},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(4, board.getScore());
        }

        @Test
        @DisplayName("merges four equal tiles into two pairs")
        void mergesFourEqualTilesIntoTwoPairs() {
            Board board = Board.of(new int[][]{
                    {2, 2, 2, 2},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            });
            assertTrue(board.moveRight());
            assertArrayEquals(new int[][]{
                    {0, 0, 4, 4},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(8, board.getScore());
        }

        @Test
        @DisplayName("merges equal tiles separated by gaps")
        void mergesTilesAcrossGaps() {
            Board board = Board.of(new int[][]{
                    {2, 0, 2, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            });
            assertTrue(board.moveRight());
            assertArrayEquals(new int[][]{
                    {0, 0, 0, 4},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(4, board.getScore());
        }

        @Test
        @DisplayName("does not merge different neighbours")
        void doesNotMergeDifferentNeighbours() {
            Board board = Board.of(new int[][]{
                    {2, 4, 8, 16},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            });
            assertFalse(board.moveRight());
            assertArrayEquals(new int[][]{
                    {2, 4, 8, 16},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(0, board.getScore());
        }

        @Test
        @DisplayName("applies independently to every row")
        void appliesIndependentlyToEveryRow() {
            Board board = Board.of(new int[][]{
                    {2, 0, 2, 0},
                    {8, 8, 4, 4},
                    {2, 0, 0, 0},
                    {0, 0, 4, 8},
            });
            assertTrue(board.moveRight());
            assertArrayEquals(new int[][]{
                    {0, 0, 0, 4},
                    {0, 0, 16, 8},
                    {0, 0, 0, 2},
                    {0, 0, 4, 8},
            }, valuesOf(board));
            assertEquals(28, board.getScore());
        }

        @Test
        @DisplayName("does nothing on a 1 x 1 board")
        void doesNothingOnAOneByOneBoard() {
            Board board = Board.of(new int[][]{{2}});
            assertFalse(board.moveRight());
            assertArrayEquals(new int[][]{{2}}, valuesOf(board));
            assertEquals(0, board.getScore());
        }
    }

    @Nested
    @DisplayName("moveUp")
    class MoveUp {

        @Test
        @DisplayName("slides tiles up without merging")
        void slidesTilesUp() {
            Board board = Board.of(new int[][]{{0, 0}, {2, 4}});
            assertTrue(board.moveUp());
            assertArrayEquals(new int[][]{{2, 4}, {0, 0}}, valuesOf(board));
            assertEquals(0, board.getScore());
        }

        @Test
        @DisplayName("merges two equal tiles and adds the new value to the score")
        void mergesTwoEqualTiles() {
            Board board = Board.of(new int[][]{
                    {2, 0, 0, 0},
                    {2, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            });
            assertTrue(board.moveUp());
            assertArrayEquals(new int[][]{
                    {4, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(4, board.getScore());
        }

        @Test
        @DisplayName("does not merge a tile produced by a merge in the same move")
        void doesNotMergeATileProducedInTheSameMove() {
            Board board = Board.of(new int[][]{
                    {2, 0, 0, 0},
                    {2, 0, 0, 0},
                    {4, 0, 0, 0},
                    {0, 0, 0, 0},
            });
            assertTrue(board.moveUp());
            assertArrayEquals(new int[][]{
                    {4, 0, 0, 0},
                    {4, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(4, board.getScore());
        }

        @Test
        @DisplayName("merges the tiles closest to the top edge first")
        void mergesTheTilesClosestToTheTopEdgeFirst() {
            Board board = Board.of(new int[][]{
                    {2, 0, 0, 0},
                    {2, 0, 0, 0},
                    {2, 0, 0, 0},
                    {0, 0, 0, 0},
            });
            assertTrue(board.moveUp());
            assertArrayEquals(new int[][]{
                    {4, 0, 0, 0},
                    {2, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(4, board.getScore());
        }

        @Test
        @DisplayName("merges four equal tiles into two pairs")
        void mergesFourEqualTilesIntoTwoPairs() {
            Board board = Board.of(new int[][]{
                    {2, 0, 0, 0},
                    {2, 0, 0, 0},
                    {2, 0, 0, 0},
                    {2, 0, 0, 0},
            });
            assertTrue(board.moveUp());
            assertArrayEquals(new int[][]{
                    {4, 0, 0, 0},
                    {4, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(8, board.getScore());
        }

        @Test
        @DisplayName("merges equal tiles separated by gaps")
        void mergesTilesAcrossGaps() {
            Board board = Board.of(new int[][]{
                    {2, 0, 0, 0},
                    {0, 0, 0, 0},
                    {2, 0, 0, 0},
                    {0, 0, 0, 0},
            });
            assertTrue(board.moveUp());
            assertArrayEquals(new int[][]{
                    {4, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(4, board.getScore());
        }

        @Test
        @DisplayName("does not merge different neighbours")
        void doesNotMergeDifferentNeighbours() {
            Board board = Board.of(new int[][]{
                    {2, 0, 0, 0},
                    {4, 0, 0, 0},
                    {8, 0, 0, 0},
                    {16, 0, 0, 0},
            });
            assertFalse(board.moveUp());
            assertArrayEquals(new int[][]{
                    {2, 0, 0, 0},
                    {4, 0, 0, 0},
                    {8, 0, 0, 0},
                    {16, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(0, board.getScore());
        }

        @Test
        @DisplayName("applies independently to every column")
        void appliesIndependentlyToEveryColumn() {
            Board board = Board.of(new int[][]{
                    {0, 4, 2, 8},
                    {2, 4, 4, 0},
                    {0, 8, 4, 0},
                    {2, 0, 4, 0},
            });
            assertTrue(board.moveUp());
            assertArrayEquals(new int[][]{
                    {4, 8, 2, 8},
                    {0, 8, 8, 0},
                    {0, 0, 4, 0},
                    {0, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(20, board.getScore());
        }

        @Test
        @DisplayName("does nothing on a 1 x 1 board")
        void doesNothingOnAOneByOneBoard() {
            Board board = Board.of(new int[][]{{2}});
            assertFalse(board.moveUp());
            assertArrayEquals(new int[][]{{2}}, valuesOf(board));
            assertEquals(0, board.getScore());
        }
    }

    @Nested
    @DisplayName("moveDown")
    class MoveDown {

        @Test
        @DisplayName("slides tiles down without merging")
        void slidesTilesDown() {
            Board board = Board.of(new int[][]{
                    {2, 0, 0, 0},
                    {4, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            });
            assertTrue(board.moveDown());
            assertArrayEquals(new int[][]{
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {2, 0, 0, 0},
                    {4, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(0, board.getScore());
        }

        @Test
        @DisplayName("merges two equal tiles and adds the new value to the score")
        void mergesTwoEqualTiles() {
            Board board = Board.of(new int[][]{
                    {2, 0, 0, 0},
                    {2, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
            });
            assertTrue(board.moveDown());
            assertArrayEquals(new int[][]{
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {4, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(4, board.getScore());
        }

        @Test
        @DisplayName("does not merge a tile produced by a merge in the same move")
        void doesNotMergeATileProducedInTheSameMove() {
            Board board = Board.of(new int[][]{
                    {4, 0, 0, 0},
                    {4, 0, 0, 0},
                    {8, 0, 0, 0},
                    {0, 0, 0, 0},
            });
            assertTrue(board.moveDown());
            assertArrayEquals(new int[][]{
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {8, 0, 0, 0},
                    {8, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(8, board.getScore());
        }

        @Test
        @DisplayName("merges the tiles closest to the bottom edge first")
        void mergesTheTilesClosestToTheBottomEdgeFirst() {
            Board board = Board.of(new int[][]{
                    {2, 0, 0, 0},
                    {2, 0, 0, 0},
                    {2, 0, 0, 0},
                    {0, 0, 0, 0},
            });
            assertTrue(board.moveDown());
            assertArrayEquals(new int[][]{
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {2, 0, 0, 0},
                    {4, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(4, board.getScore());
        }

        @Test
        @DisplayName("merges four equal tiles into two pairs")
        void mergesFourEqualTilesIntoTwoPairs() {
            Board board = Board.of(new int[][]{
                    {2, 0, 0, 0},
                    {2, 0, 0, 0},
                    {2, 0, 0, 0},
                    {2, 0, 0, 0},
            });
            assertTrue(board.moveDown());
            assertArrayEquals(new int[][]{
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {4, 0, 0, 0},
                    {4, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(8, board.getScore());
        }

        @Test
        @DisplayName("merges equal tiles separated by gaps")
        void mergesTilesAcrossGaps() {
            Board board = Board.of(new int[][]{
                    {2, 0, 0, 0},
                    {0, 0, 0, 0},
                    {2, 0, 0, 0},
                    {0, 0, 0, 0},
            });
            assertTrue(board.moveDown());
            assertArrayEquals(new int[][]{
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {4, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(4, board.getScore());
        }

        @Test
        @DisplayName("does not merge different neighbours")
        void doesNotMergeDifferentNeighbours() {
            Board board = Board.of(new int[][]{
                    {2, 0, 0, 0},
                    {4, 0, 0, 0},
                    {8, 0, 0, 0},
                    {16, 0, 0, 0},
            });
            assertFalse(board.moveDown());
            assertArrayEquals(new int[][]{
                    {2, 0, 0, 0},
                    {4, 0, 0, 0},
                    {8, 0, 0, 0},
                    {16, 0, 0, 0},
            }, valuesOf(board));
            assertEquals(0, board.getScore());
        }

        @Test
        @DisplayName("applies independently to every column")
        void appliesIndependentlyToEveryColumn() {
            Board board = Board.of(new int[][]{
                    {0, 4, 2, 0},
                    {2, 0, 2, 0},
                    {4, 0, 2, 0},
                    {0, 0, 0, 0},
            });
            assertTrue(board.moveDown());
            assertArrayEquals(new int[][]{
                    {0, 0, 0, 0},
                    {0, 0, 0, 0},
                    {2, 0, 2, 0},
                    {4, 4, 4, 0},
            }, valuesOf(board));
            assertEquals(4, board.getScore());
        }

        @Test
        @DisplayName("does nothing on a 1 x 1 board")
        void doesNothingOnAOneByOneBoard() {
            Board board = Board.of(new int[][]{{2}});
            assertFalse(board.moveDown());
            assertArrayEquals(new int[][]{{2}}, valuesOf(board));
            assertEquals(0, board.getScore());
        }
    }

    @Test
    @DisplayName("the score accumulates over several moves")
    void scoreAccumulatesOverSeveralMoves() {
        Board board = Board.of(new int[][]{
                {4, 4, 4, 4},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        });

        assertTrue(board.moveLeft());
        assertArrayEquals(new int[][]{
                {8, 8, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        }, valuesOf(board));
        assertEquals(16, board.getScore());

        assertTrue(board.moveLeft());
        assertArrayEquals(new int[][]{
                {16, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        }, valuesOf(board));
        assertEquals(32, board.getScore());

        assertFalse(board.moveLeft());
        assertEquals(32, board.getScore());
    }

    @Nested
    @DisplayName("addRandomTile")
    class AddRandomTile {

        @Test
        @DisplayName("adds exactly one 2 or 4 in an empty cell and keeps the score")
        void addsExactlyOneTileInAnEmptyCell() {
            Board board = Board.of(new int[][]{{8, 0}, {0, 0}}, new Random(5));
            Set<Board.Position> emptyBefore = board.getEmptyPositions();

            assertTrue(board.addRandomTile());

            assertEquals(0, board.getScore());
            assertEquals(8, board.getCell(0, 0).getValue());
            int newRow = -1;
            int newCol = -1;
            int newTiles = 0;
            for (int r = 0; r < 2; r++) {
                for (int c = 0; c < 2; c++) {
                    if (r == 0 && c == 0) {
                        continue;
                    }
                    int value = board.getCell(r, c).getValue();
                    if (value != 0) {
                        newTiles++;
                        newRow = r;
                        newCol = c;
                        assertTrue(value == 2 || value == 4, "unexpected value " + value);
                    }
                }
            }
            assertEquals(1, newTiles);
            assertTrue(emptyBefore.contains(new Board.Position(newRow, newCol)));
            assertEquals(2, nonEmptyCount(board));
        }

        @Test
        @DisplayName("returns false and changes nothing when the board is full")
        void returnsFalseOnAFullBoard() {
            Board board = Board.of(new int[][]{{2, 4}, {8, 16}});
            int[][] before = valuesOf(board);

            assertFalse(board.addRandomTile());

            assertArrayEquals(before, valuesOf(board));
            assertEquals(0, board.getScore());
        }

        @Test
        @DisplayName("fills the only empty cell of an almost full board")
        void fillsTheOnlyEmptyCell() {
            Board board = Board.of(new int[][]{{2, 4}, {8, 0}}, new Random(9));

            assertTrue(board.addRandomTile());

            int value = board.getCell(1, 1).getValue();
            assertTrue(value == 2 || value == 4);
            assertEquals(2, board.getCell(0, 0).getValue());
            assertEquals(4, board.getCell(0, 1).getValue());
            assertEquals(8, board.getCell(1, 0).getValue());
            assertTrue(board.isFull());
            assertEquals(0, board.getScore());
        }

        @Test
        @DisplayName("is reproducible with the same seed")
        void isReproducibleWithTheSameSeed() {
            Board first = Board.of(new int[4][4], new Random(77));
            Board second = Board.of(new int[4][4], new Random(77));

            for (int i = 0; i < 5; i++) {
                assertTrue(first.addRandomTile());
                assertTrue(second.addRandomTile());
                assertArrayEquals(valuesOf(first), valuesOf(second));
            }
        }

        @Test
        @DisplayName("can be called until the board is full, then returns false")
        void canBeCalledUntilTheBoardIsFull() {
            Board board = Board.of(new int[2][2], new Random(3));

            for (int i = 1; i <= 4; i++) {
                assertTrue(board.addRandomTile());
                assertEquals(i, nonEmptyCount(board));
            }
            assertTrue(board.isFull());

            int[][] before = valuesOf(board);
            assertFalse(board.addRandomTile());
            assertArrayEquals(before, valuesOf(board));
            assertEquals(0, board.getScore());
        }

        @Test
        @DisplayName("produces a 4 about one time in ten and otherwise a 2")
        void producesFoursAboutOneTenthOfTheTime() {
            int trials = 3000;
            int fours = 0;
            Random random = new Random(12345);
            for (int i = 0; i < trials; i++) {
                Board board = Board.of(new int[][]{{0}}, random);
                assertTrue(board.addRandomTile());
                int value = board.getCell(0, 0).getValue();
                assertTrue(value == 2 || value == 4);
                if (value == 4) {
                    fours++;
                }
            }
            assertTrue(fours >= 210 && fours <= 390,
                    "expected about 300 fours in 3000 trials, got " + fours);
        }

        @Test
        @DisplayName("chooses empty cells uniformly at random")
        void choosesEmptyCellsUniformly() {
            int trials = 8000;
            int[] counts = new int[16];
            Random random = new Random(12345);
            for (int i = 0; i < trials; i++) {
                Board board = Board.of(new int[4][4], random);
                assertTrue(board.addRandomTile());
                for (int r = 0; r < 4; r++) {
                    for (int c = 0; c < 4; c++) {
                        if (!board.getCell(r, c).isEmpty()) {
                            counts[r * 4 + c]++;
                        }
                    }
                }
            }
            for (int i = 0; i < counts.length; i++) {
                assertTrue(counts[i] >= 350 && counts[i] <= 650,
                        "cell " + i + " was chosen " + counts[i] + " times in " + trials + " trials");
            }
        }
    }

    @Nested
    @DisplayName("equals, hashCode and toString")
    class ObjectMethods {

        @Test
        @DisplayName("equals is reflexive and compares size, cells and score")
        void equalsComparesSizeCellsAndScore() {
            int[][] values = {{2, 4}, {8, 16}};
            Board first = Board.of(values);
            Board second = Board.of(values);

            assertEquals(first, first);
            assertEquals(first, second);
            assertEquals(second, first);

            assertNotEquals(first, Board.of(new int[][]{{2, 4}, {8, 32}}));
            assertNotEquals(first, Board.of(new int[][]{{2}}));

            Board merged = Board.of(new int[][]{{2, 2}, {0, 0}});
            merged.moveLeft();
            Board sameCellsDifferentScore = Board.of(new int[][]{{4, 0}, {0, 0}});
            assertNotEquals(merged, sameCellsDifferentScore);
        }

        @Test
        @DisplayName("equals ignores the random generator")
        void equalsIgnoresTheRandomGenerator() {
            Board first = Board.of(new int[][]{{2, 0}, {0, 4}}, new Random(1));
            Board second = Board.of(new int[][]{{2, 0}, {0, 4}}, new Random(2));
            assertEquals(first, second);
        }

        @Test
        @DisplayName("equals returns false for null and for another type")
        void equalsReturnsFalseForNullOrAnotherType() {
            Board board = Board.of(new int[][]{{2}});
            assertFalse(board.equals(null));
            assertFalse(board.equals("board"));
            assertFalse(board.equals(new Object()));
        }

        @Test
        @DisplayName("hashCode is consistent with equals")
        void hashCodeIsConsistentWithEquals() {
            int[][] values = {{2, 4}, {8, 16}};
            Board first = Board.of(values);
            Board second = Board.of(values);

            assertEquals(first, second);
            assertEquals(first.hashCode(), second.hashCode());
            assertEquals(first.hashCode(), first.hashCode());
        }

        @Test
        @DisplayName("toString starts with the score and draws the grid")
        void toStringStartsWithTheScoreAndDrawsTheGrid() {
            Board board = Board.of(new int[][]{{2, 0}, {0, 4}});
            String text = board.toString();
            assertTrue(text.startsWith("Score: 0"), text);
            assertTrue(text.contains("2"), text);
            assertTrue(text.contains("4"), text);

            Board merged = Board.of(new int[][]{{2, 2}, {0, 0}});
            merged.moveLeft();
            assertTrue(merged.toString().startsWith("Score: 4"), merged.toString());
        }
    }
}
