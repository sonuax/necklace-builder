package app;

import command.ConsoleReader;
import command.DataSerializer;
import model.Necklace;
import model.NecklaceBase;
import model.SemiPreciousStone;
import model.Stone;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class ApplicationTest {

    private final InputStream originalIn = System.in;
    private final String STONE_FILE = "stone_database.ser";
    private final String NECKLACE_FILE = "necklace_history.ser";

    @AfterEach
    void tearDown() {
        // Відновлюємо ввід
        System.setIn(originalIn);

        // Чистимо сміття
        new File(STONE_FILE).delete();
        new File(NECKLACE_FILE).delete();
    }

    @Test
    void testMainWithEmptyData() {
        // Сценарій: Файлів немає, запускаємо програму
        // Вводимо сміття, щоб програма впала з NoSuchElementException (це ОК)
        String input = "\n";
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);
        ConsoleReader.setNewScanner(in);

        assertThrows(NoSuchElementException.class, () -> {
            Application.main(new String[]{});
        });
    }

    @Test
    void testMainWithExistingData() {
        // Сценарій: Файли Є. Програма має зайти в блоки if (!isEmpty)

        // 1. Створюємо тестові дані
        ArrayList<Stone> stones = new ArrayList<>();
        stones.add(new SemiPreciousStone("Test", "Color", 1, 1, 1, 1));
        DataSerializer.saveStoneDatabase(stones); // Створюємо файл бази

        List<Necklace> history = new ArrayList<>();
        history.add(new Necklace(stones, new NecklaceBase()));
        DataSerializer.saveNecklaceHistory(history); // Створюємо файл історії

        // 2. Готуємо ввід для main (просто Enter, щоб воно спробувало зчитати меню і впало)
        String input = "\n";
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);
        ConsoleReader.setNewScanner(in);

        // 3. Запускаємо main.
        // Він має прочитати файли, побачити дані і виконати код всередині if-ів
        assertThrows(NoSuchElementException.class, () -> {
            Application.main(new String[]{});
        });
    }

    @Test
    void testConstructor() {
        // неявний конструктор класу Application (public Application())
        Application app = new Application();
        assertNotNull(app);
    }

    @Test
    void testConstants() {
        assertNotNull(Application.AVAILABLE_BASES);
        assertFalse(Application.AVAILABLE_BASES.isEmpty());
    }
}