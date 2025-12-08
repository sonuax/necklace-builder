package command;

import model.Necklace;
import model.Stone;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DataSerializerTest extends CommandTestBase {

    private final String STONE_FILE = "stone_database.ser";
    private final String NECKLACE_FILE = "necklace_history.ser";

    @BeforeEach
    @AfterEach
    void cleanup() {
        // Гарантуємо, що файлів немає перед і після тестів
        new File(STONE_FILE).delete();
        new File(NECKLACE_FILE).delete();
    }

    @Test
    void testLoadMissingFiles() {
        // Сценарій 1: Файлів не існує (FileNotFoundException)
        // Метод має повернути пустий список і вивести повідомлення, а не впасти
        ArrayList<Stone> stones = DataSerializer.loadStoneDatabase();
        assertNotNull(stones);
        assertTrue(stones.isEmpty());
        // Перевіряємо, що спрацював catch (FileNotFoundException) або перевірка exists
        assertTrue(getOutput().contains("не знайдено") || getOutput().contains("пуста"));

        List<Necklace> necklaces = DataSerializer.loadNecklaceHistory();
        assertNotNull(necklaces);
        assertTrue(necklaces.isEmpty());
    }

    @Test
    void testLoadCorruptedFiles() throws IOException {
        // Сценарій 2: Файли існують, але там сміття (IOException / ClassNotFoundException)

        // Створюємо файл і пишемо туди простий текст замість об'єкта Java
        try (FileWriter writer = new FileWriter(STONE_FILE)) {
            writer.write("This is not a serialized object");
        }

        // Спробуємо завантажити
        ArrayList<Stone> stones = DataSerializer.loadStoneDatabase();

        // Має повернути пустий список (або null, залежно від реалізації, але у вас new ArrayList<>())
        assertNotNull(stones);
        assertTrue(stones.isEmpty());

        // Головне: має вивести повідомлення про помилку з catch блоку
        assertTrue(getOutput().contains("Помилка при завантаженні") || getOutput().contains("створюється нова"),
                "Має спіймати виключення при читанні битого файлу");
    }

    @Test
    void testSaveAndLoadEmpty() {
        // Перевірка збереження пустих списків (щоб пройтись по методах save)
        DataSerializer.saveStoneDatabase(new ArrayList<>());
        DataSerializer.saveNecklaceHistory(new ArrayList<>());

        assertTrue(new File(STONE_FILE).exists());
        assertTrue(new File(NECKLACE_FILE).exists());
    }
}