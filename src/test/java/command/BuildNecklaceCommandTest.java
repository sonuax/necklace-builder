package command;

import model.Necklace;
import model.SemiPreciousStone;
import model.Stone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BuildNecklaceCommandTest {
    private Necklace necklace;
    private List<Stone> stonesToAssemble;

    @BeforeEach
    void setUp() {
        necklace = new Necklace(new ArrayList<>(), null);
        necklace.setName("Test Necklace");
        stonesToAssemble = new ArrayList<>();
        stonesToAssemble.add(new SemiPreciousStone("S1", "Red", 1.0, 10.0, 0.5, 3));
        stonesToAssemble.add(new SemiPreciousStone("S2", "Blue", 2.0, 20.0, 0.6, 4));
    }

    @Test
    void testBuildNecklace() {
        Command buildCommand = new BuildNecklaceCommand(necklace, stonesToAssemble.get(0));
        buildCommand.execute();
        
        Command buildCommand2 = new BuildNecklaceCommand(necklace, stonesToAssemble.get(1));
        buildCommand2.execute();

        assertEquals(2, necklace.getStones().size());
        assertEquals("S1", necklace.getStones().get(0).getName());
        assertEquals("S2", necklace.getStones().get(1).getName());
    }

    @Test
    void testBuildWithNullNecklace() {
        Command buildCommand = new BuildNecklaceCommand(null, stonesToAssemble.get(0));
        assertDoesNotThrow(buildCommand::execute);
    }

    @Test
    void testBuildWithNullStones() {
        Command buildCommand = new BuildNecklaceCommand(necklace, null);
        buildCommand.execute();
        
        assertTrue(necklace.getStones().isEmpty());
    }
}
