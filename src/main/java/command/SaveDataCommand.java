package command;

import model.Stone;
import model.Necklace;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

public class SaveDataCommand implements Command {
    private static final Logger logger = LogManager.getLogger(SaveDataCommand.class);
    private final ArrayList<Stone> stoneDatabase;
    private final List<Necklace> allNecklaces;

    public SaveDataCommand(ArrayList<Stone> stoneDatabase, List<Necklace> allNecklaces) {
        this.stoneDatabase = stoneDatabase;
        this.allNecklaces = allNecklaces;
    }

    @Override
    public void execute() {
        System.out.println("\n--- 💾 ЗБЕРЕЖЕННЯ ДАНИХ ---");
        try {
            DataSerializer.saveStoneDatabase(stoneDatabase);
            DataSerializer.saveNecklaceHistory(allNecklaces);
            System.out.println("✅ Операція збереження завершена.");
            logger.info("Успішно збережено базу каменів (" + stoneDatabase.size() + ") та історію намист.");
        } catch (Exception e) {
            System.out.println("❌ Помилка при збереженні файлів.");
            logger.error("Критична помилка при збереженні даних!", e);
        }
    }
}