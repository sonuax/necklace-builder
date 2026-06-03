package command;

import model.PreciousStone;
import model.Stone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SelectStoneCommandTest {

    private List<Stone> necklaceStones;
    private Stone testStone;

    @BeforeEach
    void setUp() {
        necklaceStones = new ArrayList<>();
        // Створюємо тестовий камінь (згідно з вашим конструктором PreciousStone)
        testStone = new PreciousStone("Діамант", "Білий", 1.0, 500.0, 1.0, "VS1", "UA-123", "Кругла");
    }

    @Test
    void testExecuteAddsStoneWhenNotPresent() {
        SelectStoneCommand command = new SelectStoneCommand(necklaceStones, testStone);

        command.execute();

        assertTrue(necklaceStones.contains(testStone), "Камінь має бути доданий у список");
        assertEquals(1, necklaceStones.size());
    }

    @Test
    void testExecuteRemovesStoneWhenAlreadyPresent() {
        // Додаємо камінь заздалегідь
        necklaceStones.add(testStone);
        SelectStoneCommand command = new SelectStoneCommand(necklaceStones, testStone);

        command.execute();

        assertFalse(necklaceStones.contains(testStone), "Камінь має бути видалений зі списку");
        assertEquals(0, necklaceStones.size());
    }
}