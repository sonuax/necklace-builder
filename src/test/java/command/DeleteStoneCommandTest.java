package command;

import model.SemiPreciousStone;
import model.Stone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DeleteStoneCommandTest {
    private List<Stone> database;
    private Stone stone;

    @BeforeEach
    void setUp() {
        database = new ArrayList<>();
        stone = new SemiPreciousStone("Amethyst", "Purple", 1.5, 70.0, 0.6, 4);
        database.add(stone);
    }

    @Test
    void testDeleteExistingStone() {
        Command deleteCommand = new DeleteStoneCommand(database, stone);
        
        deleteCommand.execute();
        
        assertTrue(database.isEmpty());
    }

    @Test
    void testDeleteNullStone() {
        Command deleteCommand = new DeleteStoneCommand(database, null);
        deleteCommand.execute();
        
        assertEquals(1, database.size());
    }

    @Test
    void testDeleteFromNullDatabase() {
        Command deleteCommand = new DeleteStoneCommand(null, stone);
        
        assertDoesNotThrow(deleteCommand::execute);
    }
}
