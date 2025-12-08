package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class Necklace implements Serializable {

    private static final long serialVersionUID = 1L;
    private static volatile int nextNecklaceId = 1;

    // Додайте поле ID
    private final int id;

     private static int nextId = 1; // Статичний лічильник

    private ArrayList<Stone> stones;
    private NecklaceBase base;

    public Necklace(ArrayList<Stone> stones, NecklaceBase base) {
        this.id = getNextNecklaceId();
        this.stones = stones;
        this.base = base;
    }

    private static synchronized int getNextNecklaceId() {
        return nextNecklaceId++;
    }
    public static void setNextNecklaceId(int lastId) {
        if (lastId >= nextNecklaceId) {
            nextNecklaceId = lastId + 1;
        }
    }
    public int getId() { return id; } // Додано Getter для ID

    // --- Бізнес-логіка (Receiver methods) ---

    // 1. Підрахунок загальної ваги (в каратах)
    public double getTotalWeight() {
        double totalWeight = 0;
        for (Stone stone : stones) {
            totalWeight += stone.getWeight();
        }
        return totalWeight;
    }

    // 2. Підрахунок загальної вартості
    public double getTotalValue() {
        double totalValue = base.getPrice(); // Додаємо вартість основи
        for (Stone stone : stones) {
            totalValue += stone.getValue();
        }
        return totalValue;
    }

    // 3. Сортування каменів за заданим критерієм
    public void sortStones(Comparator<Stone> comparator) {
        Collections.sort(stones, comparator);
    }

    // 4. Пошук каменів за діапазоном прозорості
    public ArrayList<Stone> findByTransparency(double min, double max) {
        ArrayList<Stone> result = new ArrayList<>();
        for (Stone stone : stones) {
            if (stone.getTransparency() >= min && stone.getTransparency() <= max) {
                result.add(stone);
            }
        }
        return result;
    }

    // ... всередині Necklace.java, або в StoneDatabaseManager.java

    // 5. Пошук каменів за назвою або типом
    public ArrayList<Stone> findByNameOrType(String query) {
        ArrayList<Stone> result = new ArrayList<>();
        String lowerQuery = query.toLowerCase();

        for (Stone stone : stones) {
            // Перевірка назви
            if (stone.getName().toLowerCase().contains(lowerQuery)) {
                result.add(stone);
                continue;
            }
            // Перевірка типу (класу)
            if (stone.getClass().getSimpleName().toLowerCase().contains(lowerQuery)) {
                result.add(stone);
            }
        }
        return result;
    }

    // 5. Вивід інформації про намисто
    public void printNecklaceInfo() {
        System.out.println("\n--- СКЛАД НАМИСТА ---");
        base.printInfo();
        if (stones.isEmpty()) {
            System.out.println("  > Намисто не містить каменів.");
            return;
        }

        System.out.println("Камені у складі:");
        for (Stone stone : stones) {
            stone.printInfo();
        }

        System.out.println("\n--- ЗАГАЛЬНІ ХАРАКТЕРИСТИКИ ---");
        System.out.printf("  > Загальна вага каменів: %.2f карат\n", getTotalWeight());
        System.out.printf("  > Загальна вартість (камені + основа): %.2f грн\n", getTotalValue());
        System.out.println("---------------------------------");
    }

    // Getters
    public ArrayList<Stone> getStones() { return stones; }
    public NecklaceBase getBase() { return base; }
    // Setter для заміни бази, наприклад
    public void setStones(ArrayList<Stone> stones) { this.stones = stones; }
}