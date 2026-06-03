package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NecklaceTest {

    private Necklace necklace;
    private Stone diamond;
    private Stone ruby;
    private Stone amethyst;
    private NecklaceBase base;

    @BeforeEach
    void setUp() {
        // 1. Створюємо основу (ціна 500, вага 10)
        base = new NecklaceBase("Gold", 10.0, 500.0);

        // 2. Створюємо камені
        // Вага: 2.0, Ціна/Карат: 3000 -> Вартість: 6000, Прозорість: 1.0
        diamond = new PreciousStone("Diamond", "White", 2.0, 3000.0, 1.0, "VVS1", "C1", "Round");

        // Вага: 3.0, Ціна/Карат: 2000 -> Вартість: 6000, Прозорість: 0.8
        ruby = new PreciousStone("Ruby", "Red", 3.0, 2000.0, 0.8, "VS1", "C2", "Oval");

        // Вага: 5.0, Ціна/Карат: 100 -> Вартість: 500, Прозорість: 0.5
        amethyst = new SemiPreciousStone("Amethyst", "Purple", 5.0, 100.0, 0.5, 10);

        // 3. Додаємо камені в список
        ArrayList<Stone> stones = new ArrayList<>();
        stones.add(diamond);
        stones.add(ruby);
        stones.add(amethyst);

        // 4. Ініціалізуємо намисто
        necklace = new Necklace(stones, base);
    }

    @Test
    @DisplayName("Перевірка підрахунку загальної ваги каменів")
    void testGetTotalWeight() {
        // Очікувана вага: 2.0 + 3.0 + 5.0 = 10.0
        assertEquals(10.0, necklace.getTotalWeight(), 0.001);
    }

    @Test
    @DisplayName("Перевірка підрахунку загальної вартості (камені + основа)")
    void testGetTotalValue() {
        // Камені: (2*3000) + (3*2000) + (5*100) = 6000 + 6000 + 500 = 12500
        // Основа: 500
        // Разом: 13000
        assertEquals(13000.0, necklace.getTotalValue(), 0.01);
    }

    @Test
    @DisplayName("Пошук каменів за діапазоном прозорості")
    void testFindByTransparency() {
        // Шукаємо прозорість від 0.4 до 0.9 (мають бути Ruby 0.8 та Amethyst 0.5)
        ArrayList<Stone> results = necklace.findByTransparency(0.4, 0.9);

        assertEquals(2, results.size());
        assertTrue(results.contains(ruby));
        assertTrue(results.contains(amethyst));
        assertFalse(results.contains(diamond)); // Diamond має 1.0
    }

    @Test
    @DisplayName("Пошук каменів за назвою (ігноруючи регістр)")
    void testFindByName() {
        ArrayList<Stone> results = necklace.findByNameOrType("diaMOND");

        assertEquals(1, results.size());
        assertEquals("Diamond", results.get(0).getName());
    }

    @Test
    @DisplayName("Пошук каменів за типом класу")
    void testFindByType() {
        // SemiPreciousStone у нас один (Amethyst)
        ArrayList<Stone> results = necklace.findByNameOrType("SemiPrecious");

        assertEquals(1, results.size());
        assertEquals("Amethyst", results.get(0).getName());
    }

    @Test
    @DisplayName("Перевірка поведінки при порожньому намисті")
    void testEmptyNecklace() {
        Necklace emptyNecklace = new Necklace(new ArrayList<>(), base);

        assertEquals(0.0, emptyNecklace.getTotalWeight());
        assertEquals(500.0, emptyNecklace.getTotalValue()); // Тільки ціна основи
    }

    @Test
    @DisplayName("Перевірка ID та його налаштувань")
    void testIdAndSetters() {
        int currentId = necklace.getId();
        assertTrue(currentId > 0);

        necklace.setId(777);
        assertEquals(777, necklace.getId());

        Necklace.setNextNecklaceId(1000);
        Necklace newNeck = new Necklace(new ArrayList<>(), base);
        assertEquals(1001, newNeck.getId());

        // Менший ID не змінює наступний
        Necklace.setNextNecklaceId(1);
        Necklace anotherNeck = new Necklace(new ArrayList<>(), base);
        assertTrue(anotherNeck.getId() > 1000);
    }

    @Test
    @DisplayName("Перевірка назви намиста та дефолтного значення")
    void testNecklaceName() {
        necklace.setName("Королівське намисто");
        assertEquals("Королівське намисто", necklace.getName());

        necklace.setName(null);
        assertTrue(necklace.getName().contains("Ювелірний виріб №"));
    }

    @Test
    @DisplayName("Перевірка відстані та списку каменів")
    void testDistanceAndStonesSetters() {
        necklace.setDistancePercent(45.5);
        assertEquals(45.5, necklace.getDistancePercent(), 0.001);

        ArrayList<Stone> newStonesList = new ArrayList<>();
        newStonesList.add(diamond);
        necklace.setStones(newStonesList);
        assertEquals(1, necklace.getStones().size());
        assertEquals(diamond, necklace.getStones().get(0));
    }

    @Test
    @DisplayName("Перевірка методу сортування каменів")
    void testSortStones() {
        // За замовчуванням: diamond (value 6000), ruby (6000), amethyst (500)
        // Сортуємо за прозорістю
        necklace.sortStones(StoneComparators.BY_TRANSPARENCY);
        // Очікуємо: amethyst (0.5), ruby (0.8), diamond (1.0)
        assertEquals(amethyst, necklace.getStones().get(0));
        assertEquals(ruby, necklace.getStones().get(1));
        assertEquals(diamond, necklace.getStones().get(2));
    }

}