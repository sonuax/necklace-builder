package service;

import dto.NecklaceSummary;
import dto.StoneRequest;
import model.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.DatabaseConfig;
import repository.DatabaseConnector;
import repository.NecklaceRepository;
import repository.StoneRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NecklaceServiceTest {
    private Connection keepAliveConnection;
    private String dbUrl;
    private StoneRepository stoneRepository;
    private NecklaceRepository necklaceRepository;
    private NecklaceService necklaceService;

    @BeforeEach
    void setUp() {
        System.setProperty("isTesting", "true");
        dbUrl = DatabaseConnector.getDbUrl();
        try {
            keepAliveConnection = DriverManager.getConnection(dbUrl);
        } catch (Exception e) {
            // ignore
        }
        
        DatabaseConfig.initDatabase(dbUrl);
        stoneRepository = new StoneRepository(dbUrl);
        necklaceRepository = new NecklaceRepository(dbUrl);
        necklaceService = new NecklaceService(necklaceRepository, stoneRepository);
    }

    @AfterEach
    void tearDown() {
        try (Connection conn = DriverManager.getConnection(dbUrl);
             Statement stmt = conn.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS stones");
            stmt.execute("DROP TABLE IF EXISTS necklace_stone_data");
            stmt.execute("DROP TABLE IF EXISTS necklace_stones");
            stmt.execute("DROP TABLE IF EXISTS necklaces");
        } catch (Exception e) {
            // ignore
        }
        if (keepAliveConnection != null) {
            try {
                keepAliveConnection.close();
            } catch (Exception e) {
                // ignore
            }
        }
    }

    @Test
    void testAddStoneFromRequest() {
        List<Stone> database = new ArrayList<>();
        
        // 1. Precious
        StoneRequest preciousReq = new StoneRequest("Diamond", "White", 2.0, 3000.0, 1.0, true);
        preciousReq.setClarity("VVS1");
        preciousReq.setCertificateId("GIA-1");
        preciousReq.setCut("Round");
        
        Stone stone1 = necklaceService.addStone(preciousReq, database);
        assertEquals(1, database.size());
        assertTrue(stone1 instanceof PreciousStone);
        assertEquals("Diamond", stone1.getName());

        // 2. Semi-precious
        StoneRequest semiReq = new StoneRequest("Quartz", "Rose", 5.0, 50.0, 0.7, false);
        semiReq.setDecorativeGrade(6);
        semiReq.setCut("Cabochon");
        
        Stone stone2 = necklaceService.addStone(semiReq, database);
        assertEquals(2, database.size());
        assertTrue(stone2 instanceof SemiPreciousStone);
        assertEquals("Quartz", stone2.getName());
    }

    @Test
    void testAddDirectStone() {
        List<Stone> database = new ArrayList<>();
        Stone stone = new SemiPreciousStone("Quartz", "Rose", 5.0, 50.0, 0.7, 6);
        necklaceService.addStone(stone, database);
        assertEquals(1, database.size());
        assertEquals("Quartz", database.get(0).getName());
    }

    @Test
    void testDeleteStone() {
        List<Stone> database = new ArrayList<>();
        Stone stone = new SemiPreciousStone("Quartz", "Rose", 5.0, 50.0, 0.7, 6);
        database.add(stone);
        
        boolean deleted = necklaceService.deleteStone(stone, database);
        assertTrue(deleted);
        assertTrue(database.isEmpty());
        
        boolean deleteNonExistent = necklaceService.deleteStone(stone, database);
        assertFalse(deleteNonExistent);
    }

    @Test
    void testFilterStones() {
        List<Stone> database = new ArrayList<>();
        database.add(new SemiPreciousStone("S1", "Red", 1.0, 10.0, 0.2, 3));
        database.add(new SemiPreciousStone("S2", "Blue", 2.0, 20.0, 0.8, 4));
        database.add(new SemiPreciousStone("S3", "Green", 3.0, 30.0, 0.5, 5));

        List<Stone> filtered = necklaceService.filterStones(database, 0.4, 0.9);
        assertEquals(2, filtered.size());
    }

    @Test
    void testSortStones() {
        List<Stone> database = new ArrayList<>();
        database.add(new SemiPreciousStone("C", "Red", 1.0, 10.0, 0.2, 3));
        database.add(new SemiPreciousStone("A", "Blue", 2.0, 20.0, 0.8, 4));
        database.add(new SemiPreciousStone("B", "Green", 3.0, 30.0, 0.5, 5));

        necklaceService.sortStones(database, (a, b) -> a.getName().compareTo(b.getName()));
        assertEquals("A", database.get(0).getName());
        assertEquals("B", database.get(1).getName());
        assertEquals("C", database.get(2).getName());
    }

    @Test
    void testAddAndRemoveFromNecklace() {
        List<Stone> database = new ArrayList<>();
        List<Stone> currentStones = new ArrayList<>();
        Stone stone = new SemiPreciousStone("Quartz", "Rose", 5.0, 50.0, 0.7, 6);
        database.add(stone);

        necklaceService.addStoneToNecklace(stone, currentStones, database);
        assertEquals(1, currentStones.size());
        assertEquals(stone, currentStones.get(0));

        necklaceService.removeStoneFromNecklace(stone, currentStones, database);
        assertTrue(currentStones.isEmpty());
    }

    @Test
    void testGetNecklaceSummary() {
        List<Stone> currentStones = new ArrayList<>();
        currentStones.add(new SemiPreciousStone("Quartz", "Rose", 5.0, 50.0, 0.7, 6));
        NecklaceBase base = new NecklaceBase("Gold", 10.0, 1000.0);

        NecklaceSummary summary = necklaceService.getNecklaceSummary(currentStones, base, "TestNecklace", 30.0);
        assertEquals("TestNecklace", summary.getName());
        assertEquals(1250.0, summary.getTotalPrice());
        assertEquals(1, summary.getStoneCount());
    }

    @Test
    void testSaveAndLoadHistory() throws SQLException {
        List<Stone> database = new ArrayList<>();
        List<Stone> currentStones = new ArrayList<>();
        Stone stone = new SemiPreciousStone("Quartz", "Rose", 5.0, 50.0, 0.7, 6);
        currentStones.add(stone);
        database.add(stone);

        List<Necklace> allNecklaces = new ArrayList<>();
        necklaceService.saveCurrentNecklace(currentStones, new NecklaceBase("Gold", 10.0, 1000.0), allNecklaces, database, 30.0);
        assertEquals(1, allNecklaces.size());
        assertTrue(currentStones.isEmpty());

        // Test DB roundtrip
        necklaceService.saveAllStones(database);
        necklaceService.saveAllNecklaces(allNecklaces);

        List<Stone> loadedStones = necklaceService.loadAllStones();
        List<Necklace> loadedNecklaces = necklaceService.loadAllNecklaces();

        assertTrue(loadedStones.isEmpty());
        assertEquals(1, loadedNecklaces.size());
    }
}
