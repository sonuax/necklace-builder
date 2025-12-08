package command;

import model.Necklace;
import app.NecklaceWrapper;
import model.Stone;
import model.NecklaceBase;
import app.Application;

import java.util.*;

import app.NecklaceWrapper;

public class BuildNecklaceCommand implements Command {
    private final NecklaceWrapper currentNecklaceWrapper;
    private final ArrayList<Stone> stoneDatabase;
    private final List<Necklace> allNecklaces;

    public BuildNecklaceCommand(NecklaceWrapper currentNecklaceWrapper, ArrayList<Stone> stoneDatabase, List<Necklace> allNecklaces) {
        this.currentNecklaceWrapper = currentNecklaceWrapper;
        this.stoneDatabase = stoneDatabase;
        this.allNecklaces = allNecklaces;
    }

    @Override
    public void execute() {
        if (stoneDatabase.isEmpty()) {
            System.out.println("⚠️ База каменів пуста. Створення намиста неможливе.");
            return;
        }


        Scanner scanner = ConsoleReader.getScanner();
        System.out.println("\n--- 💎 ФОРМУВАННЯ НАМИСТА ---");

        // 1. ВИБІР ОСНОВИ ДЛЯ НАМИСТА
        NecklaceBase selectedBase = selectNecklaceBase(scanner);
        if (selectedBase == null) {
            System.out.println("❌ Вибір основи скасовано.");
            return;
        }

        System.out.println("Доступні камені в базі (ID, Назва, Вага):");
        // Виводимо базову інформацію для вибору
        stoneDatabase.forEach(Stone::printListInfo);


        System.out.print("\nВведіть ID каменів, які хочете додати (через пробіл або кому): ");
        String input = scanner.nextLine().trim();

        ArrayList<Stone> newNecklaceStones = new ArrayList<>();
        // Розділяємо введення за пробілом або комою
        StringTokenizer tokenizer = new StringTokenizer(input, ", ");
        int stonesAdded = 0;

        while (tokenizer.hasMoreTokens()) {
            try {
                int id = Integer.parseInt(tokenizer.nextToken().trim());

                // Знаходимо камінь у базі
                Stone stone = stoneDatabase.stream()
                        .filter(s -> s.getId() == id)
                        .findFirst()
                        .orElse(null);

                if (stone != null) {
                    newNecklaceStones.add(stone);
                    stonesAdded++;
                } else {
                    System.out.println("  > Камінь з ID " + id + " не знайдено в базі. Пропущено.");
                }
            } catch (NumberFormatException e) {
                System.out.println("  > Помилка: Невірний формат ID у введеному рядку. Пропущено.");
            }
        }


        if (stonesAdded > 0) {

            // Створюємо НОВИЙ об'єкт Necklace з унікальним ID
            Necklace newNecklace = new Necklace(newNecklaceStones, selectedBase);

            // 1. Додаємо нове намисто до історії
            allNecklaces.add(newNecklace);

            // 2. Робимо його поточним для подальшої роботи
            currentNecklaceWrapper.setCurrentNecklace(newNecklace);

            System.out.println("✅ Нове намисто ID " + newNecklace.getId() +
                    " сформовано з основою '" + selectedBase.getName() +
                    "'. Додано " + stonesAdded + " каменів.");

            // Виводимо інформацію про НОВЕ намисто
            newNecklace.printNecklaceInfo();
        } else {
            System.out.println("❌ Жодного каменю не додано. Намисто не створено.");
        }
    }

    private NecklaceBase selectNecklaceBase(Scanner scanner) {
        System.out.println("\nДоступні основи для намиста:");

        // Виводимо список з ID (індексом + 1)
        for (int i = 0; i < Application.AVAILABLE_BASES.size(); i++) {
            NecklaceBase base = Application.AVAILABLE_BASES.get(i);
            System.out.printf("  [%d] %s | Вага: %.2f гр. | Ціна: %.0f грн.\n",
                    i + 1, base.getName(), base.getWeight(), base.getPrice());
        }

        while (true) {
            try {
                System.out.print("Оберіть номер основи (або 0 для скасування): ");
                int choice = scanner.nextInt();
                scanner.nextLine();

                if (choice == 0) return null;

                if (choice > 0 && choice <= Application.AVAILABLE_BASES.size()) {
                    return Application.AVAILABLE_BASES.get(choice - 1);
                } else {
                    System.out.println("❌ Невірний номер основи. Спробуйте ще раз.");
                }
            } catch (InputMismatchException e) {
                System.out.println("❌ Невірний формат введення. Введіть число.");
                scanner.nextLine();
            }
        }
    }
}