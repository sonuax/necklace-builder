package repository;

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

public class NecklaceRepository {
    private static final Logger logger = LogManager.getLogger(NecklaceRepository.class);
    private final String dbUrl;

    public NecklaceRepository(String dbUrl) {
        this.dbUrl = dbUrl;
    }

    public void saveAll(List<Necklace> allNecklaces) throws SQLException {
        DatabaseConfig.initDatabase(dbUrl);

        try (Connection conn = DriverManager.getConnection(dbUrl);
             Statement stmt = conn.createStatement()) {

            stmt.execute("DELETE FROM necklace_stone_data");
            stmt.execute("DELETE FROM necklace_stones");
            stmt.execute("DELETE FROM necklaces");

            String insNecklace = "INSERT INTO necklaces(id, name, base_material, base_weight, base_price, distance_percent) VALUES(?,?,?,?,?,?)";
            String insStoneData = "INSERT INTO necklace_stone_data(necklace_id, stone_order, type, name, color, weight, price_per_carat, transparency, clarity, certificate_id, cut, decorative_grade, is_custom) " +
                    "VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)";

            try (PreparedStatement pstmtNecklace = conn.prepareStatement(insNecklace);
                 PreparedStatement pstmtStone = conn.prepareStatement(insStoneData)) {

                for (Necklace n : allNecklaces) {
                    pstmtNecklace.setInt(1, n.getId());
                    pstmtNecklace.setString(2, n.getName());
                    pstmtNecklace.setString(3, n.getBase().getMaterial());
                    pstmtNecklace.setDouble(4, n.getBase().getWeight());
                    pstmtNecklace.setDouble(5, n.getBase().getPrice());
                    pstmtNecklace.setDouble(6, n.getDistancePercent());
                    pstmtNecklace.executeUpdate();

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
        }
    }

    public List<Necklace> loadAll() throws SQLException {
        DatabaseConfig.initDatabase(dbUrl);
        List<Necklace> necklaces = new ArrayList<>();
        String sqlNecklaces = "SELECT * FROM necklaces";
        String sqlStoneData = "SELECT * FROM necklace_stone_data WHERE necklace_id = ? ORDER BY stone_order ASC";

        try (Connection conn = DriverManager.getConnection(dbUrl);
             Statement stmt = conn.createStatement();
             ResultSet rsNecklaces = stmt.executeQuery(sqlNecklaces);
             PreparedStatement pstmtStones = conn.prepareStatement(sqlStoneData)) {

            while (rsNecklaces.next()) {
                int id = rsNecklaces.getInt("id");
                String material = rsNecklaces.getString("base_material");
                double weight = rsNecklaces.getDouble("base_weight");
                double price = rsNecklaces.getDouble("base_price");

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
        }
        return necklaces;
    }
}
