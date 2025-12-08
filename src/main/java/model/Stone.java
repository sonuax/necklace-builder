package model;

import java.io.Serializable;

public abstract class Stone implements Serializable, Comparable<Stone> {
    private static final long serialVersionUID = 2L;
    // Змінено на volatile, щоб ID оновлювався при завантаженні
    private static volatile int nextId = 1;

    private final int id; // Унікальний ID [cite: 35, 167]
    private String name;
    private String color;
    private double weight; // Вага у каратах
    private double pricePerCarat; // Ціна за карат
    private double transparency; // Прозорість (0.0 до 1.0)

    protected Stone(String name, String color, double weight, double pricePerCarat, double transparency) {
        this.id = getNextId();
        this.name = name;
        this.color = color;
        this.weight = weight;
        this.pricePerCarat = pricePerCarat;
        this.transparency = transparency;
    }

    private static synchronized int getNextId() {
        return nextId++;
    }

    // Метод для обчислення повної вартості каменю
    public double getValue() {
        return this.weight * this.pricePerCarat; // weight * pricePerCarat
    }

    // Абстрактний метод для виведення специфічної інформації
    public abstract void printInfo();

    // Загальний вивід
    public void printBaseInfo() {
        System.out.printf("| ID: %-3d | Назва: %-15s | Колір: %-8s | Вага: %-5.2f | Ціна/Карат: %-7.0f | Прозор.: %-5.2f | ВАРТІСТЬ: %-9.0f | ",
                id, name, color, weight, pricePerCarat, transparency, getValue());
    }

    public void printListInfo() {
        System.out.printf("  ID: %-4d | Назва: %-15s | Вага: %-6.2f карат | Вартість: %-8.0f грн.\n",
                id, name, weight, getValue());
    }

    // Сортування за замовчуванням (цінністю)
    @Override
    public int compareTo(Stone other) {
        // Сортування за зменшенням вартості (від найціннішого)
        return Double.compare(other.getValue(), this.getValue());
    }

    // Getters and Setters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getColor() { return color; }
    public double getWeight() { return weight; }
    public double getPricePerCarat() { return pricePerCarat; }
    public double getTransparency() { return transparency; }


    public void setName(String name) {
        this.name = name;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public void setPricePerCarat(double pricePerCarat) {
        this.pricePerCarat = pricePerCarat;
    }

    public void setTransparency(double transparency) {
        this.transparency = transparency;
    }

    // Викликається при завантаженні бази даних, щоб встановити коректний nextId
    public static void setNextId(int lastId) {
        // Встановлюємо наступний ID на max(поточний nextId, останній завантажений ID + 1)
        if (lastId >= nextId) {
            nextId = lastId + 1;
        }
    }

}