package command;

import app.NecklaceWrapper;
import model.Necklace;
import java.util.List;
import java.util.InputMismatchException;
import java.util.Scanner;

public class SelectNecklaceCommand implements Command {
    private final List<Necklace> allNecklaces;
    private final NecklaceWrapper currentNecklaceWrapper;

    public SelectNecklaceCommand(List<Necklace> allNecklaces, NecklaceWrapper currentNecklaceWrapper) {
        this.allNecklaces = allNecklaces;
        this.currentNecklaceWrapper = currentNecklaceWrapper;
    }

    @Override
    public void execute() {
        if (allNecklaces.isEmpty()) {
            System.out.println("⚠️ Історія намист пуста. Спочатку створіть намисто (дія 3).");
            return;
        }

        Scanner scanner = ConsoleReader.getScanner();
        System.out.println("\n--- 🔄 ВИБІР ПОТОЧНОГО НАМИСТА ---");

        // Виводимо список доступних намист

        new ViewNecklaceHistoryCommand(allNecklaces).execute();

        try {
            System.out.print("Введіть ID намиста, з яким бажаєте працювати: ");
            int idToSelect = scanner.nextInt();
            scanner.nextLine();

            // Знаходимо обране намисто за ID
            Necklace selected = allNecklaces.stream()
                    .filter(n -> n.getId() == idToSelect)
                    .findFirst()
                    .orElse(null);

            if (selected != null) {
                // Встановлюємо нове поточне намисто через обгортку
                currentNecklaceWrapper.setCurrentNecklace(selected);
                System.out.println("✅ Намисто ID " + idToSelect + " вибрано як поточне.");
                System.out.printf("   Поточна вага: %.2f карат | Поточна вартість: %.2f грн.\n",
                        selected.getTotalWeight(), selected.getTotalValue());
            } else {
                System.out.println("❌ Намисто з ID " + idToSelect + " не знайдено.");
            }

        } catch (InputMismatchException e) {
            System.out.println("❌ Невірний формат введення. Введіть число.");
            scanner.nextLine();
        }
    }
}