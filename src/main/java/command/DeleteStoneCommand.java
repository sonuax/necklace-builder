package command;

import model.Stone;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Optional;
import java.util.Scanner;

public class DeleteStoneCommand implements Command {
    private final ArrayList<Stone> stoneDatabase;

    public DeleteStoneCommand(ArrayList<Stone> stoneDatabase) {
        this.stoneDatabase = stoneDatabase;
    }

    @Override
    public void execute() {
        if (stoneDatabase.isEmpty()) {
            System.out.println("⚠️ База каменів пуста. Видалення неможливе.");
            return;
        }

        Scanner scanner = ConsoleReader.getScanner();
        System.out.println("\n--- 🗑️ ВИДАЛЕННЯ КАМЕНЯ ---");

        // Використовуємо новий, коротший метод для зручного списку
        System.out.println("Наявні камені:");
        stoneDatabase.forEach(Stone::printListInfo);
        System.out.println("----------------------------------------");

        try {
            System.out.print("Введіть ID каменю для видалення: ");
            int idToDelete = scanner.nextInt();
            scanner.nextLine();

            // Використовуємо Optional для безпечного пошуку
            Optional<Stone> stoneOpt = stoneDatabase.stream()
                    .filter(s -> s.getId() == idToDelete)
                    .findFirst();

            if (stoneOpt.isPresent()) {
                Stone stone = stoneOpt.get();

                // Видаляємо камінь з бази
                stoneDatabase.remove(stone);

                System.out.println("✅ Камінь \"" + stone.getName() + "\" (ID: " + idToDelete + ") успішно видалено з бази.");
            } else {
                System.out.println("❌ Камінь з ID " + idToDelete + " не знайдено.");
            }

        } catch (InputMismatchException e) {
            System.out.println("❌ Невірний формат введення. Введіть ID як число.");
            scanner.nextLine(); // Очищення буфера
        }
    }
}