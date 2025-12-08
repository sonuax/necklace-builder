package command;

import app.NecklaceWrapper;
import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ManipulationCommandsTest extends CommandTestBase {

    private ArrayList<Stone> stoneDatabase;
    private NecklaceWrapper necklaceWrapper;
    private List<Necklace> allNecklaces;

    @BeforeEach
    void init() {
        stoneDatabase = new ArrayList<>();
        Stone.setNextId(100); // Починаємо ID зі 100
        allNecklaces = new ArrayList<>();
        Necklace emptyNecklace = new Necklace(new ArrayList<>(), new NecklaceBase());
        necklaceWrapper = new NecklaceWrapper(emptyNecklace);
    }

    @Test
    void testAddPreciousStoneCommand() {
        // 1. Ввід даних
        String input = "1\nDiamond\nWhite\n1.5\n5000\n0.9\nVVS\nCert1\nRound\n";
        provideInput(input);

        // 2. Виконання
        Command command = new AddStoneCommand(stoneDatabase);
        command.execute();

        // 3. Перевірка
        assertEquals(1, stoneDatabase.size());
        // Виправлено: замість assertTrue(...) використовуємо assertInstanceOf
        assertInstanceOf(PreciousStone.class, stoneDatabase.get(0));
        assertEquals("Diamond", stoneDatabase.get(0).getName());
    }

    @Test
    void testAddSemiPreciousStoneCommand() {
        String input = "2\nAmber\nYellow\n10\n50\n0.5\n8\n";
        provideInput(input);

        Command command = new AddStoneCommand(stoneDatabase);
        command.execute();

        assertEquals(1, stoneDatabase.size());
        // Виправлено: модернізована перевірка типу
        assertInstanceOf(SemiPreciousStone.class, stoneDatabase.get(0));
    }

    @Test
    void testDeleteStoneCommand() {
        Stone s = new SemiPreciousStone("ToDelete", "Black", 1, 1, 1, 1);
        stoneDatabase.add(s);

        provideInput(s.getId() + "\n");

        Command command = new DeleteStoneCommand(stoneDatabase);
        command.execute();

        assertTrue(stoneDatabase.isEmpty());
    }

    @Test
    void testEditStoneCommand() {
        Stone s = new SemiPreciousStone("OldName", "Black", 1, 1, 1, 1);
        stoneDatabase.add(s);

        // ID -> 1 (Choice) -> NewName
        String input = s.getId() + "\n1\nNewName\n";
        provideInput(input);

        Command command = new EditStoneCommand(stoneDatabase);
        command.execute();

        assertEquals("NewName", stoneDatabase.get(0).getName());
    }

    @Test
    void testBuildNecklaceCommand() {
        // 1. Підготовка
        Stone s1 = new SemiPreciousStone("S1", "C", 1, 1, 1, 1);
        Stone s2 = new SemiPreciousStone("S2", "C", 2, 2, 2, 2);
        stoneDatabase.add(s1);
        stoneDatabase.add(s2);

        // 2. Ввід даних
        // Логіка програми: Оберіть основу -> Введіть ID каменів в рядок через пробіл
        // 1 (Enter) -> "ID1 ID2" (Enter)

        String input = String.format("1\n%d %d\n", s1.getId(), s2.getId());
        provideInput(input);

        // 3. Виконання
        Command command = new BuildNecklaceCommand(necklaceWrapper, stoneDatabase, allNecklaces);
        command.execute();

        // 4. Перевірка
        Necklace result = necklaceWrapper.getCurrentNecklace();

        // Тепер має бути 2, бо ми передали їх в одному рядку
        assertEquals(2, result.getStones().size(),
                "В намисті має бути 2 камені. Вивід консолі:\n" + getOutput());

        assertEquals(1, allNecklaces.size(), "Намисто має зберегтися в історії");
    }
}