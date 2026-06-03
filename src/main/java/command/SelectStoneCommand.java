package command;

import model.Stone;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

/**
 * Команда вибору/зняття вибору каменя для намиста.
 * Якщо камінь вже в намисті — видаляє, інакше — додає.
 */
public class SelectStoneCommand implements Command {
    private static final Logger logger = LogManager.getLogger(SelectStoneCommand.class);

    private final List<Stone> currentNecklaceStones;
    private final Stone stone;

    public SelectStoneCommand(List<Stone> currentNecklaceStones, Stone stone) {
        this.currentNecklaceStones = currentNecklaceStones;
        this.stone = stone;
    }

    @Override
    public void execute() {
        if (currentNecklaceStones.contains(stone)) {
            currentNecklaceStones.remove(stone);
            logger.info("Камінь '{}' (ID: {}) видалено з намиста.", stone.getName(), stone.getId());
        } else {
            currentNecklaceStones.add(stone);
            logger.info("Камінь '{}' (ID: {}) додано до намиста.", stone.getName(), stone.getId());
        }
    }
}
