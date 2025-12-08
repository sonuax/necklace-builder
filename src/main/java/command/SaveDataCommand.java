package command;

import model.Stone;
import model.Necklace;
import java.util.ArrayList;
import java.util.List;

public class SaveDataCommand implements Command {
    private final ArrayList<Stone> stoneDatabase;
    private final List<Necklace> allNecklaces;

    // Приймаємо обидві колекції, які потрібно зберегти
    public SaveDataCommand(ArrayList<Stone> stoneDatabase, List<Necklace> allNecklaces) {
        this.stoneDatabase = stoneDatabase;
        this.allNecklaces = allNecklaces;
    }

    @Override
    public void execute() {
        System.out.println("\n--- 💾 ЗБЕРЕЖЕННЯ ДАНИХ ---");

        // Зберігаємо базу каменів
        DataSerializer.saveStoneDatabase(stoneDatabase);

        // Зберігаємо колекцію всіх намист
        DataSerializer.saveNecklaceHistory(allNecklaces);

        System.out.println("✅ Операція збереження завершена.");
    }
}