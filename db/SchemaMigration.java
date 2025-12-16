package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Simple bootstrap migration to make sure task.due_time/created_at store full timestamps
 * instead of being truncated to the UNIX epoch (1970-01-01).
 */
public final class SchemaMigration {
    private SchemaMigration() {
    }

    public static void ensureTaskTimestamps() {
        try (Connection conn = DBConnection.getConnection()) {
            upgradeColumnIfNeeded(conn, "due_time", true);
            upgradeColumnIfNeeded(conn, "created_at", true);
        } catch (SQLException ex) {
            System.err.println("[SchemaMigration] Skipped column upgrade: " + ex.getMessage());
        }
    }

    private static void upgradeColumnIfNeeded(Connection conn, String columnName, boolean defaultToNow) throws SQLException {
        String columnType = getColumnType(conn, columnName);
        System.out.println("[SchemaMigration] Column " + columnName + " has type: " + columnType);
        
        if (columnType == null) {
            return; // column missing; nothing we can do
        }

        if (columnType.toLowerCase().equals("time without time zone") || columnType.toLowerCase().equals("time")) {
            System.out.println("[SchemaMigration] Upgrading task." + columnName + " from TIME to TIMESTAMP...");
            String alterSql = "ALTER TABLE task ALTER COLUMN " + columnName +
                " TYPE timestamp without time zone USING (" +
                "CASE WHEN " + columnName + " IS NULL THEN NULL ELSE (CURRENT_DATE + " + columnName + "::time) END)";
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(alterSql);
            }

            if (defaultToNow) {
                String updateSql = "UPDATE task SET " + columnName + " = NOW() WHERE " + columnName + " < '2000-01-01'";
                System.out.println("[SchemaMigration] Running: " + updateSql);
                try (Statement stmt = conn.createStatement()) {
                    int rows = stmt.executeUpdate(updateSql);
                    System.out.println("[SchemaMigration] Updated " + rows + " rows");
                }
            }

            System.out.println("[SchemaMigration] Column task." + columnName + " is now TIMESTAMP");
        }
    }

    private static String getColumnType(Connection conn, String columnName) throws SQLException {
        String sql = "SELECT data_type FROM information_schema.columns WHERE table_name = 'task' AND column_name = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, columnName);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("data_type");
                }
            }
        }
        return null;
    }
}
