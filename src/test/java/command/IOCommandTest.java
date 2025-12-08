package command;

import app.NecklaceWrapper;
import model.Necklace;
import model.NecklaceBase;
import model.SemiPreciousStone;
import model.Stone;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IOCommandTest extends CommandTestBase {

    private final String STONE_FILE = "stone_database.ser";
    private final String NECKLACE_FILE = "necklace_history.ser";

    @AfterEach
    void cleanup() {
        // Видаляємо файли після тестів
        new File(STONE_FILE).delete();
        new File(NECKLACE_FILE).delete();
    }

    @Test
    void testSaveAndLoadCycle() {
        // 1. Підготовка даних
        ArrayList<Stone> originalDb = new ArrayList<>();
        originalDb.add(new SemiPreciousStone("TestStone", "Red", 1, 1, 1, 1));

        List<Necklace> originalHistory = new ArrayList<>();
        originalHistory.add(new Necklace(new ArrayList<>(originalDb), new NecklaceBase()));

        // 2. Збереження
        SaveDataCommand saveCmd = new SaveDataCommand(originalDb, originalHistory);
        saveCmd.execute();

        assertTrue(new File(STONE_FILE).exists(), "Файл бази каменів має бути створений");
        assertTrue(new File(NECKLACE_FILE).exists(), "Файл історії намист має бути створений");

        // 3. Завантаження
        ArrayList<Stone> newDb = new ArrayList<>();

        // ВИПРАВЛЕННЯ: Створюємо пусте намисто-заглушку, бо LoadDataCommand вимагає Necklace, а не Wrapper
        Necklace dummyNecklace = new Necklace(new ArrayList<>(), new NecklaceBase());

        LoadDataCommand loadCmd = new LoadDataCommand(dummyNecklace, newDb);
        loadCmd.execute();

        // 4. Перевірка
        assertEquals(1, newDb.size());
        assertEquals("TestStone", newDb.get(0).getName());
    }

    @Test
    void testViewHistoryCommand() {
        List<Necklace> history = new ArrayList<>();
        Necklace n = new Necklace(new ArrayList<>(), new NecklaceBase("TestBase", 5, 500));
        history.add(n);

        ViewNecklaceHistoryCommand cmd = new ViewNecklaceHistoryCommand(history);
        cmd.execute();

        assertTrue(getOutput().contains("TestBase"));
        assertTrue(getOutput().contains("500"));
    }
}