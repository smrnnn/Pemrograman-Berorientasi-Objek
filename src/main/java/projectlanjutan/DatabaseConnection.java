package projectlanjutan;

import java.sql.*;

public class DatabaseConnection {
    private static final String URL = "jdbc:postgresql://localhost:5432/db_pemesanan";
    private static final String USER = "postgres"; 
    private static final String PASSWORD = "misaamane"; 

    public static Connection getConnection() throws SQLException {
        try { // driver databse nya betul
            Class.forName("org.postgresql.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) { // kalo drivernya ga tersambung
            throw new SQLException("PostgreSQL Driver tidak ditemukan!", e);
        }
    }
}