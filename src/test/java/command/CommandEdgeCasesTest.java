package command;

import app.NecklaceWrapper;
import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class CommandEdgeCasesTest extends CommandTestBase {

    private ArrayList<Stone> stoneDatabase;
    private NecklaceWrapper necklaceWrapper;
    private Necklace necklace;

    @BeforeEach
    void init() {
        stoneDatabase = new ArrayList<>();
        necklace = new Necklace(new ArrayList<>(), new NecklaceBase());
        necklaceWrapper = new NecklaceWrapper(necklace);
    }

    // --- 1. SORT STONES COMMAND ---
    @Test
    void testSortStonesEdgeCases() {
        // Сценарій 1: Намисто пусте
        // Має вивести "Намисто пусте" і вийти
        SortStonesCommand cmd = new SortStonesCommand(necklaceWrapper);
        cmd.execute();
        assertTrue(getOutput().contains("Намисто пусте"), "Має перевіряти на порожнечу");

        // Додаємо камінь для наступних тестів
        necklace.getStones().add(new SemiPreciousStone("S", "C", 1, 1, 1, 1));

        // Сценарій 2: Невірний вибір меню (Default case)
        provideInput("99\n");
        cmd.execute();
        assertTrue(getOutput().contains("Невірний вибір"), "Має обробляти невірний пункт меню");

        // Сценарій 3: Введення літер замість цифр (Catch block)
        provideInput("abc\n");
        cmd.execute();
        assertTrue(getOutput().contains("Невірний формат"), "Має ловити помилку введення");
    }

    // --- 2. FIND BY TRANSPARENCY COMMAND ---
    @Test
    void testFindByTransparencyEdgeCases() {
        // Сценарій 1: Намисто пусте
        FindByTransparencyCommand cmd = new FindByTransparencyCommand(necklace);
        cmd.execute();
        assertTrue(getOutput().contains("немає каменів"), "Має перевіряти на порожнечу");

        // Додаємо камінь з прозорістю 0.5
        necklace.getStones().add(new SemiPreciousStone("S", "C", 1, 1, 0.5, 1));

        // Сценарій 2: Камені не знайдено в діапазоні (0.8 - 0.9)
        provideInput("0.8\n0.9\n");
        cmd.execute();
        assertTrue(getOutput().contains("не знайдено"), "Має повідомляти, якщо нічого не знайдено");

        // Сценарій 3: Помилка введення (літери)
        provideInput("abc\n");
        cmd.execute();
        assertTrue(getOutput().contains("Невірний формат"), "Має ловити помилку InputMismatchException");
    }

    // --- 3. DELETE STONE COMMAND ---
    @Test
    void testDeleteStoneEdgeCases() {
        // Сценарій 1: База пуста
        DeleteStoneCommand cmd = new DeleteStoneCommand(stoneDatabase);
        cmd.execute();
        assertTrue(getOutput().contains("База каменів пуста"), "Має перевіряти на порожнечу");

        stoneDatabase.add(new SemiPreciousStone("S", "C", 1, 1, 1, 1));

        // Сценарій 2: ID не знайдено
        provideInput("9999\n");
        cmd.execute();
        assertTrue(getOutput().contains("не знайдено"), "Має повідомляти про невірний ID");

        // Сценарій 3: Помилка введення (літери)
        provideInput("abc\n");
        cmd.execute();
        assertTrue(getOutput().contains("Невірний формат"), "Має ловити помилку InputMismatchException");
    }

    // --- 4. EDIT STONE COMMAND (Тільки перевірка empty) ---
    @Test
    void testEditStoneEmpty() {
        // Решту Edit ми покрили в AdvancedEditTest, тут перевіряємо тільки пусту базу
        EditStoneCommand cmd = new EditStoneCommand(stoneDatabase);
        cmd.execute();
        assertTrue(getOutput().contains("База каменів пуста"), "Має перевіряти на порожнечу");
    }
}