package command;

import model.Necklace;
import model.NecklaceBase;
import model.PreciousStone;
import model.SemiPreciousStone;
import model.Stone;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DataSerializerTest {

    private Connection keepAliveConnection;

    @BeforeEach
    void setUp() {
        System.setProperty("isTesting", "true");
        DataSerializer.URL = repository.DatabaseConnector.getDbUrl();
        try {
            keepAliveConnection = java.sql.DriverManager.getConnection(DataSerializer.URL);
        } catch (Exception e) {
            // ignore
        }
        DataSerializer.initDatabase();
    }

    @AfterEach
    void tearDown() {
        try (Connection conn = java.sql.DriverManager.getConnection(DataSerializer.URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS stones");
            stmt.execute("DROP TABLE IF EXISTS necklaces");
            stmt.execute("DROP TABLE IF EXISTS necklace_stones");
            stmt.execute("DROP TABLE IF EXISTS necklace_stone_data");
        } catch (Exception e) {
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
    void testSaveAndLoadStoneDatabase() {
        ArrayList<Stone> stones = new ArrayList<>();
        stones.add(new SemiPreciousStone("TestStone1", "Red", 1.0, 10.0, 0.5, 5, "Oval"));
        stones.add(new PreciousStone("TestDiamond", "White", 2.0, 2000.0, 0.99, "VVS1", "GIA-123", "Brilliant"));

        DataSerializer.saveStoneDatabase(stones);

        ArrayList<Stone> loadedStones = DataSerializer.loadStoneDatabase();

        assertEquals(2, loadedStones.size());
        assertEquals("TestStone1", loadedStones.get(0).getName());
        assertEquals("TestDiamond", loadedStones.get(1).getName());
        assertTrue(loadedStones.get(0) instanceof SemiPreciousStone);
        assertTrue(loadedStones.get(1) instanceof PreciousStone);
        PreciousStone loadedDiamond = (PreciousStone) loadedStones.get(1);
        assertEquals("VVS1", loadedDiamond.getClarity());
        assertEquals("GIA-123", loadedDiamond.getCertificateId());
        assertEquals("Brilliant", loadedDiamond.getCut());
    }

    @Test
    void testSaveAndLoadNecklaceHistory() {
        ArrayList<Necklace> history = new ArrayList<>();
        ArrayList<Stone> nStones = new ArrayList<>();
        nStones.add(new SemiPreciousStone("TestStone", "Red", 1.0, 10.0, 0.5, 5));
        nStones.add(new PreciousStone("TestDiamond", "White", 1.5, 3000.0, 0.98, "VS2", "GIA-456", "Oval"));
        
        Necklace n = new Necklace(nStones, new NecklaceBase("Silver", 10.0, 500.0));
        n.setName("TestNecklace");
        history.add(n);

        DataSerializer.saveNecklaceHistory(history);

        List<Necklace> loadedHistory = DataSerializer.loadNecklaceHistory();

        assertEquals(1, loadedHistory.size());
        assertEquals("TestNecklace", loadedHistory.get(0).getName());
        assertEquals("Silver", loadedHistory.get(0).getBase().getMaterial());
        assertEquals(2, loadedHistory.get(0).getStones().size());
        assertEquals("TestStone", loadedHistory.get(0).getStones().get(0).getName());
        assertEquals("TestDiamond", loadedHistory.get(0).getStones().get(1).getName());
        assertTrue(loadedHistory.get(0).getStones().get(1) instanceof PreciousStone);
    }

    @Test
    void testSaveAndLoadEmptyStoneDatabase() {
        ArrayList<Stone> emptyList = new ArrayList<>();
        DataSerializer.saveStoneDatabase(emptyList);
        ArrayList<Stone> loaded = DataSerializer.loadStoneDatabase();
        assertTrue(loaded.isEmpty());
    }

    @Test
    void testSaveAndLoadEmptyNecklaceHistory() {
        ArrayList<Necklace> emptyList = new ArrayList<>();
        DataSerializer.saveNecklaceHistory(emptyList);
        List<Necklace> loaded = DataSerializer.loadNecklaceHistory();
        assertTrue(loaded.isEmpty());
    }

    @Test
    void testNecklaceHistoryWithCustomStonesAndFallbackCut() {
        ArrayList<Necklace> history = new ArrayList<>();
        ArrayList<Stone> nStones = new ArrayList<>();
        SemiPreciousStone sps = new SemiPreciousStone("TestStone", "Red", 1.0, 10.0, 0.5, 5, null);
        sps.setCustom(true);
        nStones.add(sps);
        
        Necklace n = new Necklace(nStones, new NecklaceBase("Gold", 8.0, 1000.0));
        n.setName("CustomNecklace");
        n.setDistancePercent(45.0);
        history.add(n);

        DataSerializer.saveNecklaceHistory(history);

        List<Necklace> loaded = DataSerializer.loadNecklaceHistory();
        assertEquals(1, loaded.size());
        assertEquals("CustomNecklace", loaded.get(0).getName());
        assertEquals(45.0, loaded.get(0).getDistancePercent());
        assertEquals(1, loaded.get(0).getStones().size());
        
        SemiPreciousStone loadedSps = (SemiPreciousStone) loaded.get(0).getStones().get(0);
        assertTrue(loadedSps.isCustom());
        assertEquals("Cabochon", loadedSps.getCut());
    }

    @Test
    void testSqlExceptions() {

        DataSerializer.URL = "jdbc:sqlite:/nonexistent_dir/file.db";

        assertDoesNotThrow(() -> DataSerializer.initDatabase());
        assertDoesNotThrow(() -> DataSerializer.saveStoneDatabase(new ArrayList<>()));
        assertDoesNotThrow(() -> DataSerializer.saveNecklaceHistory(new ArrayList<>()));
        
        ArrayList<Stone> loadedStones = assertDoesNotThrow(() -> DataSerializer.loadStoneDatabase());
        assertTrue(loadedStones.isEmpty());

        List<Necklace> loadedHistory = assertDoesNotThrow(() -> DataSerializer.loadNecklaceHistory());
        assertTrue(loadedHistory.isEmpty());
    }
}

