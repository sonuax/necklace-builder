package command;

import model.Necklace;
import model.Stone;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;

public class LoadDataCommand implements Command {
    // 1. Додаємо логер
    private static final Logger logger = LogManager.getLogger(LoadDataCommand.class);

    private final Necklace necklaceReceiver;
    private final ArrayList<Stone> stoneDatabase;

    public LoadDataCommand(Necklace necklaceReceiver, ArrayList<Stone> stoneDatabase) {
        this.necklaceReceiver = necklaceReceiver;
        this.stoneDatabase = stoneDatabase;
    }

    @Override
    public void execute() {
        System.out.println("\n--- 📂 ЗАВАНТАЖЕННЯ ДАНИХ ---");
        try {
            // Використовуємо loadStoneDatabase()
            ArrayList<Stone> loadedStones = DataSerializer.loadStoneDatabase();

            if (!loadedStones.isEmpty()) {
                // Оновлюємо основну базу даних в пам'яті
                stoneDatabase.clear();
                stoneDatabase.addAll(loadedStones);

                // Оновлюємо лічильник ID, щоб нові камені не мали дублікатів ID
                int maxId = stoneDatabase.stream().mapToInt(Stone::getId).max().orElse(0);
                Stone.setNextId(maxId);

                System.out.println("✅ База каменів оновлена: завантажено " + loadedStones.size() + " каменів.");

                // 2. Лог успіху
                logger.info("Успішно завантажено базу каменів з файлу (" + loadedStones.size() + " шт.).");
            } else {
                System.out.println("⚠️ База каменів не завантажена, оскільки файл пустий або відсутній.");
                logger.warn("Спроба завантаження: файл пустий або не знайдено.");
            }
        } catch (Exception e) {
            System.out.println("❌ Помилка при завантаженні даних.");
            // 3. Лог помилки
            logger.error("Критична помилка при завантаженні файлу бази даних.", e);
        }
    }
}