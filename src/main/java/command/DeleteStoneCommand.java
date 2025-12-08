package command;

import model.Stone;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Optional;
import java.util.Scanner;

public class DeleteStoneCommand implements Command {
    private static final Logger logger = LogManager.getLogger(DeleteStoneCommand.class);
    private final ArrayList<Stone> stoneDatabase;

    public DeleteStoneCommand(ArrayList<Stone> stoneDatabase) {
        this.stoneDatabase = stoneDatabase;
    }

    @Override
    public void execute() {
        if (stoneDatabase.isEmpty()) {
            System.out.println("⚠️ База каменів пуста. Видалення неможливе.");
            logger.warn("Спроба видалення при пустій базі.");
            return;
        }

        Scanner scanner = ConsoleReader.getScanner();
        System.out.println("\n--- 🗑️ ВИДАЛЕННЯ КАМЕНЯ ---");

        System.out.println("Наявні камені:");
        stoneDatabase.forEach(Stone::printListInfo);
        System.out.println("----------------------------------------");

        try {
            System.out.print("Введіть ID каменю для видалення: ");
            int idToDelete = scanner.nextInt();
            scanner.nextLine();

            Optional<Stone> stoneOpt = stoneDatabase.stream()
                    .filter(s -> s.getId() == idToDelete)
                    .findFirst();

            if (stoneOpt.isPresent()) {
                Stone stone = stoneOpt.get();
                stoneDatabase.remove(stone);
                System.out.println("✅ Камінь \"" + stone.getName() + "\" (ID: " + idToDelete + ") успішно видалено з бази.");
                logger.info("Видалено камінь ID: " + idToDelete + " (" + stone.getName() + ")");
            } else {
                System.out.println("❌ Камінь з ID " + idToDelete + " не знайдено.");
                logger.warn("Спроба видалення неіснуючого ID: " + idToDelete);
            }

        } catch (InputMismatchException e) {
            System.out.println("❌ Невірний формат введення. Введіть ID як число.");
            logger.error("Помилка формату ID при видаленні.", e);
            scanner.nextLine();
        }
    }
}