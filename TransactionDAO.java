package library.management.system.dao;

import library.management.system.database.DatabaseConnection;
import library.management.system.model.Transaction;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public List<Transaction> getAllTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT t.*, b.title as book_title, s.name as student_name " +
                "FROM transactions t " +
                "JOIN books b ON t.book_id = b.book_id " +
                "JOIN students s ON t.student_id = s.student_id " +
                "ORDER BY t.issue_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Transaction transaction = extractTransactionFromResultSet(rs);
                transactions.add(transaction);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching transactions: " + e.getMessage());
            e.printStackTrace();
        }
        return transactions;
    }

    // FIXED: Proper book issuing with transaction safety
    public boolean issueBook(Transaction transaction) {
        String checkAvailabilitySql = "SELECT available FROM books WHERE book_id = ? AND available > 0";
        String insertTransactionSql = "INSERT INTO transactions (transaction_id, book_id, student_id, issue_date, due_date, status) VALUES (?, ?, ?, ?, ?, ?)";
        String updateBookSql = "UPDATE books SET available = available - 1 WHERE book_id = ? AND available > 0";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // 1. Check if book is available
                PreparedStatement checkStmt = conn.prepareStatement(checkAvailabilitySql);
                checkStmt.setString(1, transaction.getBookId());
                ResultSet rs = checkStmt.executeQuery();

                if (!rs.next()) {
                    conn.rollback();
                    System.err.println("❌ Book not available for issuing: " + transaction.getBookId());
                    return false;
                }

                // 2. Insert transaction record
                PreparedStatement insertStmt = conn.prepareStatement(insertTransactionSql);
                insertStmt.setString(1, transaction.getTransactionId());
                insertStmt.setString(2, transaction.getBookId());
                insertStmt.setString(3, transaction.getStudentId());
                insertStmt.setDate(4, transaction.getIssueDate());
                insertStmt.setDate(5, transaction.getDueDate());
                insertStmt.setString(6, "Issued");

                int transactionRows = insertStmt.executeUpdate();
                if (transactionRows == 0) {
                    conn.rollback();
                    System.err.println("❌ Failed to create transaction record");
                    return false;
                }

                // 3. Update book availability
                PreparedStatement updateStmt = conn.prepareStatement(updateBookSql);
                updateStmt.setString(1, transaction.getBookId());
                int bookRows = updateStmt.executeUpdate();

                if (bookRows == 0) {
                    conn.rollback();
                    System.err.println("❌ Failed to update book availability");
                    return false;
                }

                conn.commit();
                System.out.println("✅ Book issued successfully! Transaction: " + transaction.getTransactionId());
                return true;

            } catch (SQLException e) {
                conn.rollback();
                System.err.println("❌ Error in issueBook transaction: " + e.getMessage());
                e.printStackTrace();
                return false;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error establishing connection: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // FIXED: Proper book returning with transaction safety
    public boolean returnBook(String transactionId) {
        String getTransactionSql = "SELECT book_id FROM transactions WHERE transaction_id = ? AND return_date IS NULL";
        String updateTransactionSql = "UPDATE transactions SET return_date = CURDATE(), status = 'Returned' WHERE transaction_id = ? AND return_date IS NULL";
        String updateBookSql = "UPDATE books SET available = available + 1 WHERE book_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // 1. Get transaction details
                PreparedStatement getStmt = conn.prepareStatement(getTransactionSql);
                getStmt.setString(1, transactionId);
                ResultSet rs = getStmt.executeQuery();

                if (!rs.next()) {
                    conn.rollback();
                    System.err.println("❌ Transaction not found or already returned: " + transactionId);
                    return false;
                }

                String bookId = rs.getString("book_id");

                // 2. Update transaction as returned
                PreparedStatement updateTransStmt = conn.prepareStatement(updateTransactionSql);
                updateTransStmt.setString(1, transactionId);
                int transRows = updateTransStmt.executeUpdate();

                if (transRows == 0) {
                    conn.rollback();
                    System.err.println("❌ Failed to update transaction");
                    return false;
                }

                // 3. Update book availability
                PreparedStatement updateBookStmt = conn.prepareStatement(updateBookSql);
                updateBookStmt.setString(1, bookId);
                int bookRows = updateBookStmt.executeUpdate();

                if (bookRows == 0) {
                    conn.rollback();
                    System.err.println("❌ Failed to update book availability");
                    return false;
                }

                conn.commit();
                System.out.println("✅ Book returned successfully! Transaction: " + transactionId);
                return true;

            } catch (SQLException e) {
                conn.rollback();
                System.err.println("❌ Error in returnBook transaction: " + e.getMessage());
                e.printStackTrace();
                return false;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error establishing connection: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public List<Transaction> getOverdueTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT t.*, b.title as book_title, s.name as student_name " +
                "FROM transactions t " +
                "JOIN books b ON t.book_id = b.book_id " +
                "JOIN students s ON t.student_id = s.student_id " +
                "WHERE t.due_date < CURDATE() AND t.return_date IS NULL " +
                "ORDER BY t.due_date";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Transaction transaction = extractTransactionFromResultSet(rs);
                transaction.setStatus("Overdue");
                transactions.add(transaction);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching overdue transactions: " + e.getMessage());
            e.printStackTrace();
        }
        return transactions;
    }

    public List<Transaction> getTransactionsByStudent(String studentId) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT t.*, b.title as book_title, s.name as student_name " +
                "FROM transactions t " +
                "JOIN books b ON t.book_id = b.book_id " +
                "JOIN students s ON t.student_id = s.student_id " +
                "WHERE t.student_id = ? " +
                "ORDER BY t.issue_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Transaction transaction = extractTransactionFromResultSet(rs);
                transactions.add(transaction);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching student transactions: " + e.getMessage());
            e.printStackTrace();
        }
        return transactions;
    }

    public boolean hasOverdueBooks(String studentId) {
        String sql = "SELECT COUNT(*) FROM transactions WHERE student_id = ? AND due_date < CURDATE() AND return_date IS NULL";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking overdue books: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Helper method to extract transaction from result set
    private Transaction extractTransactionFromResultSet(ResultSet rs) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setTransactionId(rs.getString("transaction_id"));
        transaction.setBookId(rs.getString("book_id"));
        transaction.setStudentId(rs.getString("student_id"));
        transaction.setIssueDate(rs.getDate("issue_date"));
        transaction.setDueDate(rs.getDate("due_date"));
        transaction.setReturnDate(rs.getDate("return_date"));
        transaction.setStatus(rs.getString("status"));
        transaction.setFineAmount(rs.getDouble("fine_amount"));
        transaction.setCreatedAt(rs.getString("created_at"));
        transaction.setBookTitle(rs.getString("book_title"));
        transaction.setStudentName(rs.getString("student_name"));
        return transaction;
    }

    // NEW: Method to get count of currently issued books
    public int getIssuedBookCount(String bookId) {
        String sql = "SELECT COUNT(*) FROM transactions WHERE book_id = ? AND return_date IS NULL";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, bookId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting issued books: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }
}
