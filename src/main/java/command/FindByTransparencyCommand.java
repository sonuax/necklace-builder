package command;
import model.Necklace;
import model.Stone;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;


public class FindByTransparencyCommand implements Command {
    private final Necklace necklaceReceiver;

    public FindByTransparencyCommand(Necklace necklaceReceiver) {
        this.necklaceReceiver = necklaceReceiver;
    }

    @Override
    public void execute() {
        List<Stone> stonesToSearch = necklaceReceiver.getStones();
        if (stonesToSearch.isEmpty()) {
            System.out.println("⚠️ У поточному намисті немає каменів для пошуку.");
            return;
        }

        Scanner scanner = ConsoleReader.getScanner();
        System.out.println("\n--- ПОШУК ЗА ПРОЗОРІСТЮ (0.0 - 1.0) ---");

        try {
            System.out.print("Введіть мінімальну прозорість: ");
            double min = scanner.nextDouble();
            System.out.print("Введіть максимальну прозорість: ");
            double max = scanner.nextDouble();
            scanner.nextLine();

            ArrayList<Stone> foundStones = necklaceReceiver.findByTransparency(min, max);

            if (foundStones.isEmpty()) {
                System.out.println("⚠️ Камені в діапазоні [" + min + " - " + max + "] не знайдено.");
                return;
            }

            System.out.println("✅ Знайдено " + foundStones.size() + " каменів:");
            for (Stone stone : foundStones) {
                stone.printInfo();
            }

        } catch (InputMismatchException e) {
            System.out.println("❌ Невірний формат введення. Використовуйте числа.");
            scanner.nextLine();
        }
    }
}