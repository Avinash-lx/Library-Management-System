package library.management.system.dao;

import library.management.system.database.DatabaseConnection;
import library.management.system.model.Book;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class
BookDAO {

    // REMOVED: The ensureDataConsistency() method from getAllBooks() to avoid circular dependency

    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books ORDER BY book_id";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Book book = extractBookFromResultSet(rs);
                books.add(book);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching books: " + e.getMessage());
            e.printStackTrace();
        }
        return books;
    }

    public Book getBookById(String bookId) {
        String sql = "SELECT * FROM books WHERE book_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, bookId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractBookFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching book: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public boolean addBook(Book book) {
        String sql = "INSERT INTO books (book_id, title, author, publisher, quantity, available) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, book.getBookId());
            pstmt.setString(2, book.getTitle());
            pstmt.setString(3, book.getAuthor());
            pstmt.setString(4, book.getPublisher());
            pstmt.setInt(5, book.getQuantity());
            pstmt.setInt(6, book.getQuantity()); // Initially available = quantity

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Added new book: " + book.getBookId() + " - " + book.getTitle());
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error adding book: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateBook(Book book) {
        String sql = "UPDATE books SET title = ?, author = ?, publisher = ?, quantity = ?, available = ? WHERE book_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, book.getTitle());
            pstmt.setString(2, book.getAuthor());
            pstmt.setString(3, book.getPublisher());
            pstmt.setInt(4, book.getQuantity());
            pstmt.setInt(5, book.getAvailable());
            pstmt.setString(6, book.getBookId());

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Updated book: " + book.getBookId());
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error updating book: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteBook(String bookId) {
        // First check if book has any active transactions
        String checkSql = "SELECT COUNT(*) FROM transactions WHERE book_id = ? AND return_date IS NULL";
        String deleteSql = "DELETE FROM books WHERE book_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql);
             PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {

            checkStmt.setString(1, bookId);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next() && rs.getInt(1) > 0) {
                System.err.println("❌ Cannot delete book " + bookId + ": There are active transactions");
                return false;
            }

            deleteStmt.setString(1, bookId);
            int rowsAffected = deleteStmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Deleted book: " + bookId);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error deleting book: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public List<Book> searchBooks(String searchText) {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ? OR publisher LIKE ? ORDER BY book_id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + searchText + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Book book = extractBookFromResultSet(rs);
                books.add(book);
            }
        } catch (SQLException e) {
            System.err.println("Error searching books: " + e.getMessage());
            e.printStackTrace();
        }
        return books;
    }

    // FIXED: Proper availability update with transaction safety
    public boolean updateBookAvailability(String bookId, int change) {
        String sql = "UPDATE books SET available = available + ? WHERE book_id = ? AND available + ? >= 0";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, change);
            pstmt.setString(2, bookId);
            pstmt.setInt(3, change);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Updated availability for book " + bookId + " by " + change);
                return true;
            } else {
                System.err.println("❌ Failed to update availability for book " + bookId);
                return false;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error updating book availability: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean isBookAvailable(String bookId) {
        String sql = "SELECT available FROM books WHERE book_id = ? AND available > 0";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, bookId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.err.println("Error checking book availability: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Helper method to extract book from result set
    private Book extractBookFromResultSet(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setBookId(rs.getString("book_id"));
        book.setTitle(rs.getString("title"));
        book.setAuthor(rs.getString("author"));
        book.setPublisher(rs.getString("publisher"));
        book.setQuantity(rs.getInt("quantity"));
        book.setAvailable(rs.getInt("available"));
        book.setCreatedAt(rs.getString("created_at"));
        book.setUpdatedAt(rs.getString("updated_at"));
        return book;
    }

    // NEW: Force recalculate availability for a specific book
    public boolean recalculateAvailability(String bookId) {
        String countSql = "SELECT COUNT(*) FROM transactions WHERE book_id = ? AND return_date IS NULL";
        String updateSql = "UPDATE books SET available = quantity - ? WHERE book_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement countStmt = conn.prepareStatement(countSql);
             PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {

            countStmt.setString(1, bookId);
            ResultSet rs = countStmt.executeQuery();

            int issuedCount = 0;
            if (rs.next()) {
                issuedCount = rs.getInt(1);
            }

            updateStmt.setInt(1, issuedCount);
            updateStmt.setString(2, bookId);

            int rowsAffected = updateStmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Recalculated availability for book " + bookId + ": " + issuedCount + " issued copies");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error recalculating availability: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
}

