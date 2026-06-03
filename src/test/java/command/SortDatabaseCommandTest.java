package command;

import model.SemiPreciousStone;
import model.Stone;
import model.StoneComparators;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SortDatabaseCommandTest {
    private List<Stone> database;

    @BeforeEach
    void setUp() {
        database = new ArrayList<>();
        database.add(new SemiPreciousStone("A", "Red", 3.0, 10.0, 0.2, 3));
        database.add(new SemiPreciousStone("C", "Blue", 1.0, 20.0, 0.8, 4));
        database.add(new SemiPreciousStone("B", "Green", 2.0, 30.0, 0.5, 5));
    }

    @Test
    void testSortDatabaseByWeight() {
        Command sortCmd = new SortDatabaseCommand(database, StoneComparators.BY_WEIGHT);
        sortCmd.execute();

        assertEquals("C", database.get(0).getName()); // 1.0
        assertEquals("B", database.get(1).getName()); // 2.0
        assertEquals("A", database.get(2).getName()); // 3.0
    }

    @Test
    void testSortNullDatabase() {
        Command sortCmd = new SortDatabaseCommand(null, StoneComparators.BY_WEIGHT);
        assertDoesNotThrow(sortCmd::execute);
    }

    @Test
    void testSortNullComparator() {
        Command sortCmd = new SortDatabaseCommand(database, null);
        assertDoesNotThrow(sortCmd::execute);

        assertEquals("A", database.get(0).getName());
    }
}
