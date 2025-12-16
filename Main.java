import javax.swing.SwingUtilities;

import db.DBConnection;
import db.SchemaMigration;
import swingView.AppTheme;
import swingView.MainAuthFrame;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class Main {
    public static void main(String[] args) {
        System.out.println(">>> APP VERSION: 2025-12-16-v2 <<<");
        
        try {
            Class.forName("org.postgresql.Driver");
            System.out.println("✔ PostgreSQL Driver FOUND !");
        } catch (Exception e) {
            System.out.println("❌ PostgreSQL Driver NOT FOUND !");
            e.printStackTrace();
            
        }

        // Apply modern theme before creating any UI components
        AppTheme.apply();

        SchemaMigration.ensureTaskTimestamps();
        
        // DEBUG: Print all task due times on startup
        debugPrintTasks();

        SwingUtilities.invokeLater(MainAuthFrame::new);
    }
    
    private static void debugPrintTasks() {
        System.out.println("\n=== STARTUP: Current Task Due Times ===");
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Print database info
            ResultSet dbInfo = stmt.executeQuery("SELECT current_database(), current_user, inet_server_addr(), inet_server_port()");
            if (dbInfo.next()) {
                System.out.println("Connected to: " + dbInfo.getString(1) + " as " + dbInfo.getString(2) + 
                    " @ " + dbInfo.getString(3) + ":" + dbInfo.getInt(4));
            }
            dbInfo.close();
            
            // Print tasks
            ResultSet rs = stmt.executeQuery("SELECT task_id, title, due_time FROM task ORDER BY task_id");
            while (rs.next()) {
                System.out.println("  Task " + rs.getInt("task_id") + ": " + 
                    rs.getString("title") + " -> " + rs.getTimestamp("due_time"));
            }
            rs.close();
        } catch (Exception e) {
            System.err.println("DEBUG query failed: " + e.getMessage());
        }
        System.out.println("========================================\n");
    }
}