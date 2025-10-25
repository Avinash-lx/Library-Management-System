package library.management.system;

import library.management.system.LoginScreen;
import library.management.system.dao.DatabaseFixer;
import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        // Set modern look and feel
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // Use default look and feel
        }

        // Run database initialization in the background
        initializeApplication();
    }

    private static void initializeApplication() {
        System.out.println("🚀 Starting Library Management System...");

        // Create and show splash screen
        SplashScreen splashScreen = new SplashScreen();
        splashScreen.setVisible(true);

        // Run database initialization in background thread
        new Thread(() -> {
            boolean databaseReady = initializeDatabase();

            // Close splash screen and open login regardless of database status
            SwingUtilities.invokeLater(() -> {
                splashScreen.dispose();

                if (databaseReady) {
                    System.out.println("✅ Application initialized successfully!");
                } else {
                    System.out.println("⚠️ Application started with database warnings");
                }

                // Always show login screen
                new LoginScreen().setVisible(true);
            });
        }).start();
    }

    private static boolean initializeDatabase() {
        System.out.println("🔧 Initializing database...");

        try {
            // Test basic database connection first
            if (!library.management.system.database.DatabaseConnection.testConnection()) {
                System.err.println("❌ Database connection failed");
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(null,
                            "Cannot connect to database.\n" +
                                    "Please check:\n" +
                                    "• MySQL server is running\n" +
                                    "• Database configuration is correct\n" +
                                    "• Network connection is available\n\n" +
                                    "Application will start in limited mode.",
                            "Database Connection Error",
                            JOptionPane.ERROR_MESSAGE);
                });
                return false;
            }

            System.out.println("✅ Database connection successful");

            // Run database fixer to ensure data consistency
            System.out.println("🔧 Checking and fixing data consistency...");
            DatabaseFixer.fixExistingData();

            System.out.println("✅ Database initialization completed successfully");
            return true;

        } catch (Exception e) {
            System.err.println("❌ Database initialization error: " + e.getMessage());
            e.printStackTrace();

            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(null,
                        "Database initialization completed with warnings.\n" +
                                "Some features may not work properly.\n\n" +
                                "Error: " + e.getMessage() + "\n\n" +
                                "You can try using the 'Fix Data' button in Books section later.",
                        "Database Warning",
                        JOptionPane.WARNING_MESSAGE);
            });
            return false;
        }
    }

    // Splash screen for initialization
    private static class SplashScreen extends JDialog {
        public SplashScreen() {
            setUndecorated(true);
            setSize(400, 200);
            setLocationRelativeTo(null);
            setModal(false);

            JPanel panel = new JPanel(new BorderLayout());
            panel.setBorder(BorderFactory.createLineBorder(new Color(0, 120, 215), 2));
            panel.setBackground(Color.WHITE);

            // Title
            JLabel titleLabel = new JLabel("Library Management System", JLabel.CENTER);
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
            titleLabel.setForeground(new Color(0, 120, 215));
            titleLabel.setBorder(BorderFactory.createEmptyBorder(30, 10, 10, 10));

            // Message
            JLabel messageLabel = new JLabel("Initializing application...", JLabel.CENTER);
            messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            messageLabel.setForeground(Color.DARK_GRAY);
            messageLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            // Progress bar
            JProgressBar progressBar = new JProgressBar();
            progressBar.setIndeterminate(true);
            progressBar.setBorder(BorderFactory.createEmptyBorder(10, 20, 30, 20));

            panel.add(titleLabel, BorderLayout.NORTH);
            panel.add(messageLabel, BorderLayout.CENTER);
            panel.add(progressBar, BorderLayout.SOUTH);

            add(panel);
        }
    }
}



