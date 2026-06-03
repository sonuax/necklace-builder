package command;

import model.Stone;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.List;

public class AddStoneCommand implements Command {
    private static final Logger logger = LogManager.getLogger(AddStoneCommand.class);
    private final List<Stone> stoneDatabase;
    private final Stone stoneToAdd;

    public AddStoneCommand(List<Stone> stoneDatabase, Stone stoneToAdd) {
        this.stoneDatabase = stoneDatabase;
        this.stoneToAdd = stoneToAdd;
    }

    @Override
    public void execute() {
        if (stoneToAdd != null && stoneDatabase != null) {
            stoneDatabase.add(stoneToAdd);
            logger.info("Створено новий камінь: " + stoneToAdd.getName() + " (ID: " + stoneToAdd.getId() + ")");
        } else {
            logger.warn("Спроба додати null камінь до бази.");
        }
    }
}