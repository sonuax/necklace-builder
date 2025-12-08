package app;

import command.Command;
import command.ConsoleReader;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.InputMismatchException;

public class MenuInvoker {
    private final Map<Integer, Command> menuCommands = new HashMap<>();

    public void addCommand(int key, Command command) {
        menuCommands.put(key, command);
    }

    public void runMenu() {
        Scanner scanner = ConsoleReader.getScanner();
        while (true) {
            displayMenu();
            System.out.print("Оберіть дію: ");
            try {
                int choice = scanner.nextInt();
                scanner.nextLine();
                if (menuCommands.containsKey(choice)) {
                    menuCommands.get(choice).execute();
                } else {
                    System.out.println("❌ Невірний вибір. Спробуйте ще раз.");
                }
            } catch (InputMismatchException e) {
                System.out.println("❌ Введення має бути числом.");
                scanner.nextLine();
            }
        }
    }

// ... інша частина класу MenuInvoker

    private void displayMenu() {
        System.out.println("\n=============================================");
        System.out.println("            МЕНЮ NecklaceBuilder             ");
        System.out.println("=============================================");

        // --- УПРАВЛІННЯ БАЗОЮ КАМЕНІВ ---
        System.out.println("  [1] Завантажити базу каменів (з файлу)");
        System.out.println("  [2] Додати новий камінь до бази");
        System.out.println("  [3] Сформувати намисто (інтерактивний вибір)");
        System.out.println("  [4] Розрахувати характеристики намиста (Вага, Ціна)");
        System.out.println("  [5] Сортувати камені в намисті");
        System.out.println("  [6] Пошук за діапазоном прозорості");
        System.out.println("  [7] Редагувати параметри каменю за ID");
        System.out.println("  [8] Видалити камінь з бази за ID");
        System.out.println("  [9] Пошук каменів за назвою або типом");
        System.out.println(" [10] Пошук намиста за ID (в історії)");
        System.out.println(" [11] 💾 ЗБЕРЕГТИ ВСІ ДАНІ (базу каменів та намиста)");
        System.out.println(" [12] ▶️ Переглянути повну базу каменів");
        System.out.println(" [13] Переглянути історію всіх намист");
        System.out.println(" [14] 🔄 ВИБРАТИ поточне намисто (за ID)");
        System.out.println("  [0] Вихід");
        System.out.println("=============================================");
    }

}