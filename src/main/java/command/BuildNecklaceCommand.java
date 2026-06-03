package command;

import model.Necklace;
import model.Stone;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BuildNecklaceCommand implements Command {
    private static final Logger logger = LogManager.getLogger(BuildNecklaceCommand.class);
    private final Necklace necklace;
    private final Stone stoneToAdd;

    public BuildNecklaceCommand(Necklace necklace, Stone stoneToAdd) {
        this.necklace = necklace;
        this.stoneToAdd = stoneToAdd;
    }

    @Override
    public void execute() {
        if (necklace != null && stoneToAdd != null) {
            necklace.getStones().add(stoneToAdd);
            logger.info("Додано камінь ID: " + stoneToAdd.getId() + " до намиста ID: " + necklace.getId());
        } else {
            logger.warn("Спроба додати null камінь до намиста.");
        }
    }
}
