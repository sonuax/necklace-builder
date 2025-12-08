// Файл: CalculateCharacteristicsCommand.java

package command;
import model.Necklace;
import app.NecklaceWrapper;
import model.Stone;
import java.util.List;

public class CalculateCharacteristicsCommand implements Command {
    private final NecklaceWrapper currentNecklaceWrapper;

    public CalculateCharacteristicsCommand(NecklaceWrapper currentNecklaceWrapper) {
        this.currentNecklaceWrapper = currentNecklaceWrapper;
    }

    @Override
    public void execute() {
        // Отримуємо поточне намисто через обгортку
        Necklace currentNecklace = currentNecklaceWrapper.getCurrentNecklace();
        List<Stone> stones = currentNecklace.getStones(); // Отримуємо список каменів

        System.out.println("\n--- ⚖️ ХАРАКТЕРИСТИКИ ПОТОЧНОГО НАМИСТА (ID: " + currentNecklace.getId() + ") ---");

        // 1. ВИВІД ДЕТАЛЕЙ ОСНОВИ
        System.out.println("--- Основа ---");

        System.out.printf("  Назва: %s | Вага: %.2f г. | Ціна: %.0f грн.\n",
                currentNecklace.getBase().getName(),
                currentNecklace.getBase().getWeight(),
                currentNecklace.getBase().getPrice());

        // 2. ВИВІД ДЕТАЛЕЙ КОЖНОГО КАМЕНЯ
        if (stones.isEmpty()) {
            System.out.println("⚠️ У намисті немає каменів.");
        } else {
            System.out.println("--- Камені (%d шт.) ---".formatted(stones.size()));

            // Заголовок таблиці
            System.out.printf("  %-4s | %-15s | %-8s | %-10s\n", "ID", "Назва", "Вага", "Вартість");
            System.out.println("  ------------------------------------------");

            // Вивід кожного каменя
            for (Stone stone : stones) {

                System.out.printf("  %-4d | %-15s | %-8.2f | %-10.0f грн.\n",
                        stone.getId(),
                        stone.getName(),
                        stone.getWeight(),
                        stone.getValue());
            }
            System.out.println("  ------------------------------------------");
        }

        // 3. ПІДСУМОК
        // Ці методи мають підсумовувати вагу та ціну основи та всіх каменів
        double totalWeight = currentNecklace.getTotalWeight();
        double totalValue = currentNecklace.getTotalValue();
        double baseWight = currentNecklace.getBase().getWeight();

        System.out.println("--- Підсумок ---");
        System.out.printf("  Загальна вага: %.2f карат (Камені) + %.2f грам (Основа)\n", totalWeight, baseWight);
        System.out.printf("  Загальна вартість (Камені + Основа): %.0f грн.\n", totalValue);
        System.out.println("----------------------------------------");
    }
}