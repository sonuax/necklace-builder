package command;

import model.Necklace;
import model.NecklaceBase;
import model.SemiPreciousStone;
import model.Stone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class CalculateCharacteristicsCommandTest {
    private Necklace necklace;

    @BeforeEach
    void setUp() {
        NecklaceBase base = new NecklaceBase("Silver Chain", 15.0, 500.0);
        ArrayList<Stone> stones = new ArrayList<>();
        stones.add(new SemiPreciousStone("S1", "Red", 2.0, 50.0, 0.5, 3)); 
        stones.add(new SemiPreciousStone("S2", "Blue", 3.0, 100.0, 0.6, 4)); 
        necklace = new Necklace(stones, base);
        necklace.setName("Test Necklace");
    }

    @Test
    void testCalculateCharacteristics() {
        CalculateCharacteristicsCommand calcCommand = new CalculateCharacteristicsCommand(necklace);
        calcCommand.execute();

        // Stones weight (5.0)
        assertEquals(5.0, calcCommand.getTotalWeight(), 0.001);
        assertEquals(900.0, calcCommand.getTotalValue(), 0.001);
    }

    @Test
    void testCalculateCharacteristicsNullNecklace() {
        CalculateCharacteristicsCommand calcCommand = new CalculateCharacteristicsCommand(null);
        calcCommand.execute();

        assertEquals(0.0, calcCommand.getTotalWeight(), 0.001);
        assertEquals(0.0, calcCommand.getTotalValue(), 0.001);
    }
}
