package controller;

import dto.NecklaceSummary;
import model.Necklace;
import model.NecklaceBase;
import model.SemiPreciousStone;
import model.Stone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.DatabaseConnector;
import repository.NecklaceRepository;
import repository.StoneRepository;
import service.NecklaceService;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NecklaceControllerTest {
    private NecklaceController necklaceController;

    @BeforeEach
    void setUp() {
        System.setProperty("isTesting", "true");
        String dbUrl = DatabaseConnector.getDbUrl();
        StoneRepository stoneRepository = new StoneRepository(dbUrl);
        NecklaceRepository necklaceRepository = new NecklaceRepository(dbUrl);
        NecklaceService necklaceService = new NecklaceService(necklaceRepository, stoneRepository);
        necklaceController = new NecklaceController(necklaceService);
    }

    @Test
    void testControllerOperations() {
        List<Stone> database = new ArrayList<>();
        List<Stone> currentStones = new ArrayList<>();
        Stone stone = new SemiPreciousStone("Quartz", "Rose", 5.0, 50.0, 0.7, 6);
        database.add(stone);

        necklaceController.addStoneToNecklace(stone, currentStones, database);
        assertEquals(1, currentStones.size());

        NecklaceBase base = new NecklaceBase("Gold", 10.0, 1000.0);
        NecklaceSummary summary = necklaceController.getNecklaceSummary(currentStones, base, "MyNecklace", 30.0);
        assertEquals("MyNecklace", summary.getName());
        assertEquals("Gold", summary.getBaseMaterial());
        assertEquals(10.0, summary.getBaseWeight());
        assertEquals(5.0, summary.getTotalWeight());
        assertEquals(1250.0, summary.getTotalPrice());
        assertEquals(1, summary.getStoneCount());

        necklaceController.sortNecklace(currentStones, (a, b) -> a.getName().compareTo(b.getName()));
        
        List<Necklace> allNecklaces = new ArrayList<>();
        necklaceController.saveCurrentNecklace(currentStones, base, allNecklaces, database, 30.0);
        assertEquals(1, allNecklaces.size());
        
        necklaceController.removeStoneFromNecklace(stone, currentStones, database);
        assertTrue(currentStones.isEmpty());
    }
}
