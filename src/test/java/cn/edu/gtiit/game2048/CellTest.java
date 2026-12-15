package cn.edu.gtiit.game2048;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link Cell}. Extend this class with your own tests (Phase 2).
 */
@DisplayName("Cell")
class CellTest {

    @Test
    @DisplayName("a cell with value 0 is empty and equals Cell.EMPTY")
    void cellWithValueZeroIsEmpty() {
        Cell cell = new Cell(0);
        assertTrue(cell.isEmpty());
        assertEquals(0, cell.getValue());
        assertEquals(Cell.EMPTY, cell);
    }

    @Test
    @DisplayName("a cell with value 2 is not empty")
    void cellWithValueTwoIsNotEmpty() {
        Cell cell = new Cell(2);
        assertFalse(cell.isEmpty());
        assertEquals(2, cell.getValue());
    }

    @Nested
    @DisplayName("constructor")
    class Constructor {

        @ParameterizedTest(name = "accepts {0}, a power of two >= 2")
        @ValueSource(ints = {2, 4, 8, 16, 1024, 2048, 4096, 1 << 30})
        void acceptsEveryPowerOfTwoGreaterThanOrEqualToTwo(int value) {
            Cell cell = new Cell(value);
            assertEquals(value, cell.getValue());
            assertFalse(cell.isEmpty());
        }

        @ParameterizedTest(name = "rejects {0}")
        @ValueSource(ints = {-1, -2, -8, 1, 3, 5, 6, 12, 100, 2047})
        void rejectsNegativeValuesAndValuesThatAreNotAPowerOfTwoGreaterThanOrEqualToTwo(int value) {
            assertThrows(IllegalArgumentException.class, () -> new Cell(value));
        }
    }

    @Nested
    @DisplayName("canMergeWith")
    class CanMergeWith {

        @Test
        @DisplayName("two non-empty cells with the same value can merge")
        void equalNonEmptyCellsCanMerge() {
            assertTrue(new Cell(2).canMergeWith(new Cell(2)));
            assertTrue(new Cell(2048).canMergeWith(new Cell(2048)));
        }

        @Test
        @DisplayName("two non-empty cells with different values cannot merge")
        void differentNonEmptyCellsCannotMerge() {
            assertFalse(new Cell(2).canMergeWith(new Cell(4)));
            assertFalse(new Cell(4).canMergeWith(new Cell(2)));
        }

        @Test
        @DisplayName("an empty cell cannot merge with any cell")
        void emptyCellsCannotMerge() {
            assertFalse(Cell.EMPTY.canMergeWith(Cell.EMPTY));
            assertFalse(Cell.EMPTY.canMergeWith(new Cell(2)));
            assertFalse(new Cell(2).canMergeWith(Cell.EMPTY));
        }

        @Test
        @DisplayName("a null argument throws NullPointerException")
        void nullArgumentThrowsNullPointerException() {
            assertThrows(NullPointerException.class, () -> new Cell(2).canMergeWith(null));
            assertThrows(NullPointerException.class, () -> Cell.EMPTY.canMergeWith(null));
        }
    }

    @Nested
    @DisplayName("mergeWith")
    class MergeWith {

        @Test
        @DisplayName("merging equal tiles returns a new cell with twice the value")
        void mergingEqualTilesReturnsANewCellWithTwiceTheValue() {
            Cell first = new Cell(2);
            Cell second = new Cell(2);

            Cell merged = first.mergeWith(second);

            assertEquals(new Cell(4), merged);
            assertNotSame(first, merged);
            assertNotSame(second, merged);
            assertEquals(2, first.getValue());
            assertEquals(2, second.getValue());
        }

        @Test
        @DisplayName("merging large equal tiles doubles the value")
        void mergingLargeEqualTilesDoublesTheValue() {
            assertEquals(new Cell(2048), new Cell(1024).mergeWith(new Cell(1024)));
        }

        @Test
        @DisplayName("merging cells with different values throws IllegalArgumentException")
        void mergingDifferentValuesThrows() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Cell(2).mergeWith(new Cell(4)));
            assertThrows(IllegalArgumentException.class,
                    () -> new Cell(4).mergeWith(new Cell(2)));
        }

        @Test
        @DisplayName("merging an empty cell throws IllegalArgumentException")
        void mergingEmptyCellThrows() {
            assertThrows(IllegalArgumentException.class, () -> Cell.EMPTY.mergeWith(Cell.EMPTY));
            assertThrows(IllegalArgumentException.class, () -> Cell.EMPTY.mergeWith(new Cell(2)));
            assertThrows(IllegalArgumentException.class, () -> new Cell(2).mergeWith(Cell.EMPTY));
        }

        @Test
        @DisplayName("a null argument throws NullPointerException")
        void nullArgumentThrowsNullPointerException() {
            assertThrows(NullPointerException.class, () -> new Cell(2).mergeWith(null));
            assertThrows(NullPointerException.class, () -> Cell.EMPTY.mergeWith(null));
        }

        @Test
        @DisplayName("a merged value that does not fit in an int throws IllegalArgumentException")
        void mergedValueThatDoesNotFitInAnIntThrows() {
            Cell largest = new Cell(1 << 30);

            assertThrows(IllegalArgumentException.class, () -> largest.mergeWith(largest));
            assertEquals(1 << 30, largest.getValue());
        }
    }

    @Nested
    @DisplayName("equals and hashCode")
    class EqualsAndHashCode {

        @Test
        @DisplayName("two cells with the same value are equal and have the same hash code")
        void cellsWithSameValueAreEqualAndHaveSameHashCode() {
            Cell first = new Cell(16);
            Cell second = new Cell(16);

            assertEquals(first, second);
            assertEquals(first.hashCode(), second.hashCode());
        }

        @Test
        @DisplayName("two cells with different values are not equal")
        void cellsWithDifferentValuesAreNotEqual() {
            assertNotEquals(new Cell(2), new Cell(4));
        }

        @Test
        @DisplayName("a cell is not equal to null or to another type")
        void cellIsNotEqualToNullOrAnotherType() {
            Cell cell = new Cell(2);
            assertFalse(cell.equals(null));
            assertFalse(cell.equals("2"));
            assertFalse(cell.equals(Integer.valueOf(2)));
        }
    }

    @Test
    @DisplayName("toString is a dot for an empty cell and the value otherwise")
    void toStringRepresentsTheCell() {
        assertEquals(".", Cell.EMPTY.toString());
        assertEquals(".", new Cell(0).toString());
        assertEquals("2", new Cell(2).toString());
        assertEquals("2048", new Cell(2048).toString());
    }
}
