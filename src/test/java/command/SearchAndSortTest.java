package command;

import app.NecklaceWrapper;
import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SearchAndSortTest extends CommandTestBase {

    private NecklaceWrapper wrapper;
    private Necklace necklace;

    @BeforeEach
    void init() {
        ArrayList<Stone> stones = new ArrayList<>();
        stones.add(new SemiPreciousStone("Amethyst", "Purple", 5.0, 100.0, 0.7, 5)); // Value: 500
        stones.add(new PreciousStone("Diamond", "Clear", 1.0, 2000.0, 1.0, "IF", "C", "R")); // Value: 2000

        necklace = new Necklace(stones, new NecklaceBase("Gold", 10, 500));
        wrapper = new NecklaceWrapper(necklace);
    }

    @Test
    void testCalculateCharacteristics() {
        Command cmd = new CalculateCharacteristicsCommand(wrapper);
        cmd.execute();

        String out = getOutput();
        assertTrue(out.contains("Diamond"));
        assertTrue(out.contains("Amethyst"));
        // 2000 + 500 + 500 (Base) = 3000
        assertTrue(out.contains("3000"));
    }

    @Test
    void testSortStonesCommand() {
        // Вибір 1: Сортування за цінністю (спадання)
        provideInput("1\n");

        Command cmd = new SortStonesCommand(wrapper);
        cmd.execute();

        List<Stone> sorted = necklace.getStones();
        assertEquals("Diamond", sorted.get(0).getName()); // Найдорожчий
        assertEquals("Amethyst", sorted.get(1).getName());
    }

    @Test
    void testFindByTransparencyCommand() {
        // Шукаємо від 0.9 до 1.0 (має знайти Diamond)
        provideInput("0.9\n1.0\n");

        Command cmd = new FindByTransparencyCommand(necklace);
        cmd.execute();

        String out = getOutput();
        assertTrue(out.contains("Diamond"));
        assertFalse(out.contains("Amethyst")); // Аметист 0.7, не має потрапити
    }

    @Test
    void testFindByNameOrTypeCommand() {
        provideInput("Purple\n");

        // Ця команда шукає по назві або класу. Введемо "Precious"
        provideInput("Precious\n");

        Command cmd = new FindByNameOrTypeCommand(necklace);
        cmd.execute();

        String out = getOutput();
        assertTrue(out.contains("Diamond"));
    }
}