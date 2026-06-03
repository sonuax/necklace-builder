package repository;

import model.PreciousStone;
import model.SemiPreciousStone;
import model.Stone;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StoneRepositoryTest {
    private Connection keepAliveConnection;
    private String dbUrl;
    private StoneRepository stoneRepository;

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
    }

    @AfterEach
    void tearDown() {
        try (Connection conn = DriverManager.getConnection(dbUrl);
             Statement stmt = conn.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS stones");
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
    void testSaveAndLoadStones() throws Exception {
        List<Stone> stones = new ArrayList<>();
        stones.add(new SemiPreciousStone("Agate", "Gray", 2.0, 150.0, 0.4, 6, "Cabochon"));
        stones.add(new PreciousStone("Ruby", "Red", 1.5, 5000.0, 0.9, "VS1", "GIA-999", "Oval"));

        stoneRepository.saveAll(stones);

        List<Stone> loaded = stoneRepository.loadAll();
        assertEquals(2, loaded.size());
        assertEquals("Agate", loaded.get(0).getName());
        assertEquals("Ruby", loaded.get(1).getName());
        assertTrue(loaded.get(0) instanceof SemiPreciousStone);
        assertTrue(loaded.get(1) instanceof PreciousStone);
    }

    @Test
    void testSaveAndLoadEmptyStones() throws Exception {
        stoneRepository.saveAll(new ArrayList<>());
        List<Stone> loaded = stoneRepository.loadAll();
        assertTrue(loaded.isEmpty());
    }
}
