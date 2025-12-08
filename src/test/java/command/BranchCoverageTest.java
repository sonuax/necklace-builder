package command;

import app.NecklaceWrapper;
import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class BranchCoverageTest extends CommandTestBase {

    private ArrayList<Stone> stoneDatabase;
    private NecklaceWrapper necklaceWrapper;
    private Necklace necklace;

    @BeforeEach
    void init() {
        stoneDatabase = new ArrayList<>();
        necklace = new Necklace(new ArrayList<>(), new NecklaceBase());
        necklaceWrapper = new NecklaceWrapper(necklace);
        Stone.setNextId(500); // Щоб ID не перетиналися
    }

    // ==========================================
    // 1. SORT STONES COMMAND (Гілки Switch і Try-Catch)
    // ==========================================
    @Test
    void testSortStonesBranches() {
        // Гілка 1: Намисто пусте (if isEmpty)
        new SortStonesCommand(necklaceWrapper).execute();
        assertTrue(getOutput().contains("пусте"), "Має спрацювати гілка if(empty)");

        // Додаємо камінь, щоб пройти далі
        necklace.getStones().add(new SemiPreciousStone("S", "C", 1, 1, 1, 1));

        // Гілка 2: switch default (невірний номер меню)
        provideInput("99\n");
        new SortStonesCommand(necklaceWrapper).execute();
        assertTrue(getOutput().contains("Невірний вибір") || getOutput().contains("скасовано"),
                "Має спрацювати гілка default у switch");

        // Гілка 3: catch (InputMismatchException) - ввели текст замість цифри
        provideInput("abc\n");
        new SortStonesCommand(necklaceWrapper).execute();
        assertTrue(getOutput().contains("Невірний формат"), "Має спрацювати блок catch");
    }

    // ==========================================
    // 2. FIND BY TRANSPARENCY (Гілки If/Else)
    // ==========================================
    @Test
    void testFindByTransparencyBranches() {
        // Гілка 1: Немає каменів для пошуку
        new FindByTransparencyCommand(necklace).execute();
        assertTrue(getOutput().contains("немає каменів"), "Гілка: список пустий");

        // Додаємо камінь (прозорість 0.5)
        necklace.getStones().add(new SemiPreciousStone("S", "C", 1, 1, 0.5, 1));

        // Гілка 2: Камені є, але нічого не знайдено (результат пустий)
        // Шукаємо від 0.8 до 0.9
        provideInput("0.8\n0.9\n");
        new FindByTransparencyCommand(necklace).execute();
        assertTrue(getOutput().contains("не знайдено"), "Гілка: результат пошуку пустий");

        // Гілка 3: Успішний пошук (else)
        provideInput("0.4\n0.6\n");
        new FindByTransparencyCommand(necklace).execute();
        assertTrue(getOutput().contains("Знайдено"), "Гілка: успішний пошук");

        // Гілка 4: Catch block
        provideInput("abc\n");
        new FindByTransparencyCommand(necklace).execute();
        assertTrue(getOutput().contains("Невірний формат"), "Гілка: catch");
    }

    // ==========================================
    // 3. EDIT STONE COMMAND (Складні if/else всередині switch)
    // ==========================================
    @Test
    void testEditStoneComplexBranches() {
        // Ми повинні протестувати логіку "instanceof" всередині case 6, 7, 8

        // --- Підготовка: Напівкоштовний камінь ---
        SemiPreciousStone semi = new SemiPreciousStone("Semi", "C", 1, 1, 1, 5);
        stoneDatabase.add(semi);

        EditStoneCommand cmd = new EditStoneCommand(stoneDatabase);

        // Гілка: case 6 для SemiPrecious (Декоративність) - Успіх
        provideInput(semi.getId() + "\n6\n10\n");
        cmd.execute();
        assertEquals(10, semi.getDecorativeGrade());

        // Гілка: case 7 для SemiPrecious (Сертифікат) - Невдача (else return false)
        // Напівкоштовні не мають сертифікату, тому має спрацювати гілка "else"
        provideInput(semi.getId() + "\n7\nText\n");
        cmd.execute();
        // Перевіряємо, що ми потрапили в гілку "return false" (виведе повідомлення про скасування)
        assertTrue(getOutput().contains("скасовано") || getOutput().contains("не підходить"));

        // Гілка: case 8 для SemiPrecious (Огранка) - Невдача
        provideInput(semi.getId() + "\n8\nText\n");
        cmd.execute();


        // --- Підготовка: Дорогоцінний камінь ---
        PreciousStone precious = new PreciousStone("Precious", "C", 1, 1, 1, "VVS", "C1", "R");
        stoneDatabase.add(precious);

        // Гілка: case 6 для Precious (Чистота) - Успіх
        // Це покриває першу частину if (stone instanceof PreciousStone)
        provideInput(precious.getId() + "\n6\nIF\n");
        new EditStoneCommand(stoneDatabase).execute();
        assertEquals("IF", precious.getClarity());
    }

    // ==========================================
    // 4. LOAD DATA COMMAND (Гілки If/Else)
    // ==========================================
    @Test
    void testLoadDataBranches() {


        // Видаляємо файл (якщо є)
        new java.io.File("stone_database.ser").delete();

        LoadDataCommand cmd = new LoadDataCommand(necklaceWrapper.getCurrentNecklace(), stoneDatabase);
        cmd.execute();

        // Має спрацювати гілка if (!loadedStones.isEmpty()) -> else
        assertTrue(getOutput().contains("не завантажена") || getOutput().contains("пуста"),
                "Має спрацювати гілка else, коли файл відсутній");
    }
}