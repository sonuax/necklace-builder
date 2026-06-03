package controller;

import dto.StoneRequest;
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

class StoneControllerTest {
    private StoneController stoneController;

    @BeforeEach
    void setUp() {
        System.setProperty("isTesting", "true");
        String dbUrl = DatabaseConnector.getDbUrl();
        StoneRepository stoneRepository = new StoneRepository(dbUrl);
        NecklaceRepository necklaceRepository = new NecklaceRepository(dbUrl);
        NecklaceService necklaceService = new NecklaceService(necklaceRepository, stoneRepository);
        stoneController = new StoneController(necklaceService);
    }

    @Test
    void testControllerOperations() {
        List<Stone> database = new ArrayList<>();
        StoneRequest request = new StoneRequest("Agate", "Gray", 2.0, 100.0, 0.5, false);
        request.setCut("Cabochon");
        request.setDecorativeGrade(5);
        
        Stone stone = stoneController.addStone(request, database);
        assertEquals(1, database.size());
        assertEquals("Agate", stone.getName());

        Stone directStone = new SemiPreciousStone("Quartz", "Rose", 5.0, 50.0, 0.7, 6);
        stoneController.addStone(directStone, database);
        assertEquals(2, database.size());

        List<Stone> filtered = stoneController.filterDatabase(database, 0.6, 0.8);
        assertEquals(1, filtered.size());

        stoneController.sortDatabase(database, (a, b) -> Double.compare(a.getWeight(), b.getWeight()));
        assertEquals("Agate", database.get(0).getName()); // 2.0 weight
        
        boolean deleted = stoneController.deleteStone(directStone, database);
        assertTrue(deleted);
        assertEquals(1, database.size());
    }
}
