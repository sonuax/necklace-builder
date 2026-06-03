package command;

import model.PreciousStone;
import model.Stone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClearCurrentNecklaceCommandTest {

    private List<Stone> stones;
    private ClearCurrentNecklaceCommand command;

    @BeforeEach
    void setUp() {
        stones = new ArrayList<>();
        // Прибираємо останній аргумент (int), щоб відповідати конструктору
        stones.add(new PreciousStone("Діамант", "Білий", 1.0, 500.0, 1.0, "VS1", "UA-123", "Кругла"));
        stones.add(new PreciousStone("Рубін", "Червоний", 1.5, 300.0, 0.9, "VVS1", "UA-456", "Овал"));

        command = new ClearCurrentNecklaceCommand(stones);
    }

    @Test
    void testExecuteClearsTheList() {
        // Перевіряємо, що список не порожній до виконання
        assertEquals(2, stones.size(), "Список має містити 2 камені перед очищенням");

        // Виконуємо команду
        command.execute();

        // Перевіряємо, що список тепер порожній
        assertTrue(stones.isEmpty(), "Список має бути порожнім після виконання команди");
        assertEquals(0, stones.size(), "Розмір списку має бути 0");
    }
}