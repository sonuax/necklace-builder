package command;

import model.Stone;
import java.util.ArrayList;

public class ViewStoneDatabaseCommand implements Command {
    private final ArrayList<Stone> stoneDatabase;

    public ViewStoneDatabaseCommand(ArrayList<Stone> stoneDatabase) {
        this.stoneDatabase = stoneDatabase;
    }

    @Override
    public void execute() {
        System.out.println("\n--- 👁️ ПЕРЕГЛЯД БАЗИ КАМЕНІВ ---");

        if (stoneDatabase.isEmpty()) {
            System.out.println("⚠️ База даних каменів пуста. Додайте камені або завантажте дані.");
            return;
        }

        System.out.println("База містить " + stoneDatabase.size() + " каменів:");
        System.out.println("-------------------------------------------------------------------------------------------------");

        // Перебираємо всі камені та виводимо повну інформацію (використовуючи printInfo)
        for (Stone stone : stoneDatabase) {
            stone.printInfo();
        }

        System.out.println("-------------------------------------------------------------------------------------------------");
    }
}