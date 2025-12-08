package model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class StoneTest {

    // Для перехоплення System.out.println (щоб протестувати printInfo)
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    @BeforeEach
    void setUpStreams() {
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void restoreStreams() {
        System.setOut(originalOut);
    }

    @Test
    @DisplayName("PreciousStone: повне покриття (Getters, Setters, Print)")
    void testPreciousStoneFullCoverage() {
        // 1. Конструктор
        PreciousStone stone = new PreciousStone("Diamond", "White", 1.5, 5000.0, 1.0, "IF", "Cert123", "Round");

        // 2. Перевірка початкових значень (Getters)
        assertEquals("Diamond", stone.getName());
        assertEquals("IF", stone.getClarity());
        assertEquals("Cert123", stone.getCertificateId());
        assertEquals("Round", stone.getCut());

        // 3. Перевірка зміни значень (Setters) - ЦЕ ПІДНІМЕ METHOD COVERAGE
        stone.setName("NewName");
        stone.setClarity("VVS1");
        stone.setCertificateId("NewCert");
        stone.setCut("Oval");

        assertEquals("NewName", stone.getName());
        assertEquals("VVS1", stone.getClarity());
        assertEquals("NewCert", stone.getCertificateId());
        assertEquals("Oval", stone.getCut());

        // 4. Перевірка методу printInfo() - ЦЕ ПІДНІМЕ LINE COVERAGE
        stone.printInfo();
        String output = outContent.toString();
        assertTrue(output.contains("Дорогоцінний"));
        assertTrue(output.contains("VVS1")); // Перевіряємо нове значення
    }

    @Test
    @DisplayName("SemiPreciousStone: повне покриття (Getters, Setters, Print)")
    void testSemiPreciousStoneFullCoverage() {
        // 1. Конструктор
        SemiPreciousStone stone = new SemiPreciousStone("Amber", "Yellow", 10.0, 50.0, 0.5, 5);

        // 2. Перевірка початкових значень (Getters)
        assertEquals("Amber", stone.getName());
        assertEquals(5, stone.getDecorativeGrade());

        // 3. Перевірка зміни значень (Setters)
        stone.setName("NewAmber");
        stone.setDecorativeGrade(10);

        assertEquals("NewAmber", stone.getName());
        assertEquals(10, stone.getDecorativeGrade());

        // 4. Перевірка методу printInfo()
        stone.printInfo();
        String output = outContent.toString();
        assertTrue(output.contains("Напівкоштовний"));
        assertTrue(output.contains("10/10"));
    }

    @Test
    @DisplayName("Stone (Abstract): покриття базових сеттерів")
    void testBaseStoneSetters() {
        // Використовуємо реалізацію SemiPreciousStone для тестування батьківських методів
        Stone stone = new SemiPreciousStone("Base", "Color", 1, 1, 1, 1);

        // Тестуємо всі сеттери базового класу Stone
        stone.setName("UpdatedName");
        stone.setColor("Red");
        stone.setWeight(5.5);
        stone.setPricePerCarat(999.9);
        stone.setTransparency(0.1);

        assertEquals("UpdatedName", stone.getName());
        assertEquals("Red", stone.getColor());
        assertEquals(5.5, stone.getWeight(), 0.001);
        assertEquals(999.9, stone.getPricePerCarat(), 0.001);
        assertEquals(0.1, stone.getTransparency(), 0.001);

        // Перевірка розрахунку вартості
        // 5.5 * 999.9 = 5499.45
        assertEquals(5499.45, stone.getValue(), 0.01);
    }

    @Test
    @DisplayName("ID генерується та є унікальним")
    void testIdGeneration() {
        Stone s1 = new PreciousStone("S1", "Red", 1, 1, 1, "A", "B", "C");
        Stone s2 = new SemiPreciousStone("S2", "Blue", 1, 1, 1, 5);

        // Проста перевірка, що ID існують і вони різні
        assertTrue(s1.getId() > 0);
        assertTrue(s2.getId() > 0);
        assertNotEquals(s1.getId(), s2.getId());
    }
}