package command;

import model.Necklace;
import java.util.List;
import java.util.Scanner;
import java.util.Optional;
import java.util.InputMismatchException;

public class FindNecklaceCommand implements Command {
    // Команда працює з колекцією ВСІХ намист
    private final List<Necklace> allNecklaces;

    public FindNecklaceCommand(List<Necklace> allNecklaces) {
        this.allNecklaces = allNecklaces;
    }

    @Override
    public void execute() {
        if (allNecklaces.isEmpty()) {
            System.out.println("⚠️ У системі немає збережених намист.");
            return;
        }

        Scanner scanner = ConsoleReader.getScanner();
        System.out.println("\n--- 🔎 ПОШУК НАМИСТА ЗА ID ---");

        try {
            System.out.print("Введіть ID намиста для пошуку: ");
            int id = scanner.nextInt();
            scanner.nextLine();

            Optional<Necklace> necklaceOpt = allNecklaces.stream()
                    .filter(n -> n.getId() == id)
                    .findFirst();

            if (necklaceOpt.isPresent()) {
                System.out.println("✅ Намисто знайдено:");
                necklaceOpt.get().printNecklaceInfo(); // Вивід всієї інформації
            } else {
                System.out.println("❌ Намисто з ID " + id + " не знайдено.");
            }

        } catch (InputMismatchException e) {
            System.out.println("❌ Невірний формат введення. ID має бути числом.");
            scanner.nextLine();
        }
    }
}