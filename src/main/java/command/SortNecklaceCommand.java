package command;

import model.Necklace;
import model.Stone;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Comparator;

public class SortNecklaceCommand implements Command {
    private static final Logger logger = LogManager.getLogger(SortNecklaceCommand.class);
    private final Necklace necklace;
    private final Comparator<Stone> comparator;

    public SortNecklaceCommand(Necklace necklace, Comparator<Stone> comparator) {
        this.necklace = necklace;
        this.comparator = comparator;
    }

    @Override
    public void execute() {
        if (necklace == null || comparator == null) {
            logger.warn("Неможливо відсортувати намисто: null параметри.");
            return;
        }

        if (necklace.getStones().isEmpty()) {
            logger.info("Намисто пусте. Немає чого сортувати.");
            return;
        }

        necklace.sortStones(comparator);
        logger.info("Камені у намисті відсортовано.");
    }
}