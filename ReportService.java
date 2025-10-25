package library.management.system.service;

import library.management.system.dao.BookDAO;
import library.management.system.dao.TransactionDAO;
import library.management.system.model.Book;
import library.management.system.model.Transaction;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class ReportService {
    private BookDAO bookDAO;
    private TransactionDAO transactionDAO;

    public ReportService() {
        this.bookDAO = new BookDAO();
        this.transactionDAO = new TransactionDAO();
    }

    public List<Book> getAvailableBooks() {
        List<Book> allBooks = bookDAO.getAllBooks();
        allBooks.removeIf(book -> book.getAvailable() <= 0);
        return allBooks;
    }

    public List<Book> getUnavailableBooks() {
        List<Book> allBooks = bookDAO.getAllBooks();
        allBooks.removeIf(book -> book.getAvailable() > 0);
        return allBooks;
    }

    public List<Transaction> getOverdueTransactions() {
        return transactionDAO.getOverdueTransactions();
    }

    public List<Transaction> getTransactionHistory() {
        return transactionDAO.getAllTransactions();
    }

    public Map<String, Integer> getLibraryStatistics() {
        Map<String, Integer> stats = new HashMap<>();

        List<Book> allBooks = bookDAO.getAllBooks();
        int totalBooks = allBooks.stream().mapToInt(Book::getQuantity).sum();
        int availableBooks = allBooks.stream().mapToInt(Book::getAvailable).sum();
        int issuedBooks = totalBooks - availableBooks;

        List<Transaction> transactions = transactionDAO.getAllTransactions();
        long activeTransactions = transactions.stream()
                .filter(t -> "Issued".equals(t.getStatus()))
                .count();

        long overdueTransactions = transactions.stream()
                .filter(t -> "Overdue".equals(t.getStatus()))
                .count();

        stats.put("totalBooks", totalBooks);
        stats.put("availableBooks", availableBooks);
        stats.put("issuedBooks", issuedBooks);
        stats.put("activeTransactions", (int) activeTransactions);
        stats.put("overdueTransactions", (int) overdueTransactions);

        return stats;
    }
}

