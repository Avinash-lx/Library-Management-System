package library.management.system.dao;

import library.management.system.database.DatabaseConnection;
import java.sql.*;

public class DatabaseFixer {

    public static void fixExistingData() {
        System.out.println("🔧 Starting database data fix...");

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // Fix 1: Recalculate all book availabilities based on transactions
                fixBookAvailabilities(conn);

                // Fix 2: Update transaction statuses
                fixTransactionStatuses(conn);

                conn.commit();
                System.out.println("✅ Database fix completed successfully!");

            } catch (SQLException e) {
                conn.rollback();
                System.err.println("❌ Error during database fix: " + e.getMessage());
                e.printStackTrace();
            }
        } catch (SQLException e) {
            System.err.println("❌ Error connecting to database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void fixBookAvailabilities(Connection conn) throws SQLException {
        System.out.println("📚 Fixing book availabilities...");

        // Get all books
        String getBooksSql = "SELECT book_id, quantity FROM books";
        String countIssuedSql = "SELECT COUNT(*) FROM transactions WHERE book_id = ? AND return_date IS NULL";
        String updateBookSql = "UPDATE books SET available = ? WHERE book_id = ?";

        try (PreparedStatement getBooksStmt = conn.prepareStatement(getBooksSql);
             ResultSet books = getBooksStmt.executeQuery()) {

            while (books.next()) {
                String bookId = books.getString("book_id");
                int totalQuantity = books.getInt("quantity");

                // Count currently issued copies
                try (PreparedStatement countStmt = conn.prepareStatement(countIssuedSql)) {
                    countStmt.setString(1, bookId);
                    ResultSet countRs = countStmt.executeQuery();

                    int issuedCount = 0;
                    if (countRs.next()) {
                        issuedCount = countRs.getInt(1);
                    }

                    // Calculate correct available count
                    int available = totalQuantity - issuedCount;
                    if (available < 0) {
                        available = 0; // Shouldn't happen, but just in case
                        System.err.println("⚠️  Book " + bookId + " has more issued copies than quantity!");
                    }

                    // Update the book
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateBookSql)) {
                        updateStmt.setInt(1, available);
                        updateStmt.setString(2, bookId);
                        int updated = updateStmt.executeUpdate();

                        if (updated > 0) {
                            System.out.println("✅ Fixed book " + bookId + ": " + available + "/" + totalQuantity + " available");
                        }
                    }
                }
            }
        }
    }

    private static void fixTransactionStatuses(Connection conn) throws SQLException {
        System.out.println("📋 Fixing transaction statuses...");

        // Update status for returned books
        String returnedSql = "UPDATE transactions SET status = 'Returned' WHERE return_date IS NOT NULL AND status != 'Returned'";
        try (PreparedStatement stmt = conn.prepareStatement(returnedSql)) {
            int updated = stmt.executeUpdate();
            if (updated > 0) {
                System.out.println("✅ Fixed " + updated + " returned transaction statuses");
            }
        }

        // Update status for overdue books
        String overdueSql = "UPDATE transactions SET status = 'Overdue' WHERE return_date IS NULL AND due_date < CURDATE() AND status != 'Overdue'";
        try (PreparedStatement stmt = conn.prepareStatement(overdueSql)) {
            int updated = stmt.executeUpdate();
            if (updated > 0) {
                System.out.println("✅ Fixed " + updated + " overdue transaction statuses");
            }
        }

        // Update status for active issued books
        String issuedSql = "UPDATE transactions SET status = 'Issued' WHERE return_date IS NULL AND due_date >= CURDATE() AND status != 'Issued'";
        try (PreparedStatement stmt = conn.prepareStatement(issuedSql)) {
            int updated = stmt.executeUpdate();
            if (updated > 0) {
                System.out.println("✅ Fixed " + updated + " issued transaction statuses");
            }
        }
    }
}

