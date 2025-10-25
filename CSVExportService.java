package library.management.system.service;

import library.management.system.model.Book;
import library.management.system.model.Transaction;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class CSVExportService {

    public static boolean exportTableToCSV(JTable table, String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            TableModel model = table.getModel();

            // Write headers
            for (int i = 0; i < model.getColumnCount(); i++) {
                writer.write(escapeCSV(model.getColumnName(i)));
                if (i < model.getColumnCount() - 1) {
                    writer.write(",");
                }
            }
            writer.write("\n");

            // Write data
            for (int i = 0; i < model.getRowCount(); i++) {
                for (int j = 0; j < model.getColumnCount(); j++) {
                    Object value = model.getValueAt(i, j);
                    String valueStr = value != null ? value.toString() : "";
                    writer.write(escapeCSV(valueStr));
                    if (j < model.getColumnCount() - 1) {
                        writer.write(",");
                    }
                }
                writer.write("\n");
            }

            // Add footer with export info
            writer.write("\n");
            writer.write("Exported on:," + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "\n");
            writer.write("Total Records:," + model.getRowCount() + "\n");

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean exportBooksToCSV(List<Book> books, String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            // Write headers
            writer.write("Book ID,Title,Author,Publisher,Total Copies,Available Copies,Status\n");

            // Write data
            for (Book book : books) {
                String status = book.getAvailable() > 0 ? "Available" : "Out of Stock";
                writer.write(String.format("%s,%s,%s,%s,%d,%d,%s\n",
                        book.getBookId(),
                        escapeCSV(book.getTitle()),
                        escapeCSV(book.getAuthor()),
                        escapeCSV(book.getPublisher()),
                        book.getQuantity(),
                        book.getAvailable(),
                        status
                ));
            }

            // Add footer
            writer.write("\n");
            writer.write("Total Books," + books.size() + "\n");
            writer.write("Export Date," + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "\n");

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean exportTransactionsToCSV(List<Transaction> transactions, String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            // Write headers
            writer.write("Transaction ID,Book ID,Book Title,Student ID,Student Name,Issue Date,Due Date,Return Date,Status,Fine Amount\n");

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            // Write data
            for (Transaction transaction : transactions) {
                writer.write(String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s,%.2f\n",
                        transaction.getTransactionId(),
                        transaction.getBookId(),
                        escapeCSV(transaction.getBookTitle()),
                        transaction.getStudentId(),
                        escapeCSV(transaction.getStudentName()),
                        dateFormat.format(transaction.getIssueDate()),
                        dateFormat.format(transaction.getDueDate()),
                        transaction.getReturnDate() != null ? dateFormat.format(transaction.getReturnDate()) : "",
                        transaction.getStatus(),
                        transaction.getFineAmount()
                ));
            }

            // Add footer
            long activeCount = transactions.stream().filter(t -> "Issued".equals(t.getStatus())).count();
            long overdueCount = transactions.stream().filter(t -> "Overdue".equals(t.getStatus())).count();

            writer.write("\n");
            writer.write("Total Transactions," + transactions.size() + "\n");
            writer.write("Active Issues," + activeCount + "\n");
            writer.write("Overdue Transactions," + overdueCount + "\n");
            writer.write("Export Date," + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "\n");

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean exportAnalyticsToCSV(Map<String, Integer> analyticsData,
                                               Map<String, String> bookTitles,
                                               String filePath, String reportType) {
        try (FileWriter writer = new FileWriter(filePath)) {
            // Write headers
            writer.write("Rank,Book ID,Book Title,Issue Count\n");

            // Write data
            int rank = 1;
            for (Map.Entry<String, Integer> entry : analyticsData.entrySet()) {
                String bookId = entry.getKey();
                String bookTitle = bookTitles.getOrDefault(bookId, "Unknown Book");
                int count = entry.getValue();

                writer.write(String.format("%d,%s,%s,%d\n",
                        rank++,
                        bookId,
                        escapeCSV(bookTitle),
                        count
                ));
            }

            // Add footer
            writer.write("\n");
            writer.write("Report Type," + reportType + "\n");
            writer.write("Total Books," + analyticsData.size() + "\n");
            writer.write("Export Date," + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "\n");

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Helper method to escape CSV values
     * Wraps values in quotes if they contain commas, quotes, or newlines
     */
    private static String escapeCSV(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}



