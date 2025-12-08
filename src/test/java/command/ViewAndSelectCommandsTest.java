package command;

import app.NecklaceWrapper;
import model.Necklace;
import model.NecklaceBase;
import model.SemiPreciousStone;
import model.Stone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ViewAndSelectCommandsTest extends CommandTestBase {

    private ArrayList<Stone> stoneDatabase;
    private List<Necklace> allNecklaces;
    private NecklaceWrapper necklaceWrapper;

    @BeforeEach
    void init() {
        stoneDatabase = new ArrayList<>();
        allNecklaces = new ArrayList<>();
        // Створюємо початкове пусте намисто
        necklaceWrapper = new NecklaceWrapper(new Necklace(new ArrayList<>(), new NecklaceBase()));
    }

    @Test
    void testViewStoneDatabaseCommand() {
        // Сценарій 1: База пуста
        Command cmdEmpty = new ViewStoneDatabaseCommand(stoneDatabase);
        cmdEmpty.execute();
        assertTrue(getOutput().contains("База даних каменів пуста"), "Має писати, що база пуста");

        // Очищаємо буфер виводу перед наступною перевіркою (це робить setUpStreams, але ми в одному тесті)
        // Простіше створити новий тест або просто перевірити наявність даних

        // Сценарій 2: База заповнена
        stoneDatabase.add(new SemiPreciousStone("TestStone", "Blue", 5, 100, 0.5, 5));
        Command cmdFull = new ViewStoneDatabaseCommand(stoneDatabase);
        cmdFull.execute();

        String output = getOutput();
        assertTrue(output.contains("TestStone"), "Має виводити назву каменя");
        assertTrue(output.contains("Blue"), "Має виводити колір");
    }

    @Test
    void testFindNecklaceCommand() {
        // Підготовка: створюємо намисто і додаємо в історію
        Necklace n = new Necklace(new ArrayList<>(), new NecklaceBase("HistoryBase", 10, 500));
        allNecklaces.add(n);
        int targetId = n.getId();

        // Вводимо ID для пошуку
        provideInput(targetId + "\n");

        Command cmd = new FindNecklaceCommand(allNecklaces);
        cmd.execute();

        String output = getOutput();
        assertTrue(output.contains("Намисто знайдено"), "Має знайти намисто");
        assertTrue(output.contains("HistoryBase"), "Має вивести деталі намиста");
    }

    @Test
    void testFindNecklaceNotFound() {
        // ВАЖЛИВО: Додаємо намисто-заглушку, щоб список не був пустим.
        // Інакше команда скаже "Немає збережених намист" і вийде раніше, ніж почне пошук.
        allNecklaces.add(new Necklace(new ArrayList<>(), new NecklaceBase()));

        // Шукаємо ID, якого точно немає (наприклад, 9999)
        provideInput("9999\n");

        Command cmd = new FindNecklaceCommand(allNecklaces);
        cmd.execute();

        // Тепер команда спробує знайти ID, не знайде його і виведе потрібне повідомлення
        assertTrue(getOutput().contains("не знайдено"), "Має повідомити, що ID не знайдено. Актуальний вивід: " + getOutput());
    }

    @Test
    void testSelectNecklaceCommand() {
        // 1. Створюємо старе намисто (поточне)
        Necklace oldNecklace = necklaceWrapper.getCurrentNecklace();

        // 2. Створюємо нове намисто, яке хочемо вибрати, і кладемо в історію
        Necklace targetNecklace = new Necklace(new ArrayList<>(), new NecklaceBase("TargetBase", 20, 1000));
        allNecklaces.add(targetNecklace);
        int targetId = targetNecklace.getId();

        // 3. Імітуємо введення ID нового намиста
        provideInput(targetId + "\n");

        // 4. Виконуємо команду
        Command cmd = new SelectNecklaceCommand(allNecklaces, necklaceWrapper);
        cmd.execute();

        // 5. Перевіряємо, чи змінилося поточне намисто в обгортці
        assertNotSame(oldNecklace, necklaceWrapper.getCurrentNecklace(), "Об'єкт мав змінитися");
        assertSame(targetNecklace, necklaceWrapper.getCurrentNecklace(), "Мали вибрати саме targetNecklace");
        assertTrue(getOutput().contains("вибрано як поточне"), "Має бути повідомлення про успіх");
    }

    @Test
    void testSelectNecklaceFail() {
        // Спробуємо вибрати відсутній ID
        provideInput("9999\n");

        // Додамо хоч щось в історію, щоб команда не вийшла зразу з повідомленням "Історія пуста"
        allNecklaces.add(new Necklace(new ArrayList<>(), new NecklaceBase()));

        Command cmd = new SelectNecklaceCommand(allNecklaces, necklaceWrapper);
        cmd.execute();

        assertTrue(getOutput().contains("не знайдено"), "Має повідомити, що ID не знайдено");
    }
}