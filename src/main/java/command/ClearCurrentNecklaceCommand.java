package command;

import model.Stone;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

/**
 * Команда очищення поточного намиста
 */
public class ClearCurrentNecklaceCommand implements Command {
    private static final Logger logger = LogManager.getLogger(ClearCurrentNecklaceCommand.class);

    private final List<Stone> currentNecklaceStones;

    public ClearCurrentNecklaceCommand(List<Stone> currentNecklaceStones) {
        this.currentNecklaceStones = currentNecklaceStones;
    }

    @Override
    public void execute() {
        logger.info("Очищення поточного намиста. Видалено {} каменів.", currentNecklaceStones.size());
        currentNecklaceStones.clear();
    }
}
