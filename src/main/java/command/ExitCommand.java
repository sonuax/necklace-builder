package command;

// Додайте імпорти
import model.Stone;
import model.Necklace;
import java.util.ArrayList;
import java.util.List;

public class ExitCommand implements Command {
    // Приймаємо колекції, які потрібно зберегти
    private final ArrayList<Stone> stoneDatabase;
    private final List<Necklace> allNecklaces;

    public ExitCommand(ArrayList<Stone> stoneDatabase, List<Necklace> allNecklaces) {
        this.stoneDatabase = stoneDatabase;
        this.allNecklaces = allNecklaces;
    }

    @Override
    public void execute() {
        System.out.println("\n👋 Завершення роботи програми.");

        // Автоматичне збереження перед виходом
        new SaveDataCommand(stoneDatabase, allNecklaces).execute();

        System.exit(0);
    }
}