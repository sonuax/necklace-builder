package command;

import model.Stone;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Comparator;
import java.util.List;

public class SortDatabaseCommand implements Command {
    private static final Logger logger = LogManager.getLogger(SortDatabaseCommand.class);
    private final List<Stone> stoneDatabase;
    private final Comparator<Stone> comparator;

    public SortDatabaseCommand(List<Stone> stoneDatabase, Comparator<Stone> comparator) {
        this.stoneDatabase = stoneDatabase;
        this.comparator = comparator;
    }

    @Override
    public void execute() {
        if (stoneDatabase == null || comparator == null) {
            logger.warn("Неможливо відсортувати базу: null параметри.");
            return;
        }

        if (stoneDatabase.isEmpty()) {
            logger.info("База пуста. Немає чого сортувати.");
            return;
        }

        stoneDatabase.sort(comparator);
        logger.info("Базу каменів відсортовано.");
    }
}
