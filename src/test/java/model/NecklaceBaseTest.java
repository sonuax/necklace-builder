package model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NecklaceBaseTest {

    @Test
    @DisplayName("Конструктор коректно ініціалізує поля")
    void testConstructor() {
        NecklaceBase base = new NecklaceBase("Silver", 15.5, 800.0);

        assertEquals("Silver", base.getMaterial());
        assertEquals("Silver", base.getName()); // Перевіряємо аліас getName()
        assertEquals(15.5, base.getWeight(), 0.001);
        assertEquals(800.0, base.getPrice(), 0.01);
    }

    @Test
    @DisplayName("Конструктор за замовчуванням створює коректні дефолтні значення")
    void testDefaultConstructor() {
        NecklaceBase base = new NecklaceBase();

        assertNotNull(base.getMaterial());
        assertEquals("Metal Alloy", base.getMaterial());
        assertEquals(0.0, base.getWeight());
        assertEquals(0.0, base.getPrice());
    }
}