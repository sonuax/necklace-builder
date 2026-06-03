package repository;

import model.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NecklaceRepositoryTest {
    private Connection keepAliveConnection;
    private String dbUrl;
    private NecklaceRepository necklaceRepository;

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
        necklaceRepository = new NecklaceRepository(dbUrl);
    }

    @AfterEach
    void tearDown() {
        try (Connection conn = DriverManager.getConnection(dbUrl);
             Statement stmt = conn.createStatement()) {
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
    void testSaveAndLoadNecklaceHistory() throws Exception {
        List<Necklace> history = new ArrayList<>();
        ArrayList<Stone> stones = new ArrayList<>();
        stones.add(new SemiPreciousStone("Quartz", "White", 2.0, 100.0, 0.8, 5, "Brilliant"));
        stones.add(new PreciousStone("Emerald", "Green", 1.2, 4000.0, 0.95, "VVS2", "GIA-888", "EmeraldCut"));
        
        Necklace n = new Necklace(stones, new NecklaceBase("Gold", 12.0, 1200.0));
        n.setName("MyLuxNecklace");
        n.setDistancePercent(35.0);
        history.add(n);

        necklaceRepository.saveAll(history);

        List<Necklace> loaded = necklaceRepository.loadAll();
        assertEquals(1, loaded.size());
        assertEquals("MyLuxNecklace", loaded.get(0).getName());
        assertEquals(35.0, loaded.get(0).getDistancePercent());
        assertEquals(2, loaded.get(0).getStones().size());
        assertEquals("Gold", loaded.get(0).getBase().getMaterial());
        
        assertTrue(loaded.get(0).getStones().get(0) instanceof SemiPreciousStone);
        assertTrue(loaded.get(0).getStones().get(1) instanceof PreciousStone);
    }

    @Test
    void testSaveAndLoadEmptyNecklaceHistory() throws Exception {
        necklaceRepository.saveAll(new ArrayList<>());
        List<Necklace> loaded = necklaceRepository.loadAll();
        assertTrue(loaded.isEmpty());
    }
}
