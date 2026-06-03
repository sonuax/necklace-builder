package command;

import model.Necklace;
import model.NecklaceBase;
import model.PreciousStone;
import model.SemiPreciousStone;
import model.Stone;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DataSerializer {
    private static final Logger logger = LogManager.getLogger(DataSerializer.class);
    public static String URL = repository.DatabaseConnector.getDbUrl();

    // ініціалізація таблиць
    public static void initDatabase() {
        try (Connection conn = DriverManager.getConnection(URL);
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

            // Таблиця намист із повною інформацією
            String createNecklacesTable = "CREATE TABLE IF NOT EXISTS necklaces (" +
                    "id INTEGER PRIMARY KEY," +
                    "name TEXT," +
                    "base_material TEXT NOT NULL," +
                    "base_weight REAL NOT NULL," +
                    "base_price REAL NOT NULL," +
                    "distance_percent REAL NOT NULL DEFAULT 30.0" +
                    ");";
            stmt.execute(createNecklacesTable);

            // Додавання колонки name та distance_percent, якщо їх ще немає (міграція старої БД)
            try {
                stmt.execute("ALTER TABLE necklaces ADD COLUMN name TEXT");
            } catch (SQLException ignored) { /* колонка вже існує */ }
            try {
                stmt.execute("ALTER TABLE necklaces ADD COLUMN distance_percent REAL NOT NULL DEFAULT 30.0");
            } catch (SQLException ignored) { /* колонка вже існує */ }

            // Нова таблиця: зберігає повні дані каменів для кожного намиста (не посилання)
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

            // Стара таблиця зв'язків для зворотної сумісності
            String createNecklaceStonesTable = "CREATE TABLE IF NOT EXISTS necklace_stones (" +
                    "necklace_id INTEGER," +
                    "stone_id INTEGER," +
                    "FOREIGN KEY (necklace_id) REFERENCES necklaces(id) ON DELETE CASCADE," +
                    "FOREIGN KEY (stone_id) REFERENCES stones(id) ON DELETE CASCADE" +
                    ");";
            stmt.execute(createNecklaceStonesTable);

        } catch (SQLException e) {
            logger.error("Error initializing database: " + e.getMessage());
        }
    }

    public static void saveStoneDatabase(ArrayList<Stone> stoneDatabase) {
        initDatabase();
        String deleteSql = "DELETE FROM stones";
        String insertSql = "INSERT INTO stones(id, type, name, color, weight, price_per_carat, transparency, clarity, certificate_id, cut, decorative_grade) " +
                "VALUES(?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement();
             PreparedStatement pstmt = conn.prepareStatement(insertSql)) {

            stmt.execute(deleteSql);

            for (Stone s : stoneDatabase) {
                pstmt.setInt(1, s.getId());
                pstmt.setString(3, s.getName());
                pstmt.setString(4, s.getColor());
                pstmt.setDouble(5, s.getWeight());
                pstmt.setDouble(6, s.getPricePerCarat());
                pstmt.setDouble(7, s.getTransparency());

                if (s instanceof PreciousStone) {
                    PreciousStone ps = (PreciousStone) s;
                    pstmt.setString(2, "PRECIOUS");
                    pstmt.setString(8, ps.getClarity());
                    pstmt.setString(9, ps.getCertificateId());
                    pstmt.setString(10, ps.getCut());
                    pstmt.setNull(11, Types.INTEGER);
                } else if (s instanceof SemiPreciousStone) {
                    SemiPreciousStone sps = (SemiPreciousStone) s;
                    pstmt.setString(2, "SEMI_PRECIOUS");
                    pstmt.setNull(8, Types.VARCHAR);
                    pstmt.setNull(9, Types.VARCHAR);
                    pstmt.setString(10, sps.getCut());
                    pstmt.setInt(11, sps.getDecorativeGrade());
                }
                pstmt.executeUpdate();
            }
            System.out.println("! Базу каменів успішно збережено в БД.");
        } catch (SQLException e) {
            logger.error("Error saving stone database: " + e.getMessage());
            System.out.println("! Помилка збереження каменів: " + e.getMessage());
        }
    }

    public static void saveNecklaceHistory(List<Necklace> allNecklaces) {
        initDatabase();

        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement()) {

            // Очищення попередніх даних
            stmt.execute("DELETE FROM necklace_stone_data");
            stmt.execute("DELETE FROM necklace_stones");
            stmt.execute("DELETE FROM necklaces");

            String insNecklace = "INSERT INTO necklaces(id, name, base_material, base_weight, base_price, distance_percent) VALUES(?,?,?,?,?,?)";
            String insStoneData = "INSERT INTO necklace_stone_data(necklace_id, stone_order, type, name, color, weight, price_per_carat, transparency, clarity, certificate_id, cut, decorative_grade, is_custom) " +
                    "VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)";

            try (PreparedStatement pstmtNecklace = conn.prepareStatement(insNecklace);
                 PreparedStatement pstmtStone = conn.prepareStatement(insStoneData)) {

                for (Necklace n : allNecklaces) {
                    // Зберігання намиста з усіма полями
                    pstmtNecklace.setInt(1, n.getId());
                    pstmtNecklace.setString(2, n.getName());
                    pstmtNecklace.setString(3, n.getBase().getMaterial());
                    pstmtNecklace.setDouble(4, n.getBase().getWeight());
                    pstmtNecklace.setDouble(5, n.getBase().getPrice());
                    pstmtNecklace.setDouble(6, n.getDistancePercent());
                    pstmtNecklace.executeUpdate();

                    // Зберігання повних даних кожного каменя прямо в таблицю (не посилання)
                    int order = 0;
                    for (Stone s : n.getStones()) {
                        pstmtStone.setInt(1, n.getId());
                        pstmtStone.setInt(2, order++);

                        pstmtStone.setString(4, s.getName());
                        pstmtStone.setString(5, s.getColor());
                        pstmtStone.setDouble(6, s.getWeight());
                        pstmtStone.setDouble(7, s.getPricePerCarat());
                        pstmtStone.setDouble(8, s.getTransparency());
                        pstmtStone.setInt(13, s.isCustom() ? 1 : 0);

                        if (s instanceof PreciousStone) {
                            PreciousStone ps = (PreciousStone) s;
                            pstmtStone.setString(3, "PRECIOUS");
                            pstmtStone.setString(9, ps.getClarity());
                            pstmtStone.setString(10, ps.getCertificateId());
                            pstmtStone.setString(11, ps.getCut());
                            pstmtStone.setNull(12, Types.INTEGER);
                        } else if (s instanceof SemiPreciousStone) {
                            SemiPreciousStone sps = (SemiPreciousStone) s;
                            pstmtStone.setString(3, "SEMI_PRECIOUS");
                            pstmtStone.setNull(9, Types.VARCHAR);
                            pstmtStone.setNull(10, Types.VARCHAR);
                            pstmtStone.setString(11, sps.getCut());
                            pstmtStone.setInt(12, sps.getDecorativeGrade());
                        }
                        pstmtStone.executeUpdate();
                    }
                }
            }
            System.out.println("! Історію намист успішно збережено в БД.");
        } catch (SQLException e) {
            logger.error("Error saving necklace history: " + e.getMessage());
            System.out.println("! Помилка збереження історії намист: " + e.getMessage());
        }
    }

    public static ArrayList<Stone> loadStoneDatabase() {
        initDatabase();
        ArrayList<Stone> stones = new ArrayList<>();
        String sql = "SELECT * FROM stones";

        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String type = rs.getString("type");
                String name = rs.getString("name");
                String color = rs.getString("color");
                double weight = rs.getDouble("weight");
                double price = rs.getDouble("price_per_carat");
                double trans = rs.getDouble("transparency");

                Stone stone;
                if ("PRECIOUS".equals(type)) {
                    String clarity = rs.getString("clarity");
                    String cert = rs.getString("certificate_id");
                    String cut = rs.getString("cut");
                    stone = new PreciousStone(name, color, weight, price, trans, clarity, cert, cut);
                } else {
                    int grade = rs.getInt("decorative_grade");
                    String cut = rs.getString("cut");
                    if (cut == null) cut = "Cabochon";
                    stone = new SemiPreciousStone(name, color, weight, price, trans, grade, cut);
                }
                stone.setId(id);
                Stone.setNextId(id);
                stones.add(stone);
            }
            if (stones.isEmpty()) {
                System.out.println("Створюється нова пуста база каменів.");
            } else {
                System.out.println("! Базу каменів успішно завантажено з БД.");
            }
        } catch (SQLException e) {
            logger.error("Error loading stone database: " + e.getMessage());
            System.out.println("! Помилка завантаження каменів: " + e.getMessage());
        }
        return stones;
    }

    public static List<Necklace> loadNecklaceHistory() {
        initDatabase();
        List<Necklace> necklaces = new ArrayList<>();
        String sqlNecklaces = "SELECT * FROM necklaces";
        // Завантаження каменів з повної таблиці даних (відсортовані за порядком)
        String sqlStoneData = "SELECT * FROM necklace_stone_data WHERE necklace_id = ? ORDER BY stone_order ASC";

        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement();
             ResultSet rsNecklaces = stmt.executeQuery(sqlNecklaces);
             PreparedStatement pstmtStones = conn.prepareStatement(sqlStoneData)) {

            while (rsNecklaces.next()) {
                int id = rsNecklaces.getInt("id");
                String material = rsNecklaces.getString("base_material");
                double weight = rsNecklaces.getDouble("base_weight");
                double price = rsNecklaces.getDouble("base_price");

                // Завантаження нових полів з fallback значеннями
                String necklaceName = null;
                double distancePercent = 30.0;
                try {
                    necklaceName = rsNecklaces.getString("name");
                } catch (SQLException ignored) {}
                try {
                    distancePercent = rsNecklaces.getDouble("distance_percent");
                    if (rsNecklaces.wasNull()) distancePercent = 30.0;
                } catch (SQLException ignored) {}

                NecklaceBase base = new NecklaceBase(material, weight, price);
                ArrayList<Stone> necklaceStones = new ArrayList<>();

                // Завантаження каменів з таблиці necklace_stone_data (повні дані)
                pstmtStones.setInt(1, id);
                try (ResultSet rsStones = pstmtStones.executeQuery()) {
                    while (rsStones.next()) {
                        String type = rsStones.getString("type");
                        String sName = rsStones.getString("name");
                        String color = rsStones.getString("color");
                        double sWeight = rsStones.getDouble("weight");
                        double sPrice = rsStones.getDouble("price_per_carat");
                        double sTrans = rsStones.getDouble("transparency");
                        boolean isCustom = rsStones.getInt("is_custom") == 1;

                        Stone stone;
                        if ("PRECIOUS".equals(type)) {
                            String clarity = rsStones.getString("clarity");
                            String cert = rsStones.getString("certificate_id");
                            String cut = rsStones.getString("cut");
                            stone = new PreciousStone(sName, color, sWeight, sPrice, sTrans, clarity, cert, cut);
                        } else {
                            int grade = rsStones.getInt("decorative_grade");
                            String cut = rsStones.getString("cut");
                            if (cut == null) cut = "Cabochon";
                            stone = new SemiPreciousStone(sName, color, sWeight, sPrice, sTrans, grade, cut);
                        }
                        stone.setCustom(isCustom);
                        necklaceStones.add(stone);
                    }
                }

                Necklace n = new Necklace(necklaceStones, base);
                n.setId(id);
                Necklace.setNextNecklaceId(id);
                n.setName(necklaceName);
                n.setDistancePercent(distancePercent);
                necklaces.add(n);
            }
            if (necklaces.isEmpty()) {
                System.out.println("Створюється нова пуста історія намист.");
            } else {
                System.out.println("! Історію намист успішно завантажено з БД.");
            }
        } catch (SQLException e) {
            logger.error("Error loading necklace history: " + e.getMessage());
            System.out.println("! Помилка завантаження історії намист: " + e.getMessage());
        }
        return necklaces;
    }
}