package command;
import app.NecklaceWrapper;
import model.Necklace;
import model.Stone;
import model.StoneComparators;
import java.util.Comparator;
import java.util.InputMismatchException;
import java.util.Scanner;


public class SortStonesCommand implements Command {
    private final NecklaceWrapper currentNecklaceWrapper;
    public SortStonesCommand(NecklaceWrapper currentNecklaceWrapper) {
        this.currentNecklaceWrapper = currentNecklaceWrapper;
    }
    @Override
    public void execute() {
        Necklace currentNecklace = currentNecklaceWrapper.getCurrentNecklace(); // <<< Отримуємо актуальний об'єкт
        if (currentNecklace.getStones().isEmpty()) {
            System.out.println("⚠️ Намисто пусте. Немає чого сортувати.");
            return;
        }

        Scanner scanner = ConsoleReader.getScanner();
        System.out.println("\n--- СОРТУВАННЯ НАМИСТА ---");
        System.out.println("1. За цінністю (спадання)");
        System.out.println("2. За прозорістю (зростання)");
        System.out.println("3. За масою (вагою, зростання)");
        System.out.print("Оберіть критерій: ");

        try {
            int choice = scanner.nextInt();
            scanner.nextLine();
            Comparator<Stone> comparator;

            switch (choice) {
                case 1: comparator = StoneComparators.BY_VALUE; break;
                case 2: comparator = StoneComparators.BY_TRANSPARENCY; break;
                case 3: comparator = StoneComparators.BY_WEIGHT; break;
                default:
                    System.out.println("❌ Невірний вибір. Сортування скасовано.");
                    return;
            }

            currentNecklace.sortStones(comparator);
            System.out.println("✅ Камені успішно відсортовані.");
            // Виводимо результат
            currentNecklace.printNecklaceInfo();

        } catch (InputMismatchException e) {
            System.out.println("❌ Невірний формат введення.");
            scanner.nextLine();
        }
    }
}