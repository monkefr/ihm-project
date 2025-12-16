package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:postgresql://localhost:5432/ihm_project";
    private static final String USER = "postgres";
    private static final String PASSWORD = "bndk";

    public static Connection getConnection() throws SQLException {
        try {
            // Explicitly load PostgreSQL driver
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new SQLException("PostgreSQL Driver not found!");
        }

        // Debug: print connection details (includes sensitive information)
        printDebugInfo();

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static void printDebugInfo() {
        // Parse URL to extract host and database
        String host = "";
        String port = "";
        String dbName = "";
        try {
            // Expected format: jdbc:postgresql://host:port/dbname
            String withoutPrefix = URL.replace("jdbc:postgresql://", "");
            String[] hostPortAndDb = withoutPrefix.split("/", 2);
            String hostPort = hostPortAndDb.length > 0 ? hostPortAndDb[0] : "";
            dbName = hostPortAndDb.length > 1 ? hostPortAndDb[1] : "";
            String[] hp = hostPort.split(":", 2);
            host = hp.length > 0 ? hp[0] : "";
            port = hp.length > 1 ? hp[1] : "";
        } catch (Exception ignored) {}

        System.out.println("=== DB Connection Debug ===");
        System.out.println("Driver: org.postgresql.Driver");
        System.out.println("Host: " + host);
        System.out.println("Port: " + port);
        System.out.println("Database: " + dbName);
        System.out.println("User: " + USER);
        System.out.println("Password: " + PASSWORD);
        System.out.println("JDBC URL: " + URL);
        System.out.println("===========================");
    }
}
