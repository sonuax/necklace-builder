package command;

import java.io.InputStream; // <<< ДОДАЙТЕ ЦЕЙ ІМПОРТ
import java.util.Scanner;

public class ConsoleReader {
    // ЗМІНЕНО: прибрано 'final', щоб можна було замінити у тестах
    private static Scanner SCANNER = new Scanner(System.in);

    // Приватний конструктор, щоб заборонити створення екземплярів
    private ConsoleReader() {}

    // Метод для отримання єдиного екземпляра
    public static Scanner getScanner() {
        return SCANNER;
    }

    /**
     * Метод для заміни джерела введення (використовується ВИКЛЮЧНО для тестування).
     */
    public static void setNewScanner(InputStream inputStream) { // <<< ДОДАЙТЕ ЦЕЙ МЕТОД
        SCANNER = new Scanner(inputStream);
    }
}