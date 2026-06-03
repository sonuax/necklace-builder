package command;

import model.SemiPreciousStone;
import model.Stone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FilterDatabaseCommandTest {
    private List<Stone> database;

    @BeforeEach
    void setUp() {
        database = new ArrayList<>();
        database.add(new SemiPreciousStone("S1", "Red", 1.0, 10.0, 0.2, 3));
        database.add(new SemiPreciousStone("S2", "Blue", 2.0, 20.0, 0.8, 4));
        database.add(new SemiPreciousStone("S3", "Green", 3.0, 30.0, 0.5, 5));
    }

    @Test
    void testFilterDatabase() {
        FilterDatabaseCommand filterCmd = new FilterDatabaseCommand(database, s -> s.getTransparency() > 0.4);
        filterCmd.execute();

        List<Stone> result = filterCmd.getResult();
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(s -> s.getName().equals("S2")));
        assertTrue(result.stream().anyMatch(s -> s.getName().equals("S3")));
    }

    @Test
    void testFilterNullDatabase() {
        FilterDatabaseCommand filterCmd = new FilterDatabaseCommand(null, s -> true);
        filterCmd.execute();

        assertTrue(filterCmd.getResult().isEmpty());
    }

    @Test
    void testFilterNullCondition() {
        FilterDatabaseCommand filterCmd = new FilterDatabaseCommand(database, null);
        filterCmd.execute();

        assertTrue(filterCmd.getResult().isEmpty());
    }
}
