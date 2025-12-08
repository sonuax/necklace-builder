package command;

import model.Necklace;
import app.NecklaceWrapper;
import model.Stone;
import model.NecklaceBase;
import app.Application;
// Додані імпорти для логування
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;

public class BuildNecklaceCommand implements Command {
    // 1. Ініціалізація логера
    private static final Logger logger = LogManager.getLogger(BuildNecklaceCommand.class);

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
            logger.warn("Спроба створити намисто при пустій базі каменів.");
            return;
        }

        Scanner scanner = ConsoleReader.getScanner();
        System.out.println("\n--- 💎 ФОРМУВАННЯ НАМИСТА ---");

        // 1. ВИБІР ОСНОВИ ДЛЯ НАМИСТА
        NecklaceBase selectedBase = selectNecklaceBase(scanner);
        if (selectedBase == null) {
            System.out.println("❌ Вибір основи скасовано.");
            logger.info("Користувач скасував вибір основи.");
            return;
        }

        System.out.println("Доступні камені в базі (ID, Назва, Вага):");
        // Виводимо базову інформацію для вибору
        stoneDatabase.forEach(Stone::printListInfo);

        System.out.print("Введіть ID каменів, які хочете додати (через пробіл або кому): ");
        String line = scanner.nextLine();
        String[] idsStr = line.split("[\\s,]+");

        // ВИПРАВЛЕНО ТУТ: Використовуємо ArrayList замість List
        ArrayList<Stone> selectedStones = new ArrayList<>();

        for (String sId : idsStr) {
            if (sId.isEmpty()) continue;
            try {
                int id = Integer.parseInt(sId);
                Optional<Stone> stoneOpt = stoneDatabase.stream().filter(s -> s.getId() == id).findFirst();

                if (stoneOpt.isPresent()) {
                    // Додаємо знайдений камінь у список для нового намиста
                    selectedStones.add(stoneOpt.get());
                } else {
                    System.out.println("⚠️ Камінь з ID " + id + " пропущено (не знайдено).");
                }
            } catch (NumberFormatException e) {
                System.out.println("⚠️ '" + sId + "' не є коректним ID.");
            }
        }

        if (!selectedStones.isEmpty()) {
            int stonesAdded = selectedStones.size();

            // Створюємо НОВИЙ об'єкт Necklace (тепер типи співпадають)
            Necklace newNecklace = new Necklace(selectedStones, selectedBase);

            // 1. Додаємо нове намисто до історії
            allNecklaces.add(newNecklace);

            // 2. Робимо його поточним для подальшої роботи
            currentNecklaceWrapper.setCurrentNecklace(newNecklace);

            System.out.println("✅ Нове намисто ID " + newNecklace.getId() + " сформовано з основою '" + selectedBase.getName() +
                    "'. Додано " + stonesAdded + " каменів.");

            // ЛОГ УСПІХУ
            logger.info("Створено нове намисто (ID: " + newNecklace.getId() + "). " +
                    "Основа: " + selectedBase.getName() + ". " +
                    "Кількість каменів: " + stonesAdded);

            // Виводимо інформацію про НОВЕ намисто
            newNecklace.printNecklaceInfo();
        } else {
            System.out.println("❌ Жодного каменю не додано. Намисто не створено.");
            logger.info("Користувач не вибрав жодного каменя. Намисто не створено.");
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