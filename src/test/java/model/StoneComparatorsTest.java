package model;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class StoneComparatorsTest {

    @Test
    void testSortByValueDescending() {
        // Stone 1: 1.0 * 100 = 100
        Stone cheap = new SemiPreciousStone("Cheap", "C", 1.0, 100.0, 0.5, 1);
        // Stone 2: 1.0 * 1000 = 1000
        Stone expensive = new PreciousStone("Expensive", "E", 1.0, 1000.0, 1.0, "C", "Cert", "Cut");

        List<Stone> stones = new ArrayList<>();
        stones.add(cheap);
        stones.add(expensive);

        // Сортуємо
        Collections.sort(stones, StoneComparators.BY_VALUE);

        // Очікуємо: Expensive (перший), Cheap (другий)
        assertEquals(expensive, stones.get(0));
        assertEquals(cheap, stones.get(1));
    }

    @Test
    void testSortByTransparencyAscending() {
        Stone cloudy = new SemiPreciousStone("Cloudy", "C", 1.0, 1.0, 0.2, 1);
        Stone clear = new PreciousStone("Clear", "E", 1.0, 1.0, 0.9, "C", "Cert", "Cut");

        List<Stone> stones = new ArrayList<>();
        stones.add(clear);
        stones.add(cloudy);

        Collections.sort(stones, StoneComparators.BY_TRANSPARENCY);

        // Очікуємо від меншого до більшого: Cloudy (0.2), Clear (0.9)
        assertEquals(cloudy, stones.get(0));
        assertEquals(clear, stones.get(1));
    }

    @Test
    void testSortByWeightAscending() {
        Stone light = new SemiPreciousStone("Light", "C", 1.5, 1.0, 0.5, 1);
        Stone heavy = new PreciousStone("Heavy", "E", 8.2, 1.0, 0.5, "C", "Cert", "Cut");

        List<Stone> stones = new ArrayList<>();
        stones.add(heavy);
        stones.add(light);

        Collections.sort(stones, StoneComparators.BY_WEIGHT);

        // Очікуємо від меншої до більшої маси: Light (1.5), Heavy (8.2)
        assertEquals(light, stones.get(0));
        assertEquals(heavy, stones.get(1));
    }
}