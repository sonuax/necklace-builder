package command;

import model.Necklace;
import model.Stone;
import java.util.ArrayList;
import java.util.Scanner;

public class FindByNameOrTypeCommand implements Command {
    private final Necklace necklaceReceiver;

    public FindByNameOrTypeCommand(Necklace necklaceReceiver) {
        this.necklaceReceiver = necklaceReceiver;
    }

    @Override
    public void execute() {
        if (necklaceReceiver.getStones().isEmpty()) {
            System.out.println("⚠️ Намисто пусте. Немає чого шукати.");
            return;
        }

        Scanner scanner = ConsoleReader.getScanner();
        System.out.println("\n--- 🔍 ПОШУК ЗА НАЗВОЮ/ТИПОМ ---");
        System.out.print("Введіть назву або тип каменю для пошуку (наприклад, 'Сапфір' або 'Precious'): ");
        String query = scanner.nextLine();

        // Виклик методу-отримувача
        ArrayList<Stone> foundStones = necklaceReceiver.findByNameOrType(query);

        if (foundStones.isEmpty()) {
            System.out.println("⚠️ Камені за запитом '" + query + "' не знайдено.");
            return;
        }

        System.out.println("✅ Знайдено " + foundStones.size() + " каменів:");
        for (Stone stone : foundStones) {
            stone.printInfo();
        }
    }
}