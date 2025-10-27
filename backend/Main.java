package backend;

import ui.SplashScreen;
import backend.db.DBConnection;
import javax.swing.*;

/**
 * Main entry point for RENTAMOTO Bike Rental Management System
 * 
 * @author RENTAMOTO Team
 * @version 1.0
 */
public class Main {

    public static void main(String[] args) {
        // Test database connection first
        System.out.println("===========================================");
        System.out.println("  RENTAMOTO - Bike Rental Management");
        System.out.println("===========================================");
        System.out.println("Starting application...\n");

        if (!DBConnection.testConnection()) {
            System.err.println("\n⚠️  WARNING: Database connection failed!");
            System.err.println("Please check the following:");
            System.err.println("1. MySQL server is running");
            System.err.println("2. Database 'rentamoto' exists (run database.sql)");
            System.err.println("3. Database credentials in DBConnection.java are correct");
            System.err.println("\nThe application will still launch, but database operations will fail.\n");

            // Show error dialog
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(null,
                        "⚠️ Database Connection Failed!\n\n" +
                                "Please ensure:\n" +
                                "• MySQL server is running\n" +
                                "• Database 'rentamoto' exists\n" +
                                "• Run the database.sql file to create tables\n" +
                                "• Check credentials in DBConnection.java\n\n" +
                                "The application will launch, but may not work properly.",
                        "Database Warning",
                        JOptionPane.WARNING_MESSAGE);
            });
        } else {
            System.out.println("Database connection test successful!\n");
        }

        // Set look and feel
        try {
            // Use system look and feel for better native appearance
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            // Alternatively, use Nimbus for a modern cross-platform look
            // for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
            // if ("Nimbus".equals(info.getName())) {
            // UIManager.setLookAndFeel(info.getClassName());
            // break;
            // }
            // }
        } catch (Exception e) {
            System.err.println("Could not set Look and Feel: " + e.getMessage());
            // Continue with default look and feel
        }

        // Launch the splash screen first
        SwingUtilities.invokeLater(() -> {
            SplashScreen splash = new SplashScreen();
            splash.setVisible(true);
            System.out.println("✅ Application launched successfully!");
            System.out.println("\nDefault Login Credentials:");
            System.out.println("  Admin  - Username: admin, Password: admin123");
            System.out.println("  User   - Username: john_doe, Password: pass123");
            System.out.println("===========================================\n");
        });
    }
}
