package command;

import model.Stone;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.List;

public class DeleteStoneCommand implements Command {
    private static final Logger logger = LogManager.getLogger(DeleteStoneCommand.class);
    private final List<Stone> stoneDatabase;
    private final Stone stoneToDelete;

    public DeleteStoneCommand(List<Stone> stoneDatabase, Stone stoneToDelete) {
        this.stoneDatabase = stoneDatabase;
        this.stoneToDelete = stoneToDelete;
    }

    @Override
    public void execute() {
        if (stoneDatabase != null && stoneToDelete != null) {
            boolean removed = stoneDatabase.remove(stoneToDelete);
            if (removed) {
                logger.info("Видалено камінь ID: " + stoneToDelete.getId() + " (" + stoneToDelete.getName() + ")");
            } else {
                logger.warn("Камінь " + stoneToDelete.getId() + " не знайдено в базі під час видалення.");
            }
        }
    }
}