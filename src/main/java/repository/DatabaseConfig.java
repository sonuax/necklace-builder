package repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConfig {
    private static final Logger logger = LogManager.getLogger(DatabaseConfig.class);
    private static boolean initialized = false;

    public static void initDatabase(String url) {
        if (initialized && System.getProperty("isTesting") == null) return;
        
        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement()) {

            String createStonesTable = "CREATE TABLE IF NOT EXISTS stones (" +
                    "id INTEGER PRIMARY KEY," +
                    "type TEXT NOT NULL," +
                    "name TEXT NOT NULL," +
                    "color TEXT NOT NULL," +
                    "weight REAL NOT NULL," +
                    "price_per_carat REAL NOT NULL," +
                    "transparency REAL NOT NULL," +
                    "clarity TEXT," +
                    "certificate_id TEXT," +
                    "cut TEXT," +
                    "decorative_grade INTEGER" +
                    ");";
            stmt.execute(createStonesTable);

            String createNecklacesTable = "CREATE TABLE IF NOT EXISTS necklaces (" +
                    "id INTEGER PRIMARY KEY," +
                    "name TEXT," +
                    "base_material TEXT NOT NULL," +
                    "base_weight REAL NOT NULL," +
                    "base_price REAL NOT NULL," +
                    "distance_percent REAL NOT NULL DEFAULT 30.0" +
                    ");";
            stmt.execute(createNecklacesTable);

            try {
                stmt.execute("ALTER TABLE necklaces ADD COLUMN name TEXT");
            } catch (SQLException ignored) {}
            try {
                stmt.execute("ALTER TABLE necklaces ADD COLUMN distance_percent REAL NOT NULL DEFAULT 30.0");
            } catch (SQLException ignored) {}

            String createNecklaceStoneDataTable = "CREATE TABLE IF NOT EXISTS necklace_stone_data (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "necklace_id INTEGER NOT NULL," +
                    "stone_order INTEGER NOT NULL," +
                    "type TEXT NOT NULL," +
                    "name TEXT NOT NULL," +
                    "color TEXT NOT NULL," +
                    "weight REAL NOT NULL," +
                    "price_per_carat REAL NOT NULL," +
                    "transparency REAL NOT NULL," +
                    "clarity TEXT," +
                    "certificate_id TEXT," +
                    "cut TEXT," +
                    "decorative_grade INTEGER," +
                    "is_custom INTEGER NOT NULL DEFAULT 0," +
                    "FOREIGN KEY (necklace_id) REFERENCES necklaces(id) ON DELETE CASCADE" +
                    ");";
            stmt.execute(createNecklaceStoneDataTable);

            String createNecklaceStonesTable = "CREATE TABLE IF NOT EXISTS necklace_stones (" +
                    "necklace_id INTEGER," +
                    "stone_id INTEGER," +
                    "FOREIGN KEY (necklace_id) REFERENCES necklaces(id) ON DELETE CASCADE," +
                    "FOREIGN KEY (stone_id) REFERENCES stones(id) ON DELETE CASCADE" +
                    ");";
            stmt.execute(createNecklaceStonesTable);

            initialized = true;
        } catch (SQLException e) {
            logger.error("Error initializing database: " + e.getMessage());
        }
    }
}
