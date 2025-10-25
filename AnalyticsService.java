package library.management.system.service;

import library.management.system.dao.BookDAO;
import library.management.system.dao.TransactionDAO;
import library.management.system.model.Book;
import library.management.system.model.Transaction;

import java.util.*;
import java.util.stream.Collectors;

public class AnalyticsService {
    private BookDAO bookDAO;
    private TransactionDAO transactionDAO;

    public AnalyticsService() {
        this.bookDAO = new BookDAO();
        this.transactionDAO = new TransactionDAO();
    }

    // Get overall book usage statistics
    public Map<String, Integer> getOverallBookUsage() {
        Map<String, Integer> bookUsage = new HashMap<>();

        List<Transaction> allTransactions = transactionDAO.getAllTransactions();

        // Count transactions per book
        for (Transaction transaction : allTransactions) {
            String bookId = transaction.getBookId();
            bookUsage.put(bookId, bookUsage.getOrDefault(bookId, 0) + 1);
        }

        // Sort by usage count (descending)
        return sortByValueDescending(bookUsage);
    }

    // Get monthly book usage statistics
    public Map<String, Map<String, Integer>> getMonthlyBookUsage() {
        Map<String, Map<String, Integer>> monthlyUsage = new LinkedHashMap<>();

        List<Transaction> allTransactions = transactionDAO.getAllTransactions();

        for (Transaction transaction : allTransactions) {
            Date issueDate = transaction.getIssueDate();
            Calendar cal = Calendar.getInstance();
            cal.setTime(issueDate);

            String monthYear = String.format("%d-%02d",
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH) + 1
            );

            String bookId = transaction.getBookId();

            // Initialize month if not exists
            monthlyUsage.putIfAbsent(monthYear, new HashMap<>());

            // Count for this book in this month
            Map<String, Integer> monthData = monthlyUsage.get(monthYear);
            monthData.put(bookId, monthData.getOrDefault(bookId, 0) + 1);
        }

        // Sort each month's data
        for (Map.Entry<String, Map<String, Integer>> entry : monthlyUsage.entrySet()) {
            monthlyUsage.put(entry.getKey(), sortByValueDescending(entry.getValue()));
        }

        return monthlyUsage;
    }

    // Get current month usage
    public Map<String, Integer> getCurrentMonthUsage() {
        Map<String, Integer> currentMonthUsage = new HashMap<>();

        Calendar cal = Calendar.getInstance();
        int currentYear = cal.get(Calendar.YEAR);
        int currentMonth = cal.get(Calendar.MONTH) + 1;
        String currentMonthKey = String.format("%d-%02d", currentYear, currentMonth);

        Map<String, Map<String, Integer>> monthlyUsage = getMonthlyBookUsage();

        if (monthlyUsage.containsKey(currentMonthKey)) {
            currentMonthUsage = monthlyUsage.get(currentMonthKey);
        }

        return currentMonthUsage;
    }

    // Get book titles for display
    public Map<String, String> getBookTitles() {
        Map<String, String> bookTitles = new HashMap<>();
        List<Book> allBooks = bookDAO.getAllBooks();

        for (Book book : allBooks) {
            bookTitles.put(book.getBookId(), book.getTitle());
        }

        return bookTitles;
    }

    // Get top N trending books
    public List<Map.Entry<String, Integer>> getTopTrendingBooks(int limit) {
        Map<String, Integer> overallUsage = getOverallBookUsage();

        return overallUsage.entrySet().stream()
                .limit(limit)
                .collect(Collectors.toList());
    }

    // FIXED: Changed from private to public
    public Map<String, Integer> sortByValueDescending(Map<String, Integer> map) {
        List<Map.Entry<String, Integer>> list = new ArrayList<>(map.entrySet());
        list.sort((o1, o2) -> o2.getValue().compareTo(o1.getValue()));

        Map<String, Integer> sortedMap = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : list) {
            sortedMap.put(entry.getKey(), entry.getValue());
        }
        return sortedMap;
    }

    // Get usage statistics for the last 6 months
    public Map<String, Map<String, Integer>> getLastSixMonthsUsage() {
        Map<String, Map<String, Integer>> lastSixMonths = new LinkedHashMap<>();
        Calendar cal = Calendar.getInstance();

        for (int i = 5; i >= 0; i--) {
            cal.setTime(new Date());
            cal.add(Calendar.MONTH, -i);
            int year = cal.get(Calendar.YEAR);
            int month = cal.get(Calendar.MONTH) + 1;
            String monthKey = String.format("%d-%02d", year, month);

            // Get or create month data
            Map<String, Integer> monthData = new HashMap<>();

            // Filter transactions for this month
            List<Transaction> allTransactions = transactionDAO.getAllTransactions();
            for (Transaction transaction : allTransactions) {
                Date issueDate = transaction.getIssueDate();
                Calendar transactionCal = Calendar.getInstance();
                transactionCal.setTime(issueDate);

                int transactionYear = transactionCal.get(Calendar.YEAR);
                int transactionMonth = transactionCal.get(Calendar.MONTH) + 1;

                if (transactionYear == year && transactionMonth == month) {
                    String bookId = transaction.getBookId();
                    monthData.put(bookId, monthData.getOrDefault(bookId, 0) + 1);
                }
            }

            lastSixMonths.put(monthKey, sortByValueDescending(monthData));
        }

        return lastSixMonths;
    }

    // Get summary of last 6 months (total counts per book)
    public Map<String, Integer> getLastSixMonthsSummary() {
        Map<String, Map<String, Integer>> lastSixMonths = getLastSixMonthsUsage();
        Map<String, Integer> summary = new HashMap<>();

        for (Map<String, Integer> monthData : lastSixMonths.values()) {
            for (Map.Entry<String, Integer> entry : monthData.entrySet()) {
                String bookId = entry.getKey();
                summary.put(bookId, summary.getOrDefault(bookId, 0) + entry.getValue());
            }
        }

        return sortByValueDescending(summary);
    }
}
