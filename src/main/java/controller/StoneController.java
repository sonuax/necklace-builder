package controller;

import dto.StoneRequest;
import model.Stone;
import service.NecklaceService;

import java.util.Comparator;
import java.util.List;

public class StoneController {
    private final NecklaceService necklaceService;

    public StoneController(NecklaceService necklaceService) {
        this.necklaceService = necklaceService;
    }

    public Stone addStone(StoneRequest request, List<Stone> database) {
        return necklaceService.addStone(request, database);
    }

    public Stone addStone(Stone stone, List<Stone> database) {
        return necklaceService.addStone(stone, database);
    }

    public boolean deleteStone(Stone stone, List<Stone> database) {
        return necklaceService.deleteStone(stone, database);
    }

    public void sortDatabase(List<Stone> database, Comparator<Stone> comparator) {
        necklaceService.sortStones(database, comparator);
    }

    public List<Stone> filterDatabase(List<Stone> database, double minTrans, double maxTrans) {
        return necklaceService.filterStones(database, minTrans, maxTrans);
    }
}
