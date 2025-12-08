package model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StoneNaturalOrderTest {

    @Test
    @DisplayName("Comparable сортує камені за спаданням вартості (найдорожчі перші)")
    void testNaturalOrdering() {
        // Вартість: 10 * 10 = 100
        Stone cheap = new SemiPreciousStone("Cheap", "C", 10.0, 10.0, 0.5, 1);

        // Вартість: 5 * 100 = 500
        Stone expensive = new PreciousStone("Expensive", "E", 5.0, 100.0, 1.0, "C", "Cert", "Cut");

        List<Stone> stones = new ArrayList<>();
        stones.add(cheap);
        stones.add(expensive);

        // Використовуємо Collections.sort без компаратора (використовує compareTo)
        Collections.sort(stones);

        // Оскільки в compareTo реалізовано: Double.compare(other.getValue(), this.getValue())
        // Це сортування за СПАДАННЯМ (Descending).
        // Першим має бути дорогий камінь.

        assertEquals(expensive, stones.get(0), "Найдорожчий камінь має бути першим");
        assertEquals(cheap, stones.get(1), "Найдешевший камінь має бути останнім");
    }

    @Test
    @DisplayName("compareTo повертає коректні значення int")
    void testCompareToReturnValue() {
        Stone s1 = new SemiPreciousStone("S1", "C", 1.0, 100.0, 0.5, 1); // 100
        Stone s2 = new SemiPreciousStone("S2", "C", 1.0, 200.0, 0.5, 1); // 200

        // s1.compareTo(s2) -> порівнюємо 200 (other) і 100 (this) -> 200 > 100 -> поверне +1
        assertTrue(s1.compareTo(s2) > 0, "Менший камінь порівняний з більшим має повернути > 0 (щоб піти в кінець)");

        // s2.compareTo(s1) -> порівнюємо 100 (other) і 200 (this) -> 100 < 200 -> поверне -1
        assertTrue(s2.compareTo(s1) < 0, "Більший камінь порівняний з меншим має повернути < 0 (щоб піти на початок)");
    }
}