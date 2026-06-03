package model;

// Напівдорогоцінний камінь
public class SemiPreciousStone extends Stone {
    private static final long serialVersionUID = 4L;

    private int decorativeGrade; // Декоративність (1-10)
    private String cut; // Огранка

    // Новий повний конструктор з огранкою
    public SemiPreciousStone(String name, String color, double weight, double pricePerCarat, double transparency, int decorativeGrade, String cut) {
        super(name, color, weight, pricePerCarat, transparency);
        this.decorativeGrade = decorativeGrade;
        this.cut = cut;
    }

    // Зворотно-сумісний конструктор (без огранки — за замовчуванням "Cabochon")
    public SemiPreciousStone(String name, String color, double weight, double pricePerCarat, double transparency, int decorativeGrade) {
        this(name, color, weight, pricePerCarat, transparency, decorativeGrade, "Cabochon");
    }

    public int getDecorativeGrade() {
        return decorativeGrade;
    }

    public void setDecorativeGrade(int decorativeGrade) {
        this.decorativeGrade = decorativeGrade;
    }

    public String getCut() {
        return cut;
    }

    public void setCut(String cut) {
        this.cut = cut;
    }


}