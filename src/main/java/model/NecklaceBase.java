package model;

import java.io.Serializable;

public class NecklaceBase implements Serializable {
    private static final long serialVersionUID = 1L;
    private String material;
    private double weightGrams; // Вага основи в грамах
    private double price;       // Вартість основи

    public NecklaceBase() {
        this.material = "Metal Alloy";
        this.weightGrams = 0.0;
        this.price = 0.0;
    }

    public NecklaceBase(String material, double weightGrams, double price) {
        this.material = material;
        this.weightGrams = weightGrams;
        this.price = price;
    }

    // Getters and Setters
    public String getMaterial() { return material; }
    public double getWeight() { return weightGrams; }
    public double getPrice() { return price; }

    public void printInfo() {
        System.out.printf("  > Основа: %s, Вага: %.2f г, Вартість: %.2f грн\n",
                material, weightGrams, price);
    }

    public String getName() {
        return material;
    }
}