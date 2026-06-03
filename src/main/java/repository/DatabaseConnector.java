package repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnector {
    private static Connection keepAliveConnection = null;

    // Якщо ми в режимі тестування, використовуємо спільну in-memory базу
    // (використання ?cache=shared обов'язкове для SQLite, щоб таблиці не зникали між різними з'єднаннями)
    public static String getDbUrl() {
        if (System.getProperty("isTesting") != null) {
            if (keepAliveConnection == null) {
                try {
                    keepAliveConnection = DriverManager.getConnection("jdbc:sqlite:file::memory:?cache=shared");
                } catch (SQLException e) {
                    // ignore
                }
            }
            return "jdbc:sqlite:file::memory:?cache=shared";
        }
        return "jdbc:sqlite:jewelry.db";
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(getDbUrl());
    }
}
