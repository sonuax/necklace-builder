package command;
import model.PreciousStone;
import model.SemiPreciousStone;
import model.Stone;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

public class AddStoneCommand implements Command {
    private final ArrayList<Stone> stoneDatabase;

    public AddStoneCommand(ArrayList<Stone> stoneDatabase) {
        this.stoneDatabase = stoneDatabase;
    }

    @Override
    public void execute() {
        Scanner scanner = ConsoleReader.getScanner();
        System.out.println("\n--- ДОДАВАННЯ КАМЕНЯ ---");

        try {
            System.out.print("Тип (1-Дорогоцінний, 2-Напівкоштовний): ");
            int type = scanner.nextInt();
            scanner.nextLine();

            // Загальні параметри
            System.out.print("Назва: "); String name = scanner.nextLine();
            System.out.print("Колір: "); String color = scanner.nextLine();
            System.out.print("Вага (карат): "); double weight = scanner.nextDouble();
            scanner.nextLine();
            System.out.print("Ціна за карат: "); double pricePerCarat = scanner.nextDouble();
            scanner.nextLine();
            System.out.print("Прозорість (0.0 - 1.0): "); double transparency = scanner.nextDouble();
            scanner.nextLine();

            Stone newStone = null;
            if (type == 1) {
                // Введення специфічних параметрів для PreciousStone
                System.out.print("Чистота (IF/VVS/VS/SI...): "); String clarity = scanner.nextLine();
                System.out.print("Сертифікат ID: "); String cert = scanner.nextLine();
                System.out.print("Огранка: "); String cut = scanner.nextLine();
                newStone = new PreciousStone(name, color, weight, pricePerCarat, transparency, clarity, cert, cut);

            } else if (type == 2) {
                // Введення специфічних параметрів для SemiPreciousStone
                System.out.print("Декоративність (1-10): "); int grade = scanner.nextInt();
                newStone = new SemiPreciousStone(name, color, weight, pricePerCarat, transparency, grade);

            }

            if (newStone != null) {
                stoneDatabase.add(newStone);
                System.out.println("✅ Камінь " + name + " (ID: " + newStone.getId() + ") додано до бази.");
            } else {
                System.out.println("❌ Невірний тип каменю.");
            }

        } catch (InputMismatchException e) {
            System.out.println("❌ Невірний формат введення. Спробуйте ще раз.");
            scanner.nextLine(); // Очищення неправильного вводу
        }
    }
}