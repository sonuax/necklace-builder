package command;

import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class AdvancedEditTest extends CommandTestBase {

    private ArrayList<Stone> stoneDatabase;

    @BeforeEach
    void init() {
        stoneDatabase = new ArrayList<>();
        Stone.setNextId(200);
    }

    @Test
    void testEditAllBaseFields() {
        // Цей тест покриває успішні кейси 1-5
        Stone s = new SemiPreciousStone("Base", "White", 10.0, 100.0, 0.5, 5);
        stoneDatabase.add(s);
        int id = s.getId();
        EditStoneCommand cmd = new EditStoneCommand(stoneDatabase);

        // 1. Назва
        provideInput(id + "\n1\nNewName\n");
        cmd.execute();
        assertEquals("NewName", s.getName());

        // 2. Колір
        provideInput(id + "\n2\nRed\n");
        cmd.execute();
        assertEquals("Red", s.getColor());

        // 3. Вага
        provideInput(id + "\n3\n20.5\n");
        cmd.execute();
        assertEquals(20.5, s.getWeight(), 0.01);

        // 4. Ціна
        provideInput(id + "\n4\n999.9\n");
        cmd.execute();
        assertEquals(999.9, s.getPricePerCarat(), 0.01);

        // 5. Прозорість
        provideInput(id + "\n5\n0.1\n");
        cmd.execute();
        assertEquals(0.1, s.getTransparency(), 0.01);
    }

    @Test
    void testEditPreciousFields() {
        // Покриває кейси 6, 7, 8 для Дорогоцінних
        PreciousStone s = new PreciousStone("Dia", "W", 1, 1, 1, "VVS", "Cert1", "Round");
        stoneDatabase.add(s);
        int id = s.getId();
        EditStoneCommand cmd = new EditStoneCommand(stoneDatabase);

        // 6. Чистота
        provideInput(id + "\n6\nIF\n");
        cmd.execute();
        assertEquals("IF", s.getClarity());

        // 7. Сертифікат
        provideInput(id + "\n7\nNewCert\n");
        cmd.execute();
        assertEquals("NewCert", s.getCertificateId());

        // 8. Огранка
        provideInput(id + "\n8\nOval\n");
        cmd.execute();
        assertEquals("Oval", s.getCut());
    }

    @Test
    void testEditSemiPreciousFields() {
        // Покриває кейс 6 для Напівкоштовних
        SemiPreciousStone s = new SemiPreciousStone("Amb", "Y", 1, 1, 1, 5);
        stoneDatabase.add(s);
        int id = s.getId();

        // 6. Декоративність
        provideInput(id + "\n6\n10\n");
        new EditStoneCommand(stoneDatabase).execute();

        assertEquals(10, s.getDecorativeGrade());
    }

    @Test
    void testTypeMismatchErrors() {
        // Цей тест критичний для покриття!
        // пробуємо редагувати поля дорогоцінних каменів у напівкоштовного.
        // Це змусить код зайти в гілки "else return false" у switch-case.

        SemiPreciousStone s = new SemiPreciousStone("Amb", "Y", 1, 1, 1, 5);
        stoneDatabase.add(s);
        int id = s.getId();
        EditStoneCommand cmd = new EditStoneCommand(stoneDatabase);

        // Спроба змінити Сертифікат (7) для Напівкоштовного (помилка логіки)
        provideInput(id + "\n7\nNewCert\n");
        cmd.execute();
        // Перевіряємо, що нічого не впало і вивід містить попередження
        String out1 = getOutput();
        assertTrue(out1.contains("не підходить") || out1.contains("скасовано"),
                "Має бути повідомлення, що параметр не підходить");

        // Спроба змінити Огранку (8) для Напівкоштовного
        provideInput(id + "\n8\nRound\n");
        cmd.execute();
    }

    @Test
    void testInputValidationInsideFields() {
        // Цей тест покриває рядки "if (!scanner.hasNextDouble())"
        //  вибираємо правильне поле, але вводимо "сміття" замість числа.

        Stone s = new SemiPreciousStone("Base", "W", 10.0, 100.0, 0.5, 5);
        stoneDatabase.add(s);
        int id = s.getId();
        EditStoneCommand cmd = new EditStoneCommand(stoneDatabase);

        // 1. Вибираємо Вагу (3), але пишемо текст "abc"
        provideInput(id + "\n3\nabc\n");
        cmd.execute();
        assertEquals(10.0, s.getWeight(), "Вага не мала змінитися");

        // 2. Вибираємо Ціну (4), пишемо текст
        provideInput(id + "\n4\nabc\n");
        cmd.execute();
        assertEquals(100.0, s.getPricePerCarat(), "Ціна не мала змінитися");

        // 3. Вибираємо Прозорість (5), пишемо текст
        provideInput(id + "\n5\nabc\n");
        cmd.execute();
        assertEquals(0.5, s.getTransparency(), "Прозорість не мала змінитися");
    }

    @Test
    void testGeneralErrors() {
        Stone s = new SemiPreciousStone("S", "C", 1, 1, 1, 1);
        stoneDatabase.add(s);
        EditStoneCommand cmd = new EditStoneCommand(stoneDatabase);

        // 1. Невірний ID
        provideInput("9999\n");
        cmd.execute();
        assertTrue(getOutput().contains("не знайдено"));

        // 2. Невірний пункт меню (99)
        provideInput(s.getId() + "\n99\n");
        cmd.execute();
        assertTrue(getOutput().contains("Невірний формат") || getOutput().contains("скасовано") || getOutput().contains("false"));

        // 3. Невірний формат вибору меню (текст у меню)
        provideInput(s.getId() + "\nNotNum\n");
        cmd.execute();
        assertTrue(getOutput().contains("Невірний вибір") || getOutput().contains("Невірний формат"));
    }

    @Test
    void testEmptyDatabase() {
        stoneDatabase.clear();
        new EditStoneCommand(stoneDatabase).execute();
        assertTrue(getOutput().contains("пуста"));
    }
}