package app;

import command.Command;
import command.ConsoleReader;
import model.Necklace;
import model.NecklaceBase;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class AppPackageTest {

    @Test
    void testNecklaceWrapper() {
        Necklace n1 = new Necklace(new ArrayList<>(), new NecklaceBase());
        NecklaceWrapper wrapper = new NecklaceWrapper(n1);

        assertSame(n1, wrapper.getCurrentNecklace());

        Necklace n2 = new Necklace(new ArrayList<>(), new NecklaceBase());
        wrapper.setCurrentNecklace(n2);

        assertSame(n2, wrapper.getCurrentNecklace());
    }

    @Test
    void testMenuInvokerAddAndExecute() {
        MenuInvoker invoker = new MenuInvoker();

        // Створюємо "фейкову" команду
        final boolean[] executed = {false};
        Command mockCommand = () -> executed[0] = true;

        invoker.addCommand(1, mockCommand);

        // Імітуємо введення: "1" (виконати команду) -> "99" (невірний вибір) -> кінець рядка
        String input = "1\n99\n";
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
        ConsoleReader.setNewScanner(in);

        // очікуємо, що Invoker впаде, коли закінчаться рядки.
        assertThrows(NoSuchElementException.class, () -> {
            invoker.runMenu();
        });

        // Головне: перевірити, що наша команда встигла виконатися перед падінням
        assertTrue(executed[0], "Команда повинна була виконатись при виборі '1'");
    }
}