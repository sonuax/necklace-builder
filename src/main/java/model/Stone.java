package model;

import java.io.Serializable;

public abstract class Stone implements Serializable, Comparable<Stone> {
    private static final long serialVersionUID = 2L;
    private static volatile int nextId = 1;

    private int id; // Унікальний ID [cite: 35, 167]
    private String name;
    private String color;
    private double weight; // Вага у каратах
    private double pricePerCarat; // Ціна за карат
    private double transparency; // Прозорість (0.0 до 1.0)
    private boolean isCustom;

    protected Stone(String name, String color, double weight, double pricePerCarat, double transparency) {
        this.id = getNextId();
        this.name = name;
        this.color = color;
        this.weight = weight;
        this.pricePerCarat = pricePerCarat;
        this.transparency = transparency;
        this.isCustom = color != null && color.startsWith("#");
    }

    private static synchronized int getNextId() {
        return nextId++;
    }

    // Метод для обчислення повної вартості каменю
    public double getValue() {
        return this.weight * this.pricePerCarat; // weight * pricePerCarat
    }



    // Сортування за замовчуванням (цінністю)
    @Override
    public int compareTo(Stone other) {
        // Сортування за зменшенням вартості
        return Double.compare(other.getValue(), this.getValue());
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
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
        this.isCustom = color != null && color.startsWith("#");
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

    public boolean isCustom() {
        return isCustom;
    }

    public void setCustom(boolean custom) {
        this.isCustom = custom;
    }

    // Викликається при завантаженні бази даних, щоб встановити коректний nextId
    public static void setNextId(int lastId) {
        // Встановлюємо наступний ID на max(поточний nextId, останній завантажений ID + 1)
        if (lastId >= nextId) {
            nextId = lastId + 1;
        }
    }

}