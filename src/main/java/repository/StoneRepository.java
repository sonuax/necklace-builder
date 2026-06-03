package repository;

import model.PreciousStone;
import model.SemiPreciousStone;
import model.Stone;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StoneRepository {
    private static final Logger logger = LogManager.getLogger(StoneRepository.class);
    private final String dbUrl;

    public StoneRepository(String dbUrl) {
        this.dbUrl = dbUrl;
    }

    public void saveAll(List<Stone> stoneDatabase) throws SQLException {
        DatabaseConfig.initDatabase(dbUrl);
        String deleteSql = "DELETE FROM stones";
        String insertSql = "INSERT INTO stones(id, type, name, color, weight, price_per_carat, transparency, clarity, certificate_id, cut, decorative_grade) " +
                "VALUES(?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection conn = DriverManager.getConnection(dbUrl);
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
        }
    }

    public ArrayList<Stone> loadAll() throws SQLException {
        DatabaseConfig.initDatabase(dbUrl);
        ArrayList<Stone> stones = new ArrayList<>();
        String sql = "SELECT * FROM stones";

        try (Connection conn = DriverManager.getConnection(dbUrl);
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
        }
        return stones;
    }
}
