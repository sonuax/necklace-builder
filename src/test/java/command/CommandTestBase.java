package command;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

// Переконайтеся, що цей клас доступний
import command.ConsoleReader;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Locale;

public class CommandTestBase {

    protected final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    protected final PrintStream originalOut = System.out;
    protected final InputStream originalIn = System.in;
    private Locale originalLocale;

    @BeforeEach
    public void setUpStreams() {
        // 1. Ставимо US локаль (щоб числа були через крапку: 1.5)
        originalLocale = Locale.getDefault();
        Locale.setDefault(Locale.US);

        // 2. Перехоплюємо вивід (System.out)
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    public void restoreStreams() {
        // 1. Повертаємо потоки на місце
        System.setOut(originalOut);
        System.setIn(originalIn);

        // 2. Повертаємо рідну локаль
        if (originalLocale != null) {
            Locale.setDefault(originalLocale);
        }
    }

    // Метод для імітації введення з клавіатури
    protected void provideInput(String data) {
        ByteArrayInputStream testIn = new ByteArrayInputStream(data.getBytes());
        System.setIn(testIn);
        ConsoleReader.setNewScanner(testIn);
    }

    // Метод для отримання тексту з консолі
    protected String getOutput() {
        return outContent.toString();
    }
}