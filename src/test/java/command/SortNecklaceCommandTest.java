package command;

import model.Necklace;
import model.SemiPreciousStone;
import model.Stone;
import model.StoneComparators;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class SortNecklaceCommandTest {
    private Necklace necklace;

    @BeforeEach
    void setUp() {
        ArrayList<Stone> stones = new ArrayList<>();
        stones.add(new SemiPreciousStone("A", "Red", 3.0, 10.0, 0.2, 3));
        stones.add(new SemiPreciousStone("C", "Blue", 1.0, 20.0, 0.8, 4));
        stones.add(new SemiPreciousStone("B", "Green", 2.0, 30.0, 0.5, 5));
        necklace = new Necklace(stones, null);
        necklace.setName("Test Necklace");
    }

    @Test
    void testSortNecklace() {
        Command sortCmd = new SortNecklaceCommand(necklace, StoneComparators.BY_VALUE);
        sortCmd.execute();

        assertEquals("B", necklace.getStones().get(0).getName());
        assertEquals("A", necklace.getStones().get(1).getName());
        assertEquals("C", necklace.getStones().get(2).getName());
    }

    @Test
    void testSortNullNecklace() {
        Command sortCmd = new SortNecklaceCommand(null, StoneComparators.BY_VALUE);
        assertDoesNotThrow(sortCmd::execute);
    }
}
