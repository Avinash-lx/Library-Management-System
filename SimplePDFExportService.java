package library.management.system.service;

import library.management.system.model.Book;
import library.management.system.model.Transaction;

import javax.swing.*;
import java.awt.*;
import java.awt.print.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class SimplePDFExportService {

    public static boolean exportBooksToPDF(JTable booksTable, String filePath) {
        try {
            PrinterJob job = PrinterJob.getPrinterJob();
            BookTablePrintable printable = new BookTablePrintable(booksTable, "Available Books Report");
            job.setPrintable(printable);

            // Show print dialog - user can choose "Microsoft Print to PDF" or similar
            if (job.printDialog()) {
                job.print();
                return true;
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean exportTransactionsToPDF(JTable transactionsTable, String title, String filePath) {
        try {
            PrinterJob job = PrinterJob.getPrinterJob();
            TransactionTablePrintable printable = new TransactionTablePrintable(transactionsTable, title);
            job.setPrintable(printable);

            // Show print dialog - user can choose "Microsoft Print to PDF" or similar
            if (job.printDialog()) {
                job.print();
                return true;
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean exportAnalyticsToPDF(Map<String, Integer> analyticsData, Map<String, String> bookTitles,
                                               String title, String filePath) {
        try {
            PrinterJob job = PrinterJob.getPrinterJob();
            AnalyticsReportPrintable printable = new AnalyticsReportPrintable(analyticsData, bookTitles, title);
            job.setPrintable(printable);

            // Show print dialog - user can choose "Microsoft Print to PDF" or similar
            if (job.printDialog()) {
                job.print();
                return true;
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}

class BookTablePrintable implements Printable {
    private JTable table;
    private String title;

    public BookTablePrintable(JTable table, String title) {
        this.table = table;
        this.title = title;
    }

    @Override
    public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) {
        if (pageIndex > 0) {
            return NO_SUCH_PAGE;
        }

        Graphics2D g2d = (Graphics2D) graphics;
        g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());

        // Set font and color
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        g2d.drawString(title, 100, 50);

        g2d.setFont(new Font("Arial", Font.PLAIN, 10));
        String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        g2d.drawString("Generated on: " + currentDate, 100, 70);

        // Draw table headers
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        int x = 50;
        for (int i = 0; i < table.getColumnCount(); i++) {
            String header = table.getColumnName(i);
            g2d.drawString(header, x, 100);

            // Adjust x position based on column (simplified layout)
            switch (i) {
                case 0: x += 80; break; // Book ID
                case 1: x += 150; break; // Title
                case 2: x += 100; break; // Author
                case 3: x += 60; break;  // Available Copies
                case 4: x += 60; break;  // Total Copies
                case 5: x += 80; break;  // Status
            }
        }

        // Draw line
        g2d.drawLine(50, 105, 550, 105);

        // Draw table data
        g2d.setFont(new Font("Arial", Font.PLAIN, 10));
        int y = 120;
        for (int row = 0; row < table.getRowCount(); row++) {
            if (y > pageFormat.getImageableHeight() - 50) {
                break; // Don't go beyond page height
            }

            x = 50;
            for (int col = 0; col < table.getColumnCount(); col++) {
                Object value = table.getValueAt(row, col);
                String text = value != null ? value.toString() : "";

                // Truncate long text
                if (col == 1 && text.length() > 25) { // Title
                    text = text.substring(0, 22) + "...";
                } else if (col == 2 && text.length() > 20) { // Author
                    text = text.substring(0, 17) + "...";
                }

                g2d.drawString(text, x, y);

                // Adjust x position (same as headers)
                switch (col) {
                    case 0: x += 80; break;
                    case 1: x += 150; break;
                    case 2: x += 100; break;
                    case 3: x += 60; break;
                    case 4: x += 60; break;
                    case 5: x += 80; break;
                }
            }
            y += 15;
        }

        // Draw summary
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        g2d.drawString("Summary:", 50, y + 20);
        g2d.setFont(new Font("Arial", Font.PLAIN, 10));
        g2d.drawString("Total Books: " + table.getRowCount(), 70, y + 35);

        // Calculate available books count
        int availableCount = 0;
        for (int row = 0; row < table.getRowCount(); row++) {
            Object status = table.getValueAt(row, 5); // Status column
            if (status != null && status.toString().equals("Available")) {
                availableCount++;
            }
        }
        g2d.drawString("Available Books: " + availableCount, 70, y + 50);

        return PAGE_EXISTS;
    }
}

class TransactionTablePrintable implements Printable {
    private JTable table;
    private String title;

    public TransactionTablePrintable(JTable table, String title) {
        this.table = table;
        this.title = title;
    }

    @Override
    public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) {
        if (pageIndex > 0) {
            return NO_SUCH_PAGE;
        }

        Graphics2D g2d = (Graphics2D) graphics;
        g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());

        // Set font and color
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        g2d.drawString(title, 100, 50);

        g2d.setFont(new Font("Arial", Font.PLAIN, 10));
        String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        g2d.drawString("Generated on: " + currentDate, 100, 70);

        // Draw table headers
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        int x = 50;
        for (int i = 0; i < table.getColumnCount(); i++) {
            String header = table.getColumnName(i);

            // Adjust header width based on content
            if (header.equals("Transaction ID")) {
                g2d.drawString(header, x, 100);
                x += 100;
            } else if (header.equals("Book Title")) {
                g2d.drawString(header, x, 100);
                x += 150;
            } else if (header.equals("Student Name")) {
                g2d.drawString(header, x, 100);
                x += 120;
            } else if (header.equals("Due Date") || header.equals("Issue Date") || header.equals("Return Date")) {
                g2d.drawString(header, x, 100);
                x += 80;
            } else if (header.equals("Days Overdue")) {
                g2d.drawString(header, x, 100);
                x += 60;
            } else if (header.equals("Fine Amount")) {
                g2d.drawString(header, x, 100);
                x += 80;
            } else if (header.equals("Status")) {
                g2d.drawString(header, x, 100);
                x += 80;
            }
        }

        // Draw line
        g2d.drawLine(50, 105, 650, 105);

        // Draw table data
        g2d.setFont(new Font("Arial", Font.PLAIN, 9));
        int y = 120;
        for (int row = 0; row < table.getRowCount(); row++) {
            if (y > pageFormat.getImageableHeight() - 50) {
                break;
            }

            x = 50;
            for (int col = 0; col < table.getColumnCount(); col++) {
                Object value = table.getValueAt(row, col);
                String text = value != null ? value.toString() : "";

                // Truncate long text
                if (col == 1 && text.length() > 20) { // Book Title
                    text = text.substring(0, 17) + "...";
                } else if (col == 2 && text.length() > 15) { // Student Name
                    text = text.substring(0, 12) + "...";
                }

                g2d.drawString(text, x, y);

                // Adjust x position (same as headers)
                if (table.getColumnName(col).equals("Transaction ID")) {
                    x += 100;
                } else if (table.getColumnName(col).equals("Book Title")) {
                    x += 150;
                } else if (table.getColumnName(col).equals("Student Name")) {
                    x += 120;
                } else if (table.getColumnName(col).equals("Due Date") || table.getColumnName(col).equals("Issue Date") || table.getColumnName(col).equals("Return Date")) {
                    x += 80;
                } else if (table.getColumnName(col).equals("Days Overdue")) {
                    x += 60;
                } else if (table.getColumnName(col).equals("Fine Amount")) {
                    x += 80;
                } else if (table.getColumnName(col).equals("Status")) {
                    x += 80;
                }
            }
            y += 15;
        }

        // Draw summary
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        g2d.drawString("Summary:", 50, y + 20);
        g2d.setFont(new Font("Arial", Font.PLAIN, 10));
        g2d.drawString("Total Records: " + table.getRowCount(), 70, y + 35);

        return PAGE_EXISTS;
    }
}

class AnalyticsReportPrintable implements Printable {
    private Map<String, Integer> analyticsData;
    private Map<String, String> bookTitles;
    private String title;

    public AnalyticsReportPrintable(Map<String, Integer> analyticsData, Map<String, String> bookTitles, String title) {
        this.analyticsData = analyticsData;
        this.bookTitles = bookTitles;
        this.title = title;
    }

    @Override
    public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) {
        if (pageIndex > 0) {
            return NO_SUCH_PAGE;
        }

        Graphics2D g2d = (Graphics2D) graphics;
        g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());

        // Set font and color
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        g2d.drawString(title, 100, 50);

        g2d.setFont(new Font("Arial", Font.PLAIN, 10));
        String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        g2d.drawString("Generated on: " + currentDate, 100, 70);

        // Draw table headers
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        g2d.drawString("Rank", 50, 100);
        g2d.drawString("Book ID", 100, 100);
        g2d.drawString("Book Title", 200, 100);
        g2d.drawString("Issue Count", 400, 100);

        // Draw line
        g2d.drawLine(50, 105, 500, 105);

        // Draw analytics data
        g2d.setFont(new Font("Arial", Font.PLAIN, 10));
        int y = 120;
        int rank = 1;
        for (Map.Entry<String, Integer> entry : analyticsData.entrySet()) {
            if (y > pageFormat.getImageableHeight() - 50) {
                break;
            }

            String bookId = entry.getKey();
            String bookTitle = bookTitles.getOrDefault(bookId, "Unknown Book");
            int count = entry.getValue();

            g2d.drawString(String.valueOf(rank), 50, y);
            g2d.drawString(bookId, 100, y);

            // Truncate long book titles
            if (bookTitle.length() > 30) {
                bookTitle = bookTitle.substring(0, 27) + "...";
            }
            g2d.drawString(bookTitle, 200, y);
            g2d.drawString(String.valueOf(count), 400, y);

            y += 15;
            rank++;
        }

        // Draw summary
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        g2d.drawString("Summary:", 50, y + 20);
        g2d.setFont(new Font("Arial", Font.PLAIN, 10));
        g2d.drawString("Total Books in Analytics: " + analyticsData.size(), 70, y + 35);
        g2d.drawString("Most Popular Book Issues: " +
                analyticsData.values().stream().max(Integer::compare).orElse(0), 70, y + 50);

        return PAGE_EXISTS;
    }
}

