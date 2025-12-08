package command;
import model.Necklace;
import model.Stone;
import java.util.ArrayList;

public class LoadDataCommand implements Command {
    private final Necklace necklaceReceiver;
    private final ArrayList<Stone> stoneDatabase;

    public LoadDataCommand(Necklace necklaceReceiver, ArrayList<Stone> stoneDatabase) {
        this.necklaceReceiver = necklaceReceiver;
        this.stoneDatabase = stoneDatabase;
    }

    @Override
    public void execute() {
        // Використовуємо loadStoneDatabase() замість loadDatabase()
        ArrayList<Stone> loadedStones = DataSerializer.loadStoneDatabase();

        if (!loadedStones.isEmpty()) {
            // Оновлюємо основну базу даних в пам'яті
            stoneDatabase.clear();
            stoneDatabase.addAll(loadedStones);
            System.out.println("✅ База каменів оновлена: завантажено " + loadedStones.size() + " каменів.");
        } else {
            System.out.println("⚠️ База каменів не завантажена, оскільки файл пустий або відсутній.");
        }
    }
}