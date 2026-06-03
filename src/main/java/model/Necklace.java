package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class Necklace implements Serializable {

    private static final long serialVersionUID = 1L;
    private static volatile int nextNecklaceId = 1;

    // поле ID
    private int id;

    private ArrayList<Stone> stones;
    private NecklaceBase base;
    private String name;
    private double distancePercent;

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
    public void setId(int id) { this.id = id; }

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



    // Getters
    public ArrayList<Stone> getStones() { return stones; }
    public NecklaceBase getBase() { return base; }
    // Setter для заміни бази, наприклад
    public void setStones(ArrayList<Stone> stones) { this.stones = stones; }

    public String getName() {
        return name != null ? name : "Ювелірний виріб №" + id;
    }
    public void setName(String name) { this.name = name; }

    public double getDistancePercent() { return distancePercent; }
    public void setDistancePercent(double distancePercent) { this.distancePercent = distancePercent; }
}