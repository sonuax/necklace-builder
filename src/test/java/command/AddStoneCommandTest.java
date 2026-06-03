package command;

import model.SemiPreciousStone;
import model.Stone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AddStoneCommandTest {
    private List<Stone> database;

    @BeforeEach
    void setUp() {
        database = new ArrayList<>();
    }

    @Test
    void testAddValidStone() {
        Stone stone = new SemiPreciousStone("Quartz", "White", 2.0, 50.0, 0.8, 3);
        Command addCommand = new AddStoneCommand(database, stone);
        
        addCommand.execute();
        
        assertEquals(1, database.size());
        assertEquals(stone, database.get(0));
    }

    @Test
    void testAddNullStone() {
        Command addCommand = new AddStoneCommand(database, null);
        addCommand.execute();
        
        assertTrue(database.isEmpty());
    }

    @Test
    void testAddWithNullDatabase() {
        Stone stone = new SemiPreciousStone("Quartz", "White", 2.0, 50.0, 0.8, 3);
        Command addCommand = new AddStoneCommand(null, stone);
        
        assertDoesNotThrow(addCommand::execute);
    }
}
