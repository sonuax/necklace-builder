package controller;

import dto.NecklaceSummary;
import model.Necklace;
import model.NecklaceBase;
import model.Stone;
import service.NecklaceService;

import java.util.Comparator;
import java.util.List;

public class NecklaceController {
    private final NecklaceService necklaceService;

    public NecklaceController(NecklaceService necklaceService) {
        this.necklaceService = necklaceService;
    }

    public void addStoneToNecklace(Stone stone, List<Stone> currentStones, List<Stone> database) {
        necklaceService.addStoneToNecklace(stone, currentStones, database);
    }

    public void removeStoneFromNecklace(Stone stone, List<Stone> currentStones, List<Stone> database) {
        necklaceService.removeStoneFromNecklace(stone, currentStones, database);
    }

    public void sortNecklace(List<Stone> stones, Comparator<Stone> comparator) {
        necklaceService.sortStones(stones, comparator);
    }

    public NecklaceSummary getNecklaceSummary(List<Stone> currentStones, NecklaceBase currentBase, String name, double distancePercent) {
        return necklaceService.getNecklaceSummary(currentStones, currentBase, name, distancePercent);
    }

    public void saveCurrentNecklace(List<Stone> currentStones, NecklaceBase currentBase, List<Necklace> allNecklaces, List<Stone> stoneDatabase, double distancePercent) {
        necklaceService.saveCurrentNecklace(currentStones, currentBase, allNecklaces, stoneDatabase, distancePercent);
    }
}
