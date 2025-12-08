package model;

// Напівдорогоцінний камінь
public class SemiPreciousStone extends Stone {
    private static final long serialVersionUID = 4L;

    private int decorativeGrade; // Декоративність (1-10)

    public SemiPreciousStone(String name, String color, double weight, double pricePerCarat, double transparency, int decorativeGrade) {
        super(name, color, weight, pricePerCarat, transparency);
        this.decorativeGrade = decorativeGrade;
    }

    public int getDecorativeGrade() {
        return decorativeGrade;
    }

    public void setDecorativeGrade(int decorativeGrade) {
        this.decorativeGrade = decorativeGrade;
    }

    @Override
    public void printInfo() {
        printBaseInfo();
        System.out.printf("Тип: Напівкоштовний | Декорат.: %d/10 |\n", decorativeGrade);
    }
}