package command;

import model.Necklace;
import model.NecklaceBase;
import model.Stone;
import service.NecklaceService;

import java.util.List;

/**
 * Команда збереження поточного намиста в історію.
 * команда, що передає виконання NecklaceService.
 */
public class SaveCurrentNecklaceCommand implements Command {
    private final NecklaceService necklaceService;
    
    private final List<Stone> currentNecklaceStones;
    private final NecklaceBase currentBase;
    private final List<Necklace> allNecklaces;
    private final List<Stone> stoneDatabase;
    private final double distancePercent;

    public SaveCurrentNecklaceCommand(NecklaceService necklaceService,
                                      List<Stone> currentNecklaceStones,
                                      NecklaceBase currentBase,
                                      List<Necklace> allNecklaces,
                                      List<Stone> stoneDatabase,
                                      double distancePercent) {
        this.necklaceService = necklaceService;
        this.currentNecklaceStones = currentNecklaceStones;
        this.currentBase = currentBase;
        this.allNecklaces = allNecklaces;
        this.stoneDatabase = stoneDatabase;
        this.distancePercent = distancePercent;
    }

    @Override
    public void execute() {
        necklaceService.saveCurrentNecklace(
            currentNecklaceStones, 
            currentBase, 
            allNecklaces, 
            stoneDatabase, 
            distancePercent
        );
    }
}
