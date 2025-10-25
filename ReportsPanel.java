package library.management.system;

import library.management.system.service.ReportService;
import library.management.system.service.AnalyticsService;
import library.management.system.service.SimplePDFExportService;
import library.management.system.service.CSVExportService;
import library.management.system.chart.BarChartPanel;
import library.management.system.model.Book;
import library.management.system.model.Transaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;

public class ReportsPanel extends JPanel {
    private JTabbedPane tabbedPane;
    private JTable availableBooksTable, overdueBooksTable, transactionHistoryTable;
    private ReportService reportService;
    private AnalyticsService analyticsService;
    private JComboBox<String> timePeriodComboBox;
    private JPanel chartPanel;
    private CardLayout chartCardLayout;
    private JLabel lastUpdatedLabel;

    public ReportsPanel() {
        reportService = new ReportService();
        analyticsService = new AnalyticsService();
        initComponents();
        setupLayout();
        setupListeners();
        loadReportsData();
        loadAnalyticsData();
        updateLastUpdatedTime();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        // Set tab colors
        tabbedPane.setBackground(new Color(70, 130, 180));
        tabbedPane.setForeground(Color.WHITE);

        // Available Books Tab
        String[] availableColumns = {"Book ID", "Title", "Author", "Available Copies", "Total Copies", "Status"};
        DefaultTableModel availableModel = new DefaultTableModel(availableColumns, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 3 || columnIndex == 4 ? Integer.class : String.class;
            }
        };
        availableBooksTable = new JTable(availableModel);
        styleTable(availableBooksTable);

        // Overdue Books Tab
        String[] overdueColumns = {"Transaction ID", "Book Title", "Student Name", "Due Date", "Days Overdue", "Fine Amount"};
        DefaultTableModel overdueModel = new DefaultTableModel(overdueColumns, 0);
        overdueBooksTable = new JTable(overdueModel);
        styleTable(overdueBooksTable);

        // Transaction History Tab
        String[] historyColumns = {"Transaction ID", "Book Title", "Student Name", "Issue Date", "Return Date", "Status"};
        DefaultTableModel historyModel = new DefaultTableModel(historyColumns, 0);
        transactionHistoryTable = new JTable(historyModel);
        styleTable(transactionHistoryTable);

        // Analytics Tab Components
        timePeriodComboBox = new JComboBox<>(new String[]{
                "📊 Overall Trends", "📈 Current Month", "📅 Last 6 Months"
        });
        timePeriodComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        lastUpdatedLabel = new JLabel();
        lastUpdatedLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lastUpdatedLabel.setForeground(Color.GRAY);
    }

    private void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(70, 130, 180));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(220, 240, 255));
        table.setSelectionForeground(Color.BLACK);
        table.setGridColor(new Color(220, 220, 220));
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));
    }

    private void setupLayout() {
        // Header with gradient
        JPanel headerPanel = createHeaderPanel();

        // Create tabs with improved styling
        JScrollPane availableScrollPane = createStyledScrollPane(availableBooksTable);
        JScrollPane overdueScrollPane = createStyledScrollPane(overdueBooksTable);
        JScrollPane historyScrollPane = createStyledScrollPane(transactionHistoryTable);

        // Analytics Tab
        JPanel analyticsPanel = createAnalyticsPanel();

        tabbedPane.addTab("📚 Available Books", availableScrollPane);
        tabbedPane.addTab("⏰ Overdue Books", overdueScrollPane);
        tabbedPane.addTab("📋 Transaction History", historyScrollPane);
        tabbedPane.addTab("📈 Book Analytics", analyticsPanel);

        // Statistics panel
        JPanel statsPanel = createStatisticsPanel();

        // Control panel with buttons and info
        JPanel controlPanel = createControlPanel();

        // Main layout
        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.SOUTH);

        // Add stats panel above the tabbed pane
        add(statsPanel, BorderLayout.NORTH);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(60, 90, 140));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel headerLabel = new JLabel("Reports & Analytics Dashboard");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        headerLabel.setForeground(Color.WHITE);

        JLabel subHeaderLabel = new JLabel("Comprehensive Library Insights and Statistics");
        subHeaderLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subHeaderLabel.setForeground(new Color(200, 220, 255));

        headerPanel.add(headerLabel, BorderLayout.WEST);
        headerPanel.add(subHeaderLabel, BorderLayout.EAST);

        return headerPanel;
    }

    private JScrollPane createStyledScrollPane(JTable table) {
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        scrollPane.getViewport().setBackground(Color.WHITE);
        return scrollPane;
    }

    private JPanel createAnalyticsPanel() {
        JPanel analyticsPanel = new JPanel(new BorderLayout());
        analyticsPanel.setBackground(Color.WHITE);
        analyticsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Control panel with time period selector
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controlPanel.setBackground(Color.WHITE);
        controlPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        JLabel periodLabel = new JLabel("Select Time Period:");
        periodLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        periodLabel.setForeground(new Color(70, 130, 180));

        controlPanel.add(periodLabel);
        controlPanel.add(Box.createHorizontalStrut(10));
        controlPanel.add(timePeriodComboBox);
        controlPanel.add(Box.createHorizontalStrut(20));
        controlPanel.add(lastUpdatedLabel);

        // Chart panel with card layout
        chartCardLayout = new CardLayout();
        chartPanel = new JPanel(chartCardLayout);
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Info panel
        JPanel infoPanel = createAnalyticsInfoPanel();

        // Initialize charts
        initializeCharts();

        analyticsPanel.add(controlPanel, BorderLayout.NORTH);
        analyticsPanel.add(chartPanel, BorderLayout.CENTER);
        analyticsPanel.add(infoPanel, BorderLayout.SOUTH);

        return analyticsPanel;
    }

    private JPanel createAnalyticsInfoPanel() {
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.setBackground(new Color(240, 245, 255));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel infoLabel = new JLabel("💡 This analytics shows book popularity based on issue frequency. Higher bars indicate more popular books.");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoLabel.setForeground(new Color(80, 80, 80));

        infoPanel.add(infoLabel);
        return infoPanel;
    }

    private void initializeCharts() {
        // Remove existing charts
        chartPanel.removeAll();

        // Overall Trends Chart
        Map<String, Integer> overallUsage = analyticsService.getOverallBookUsage();
        Map<String, String> bookTitles = analyticsService.getBookTitles();

        BarChartPanel overallChart = new BarChartPanel(
                overallUsage, bookTitles,
                "Most Popular Books - All Time",
                new Color(65, 105, 225), 12
        );
        chartPanel.add(overallChart, "📊 Overall Trends");

        // Current Month Chart
        Map<String, Integer> currentMonthUsage = analyticsService.getCurrentMonthUsage();
        BarChartPanel currentMonthChart = new BarChartPanel(
                currentMonthUsage, bookTitles,
                "Trending Books - Current Month",
                new Color(50, 205, 50), 10
        );
        chartPanel.add(currentMonthChart, "📈 Current Month");

        // Last 6 Months Summary Chart
        Map<String, Integer> lastSixMonthsSummary = analyticsService.getLastSixMonthsSummary();
        BarChartPanel sixMonthsChart = new BarChartPanel(
                lastSixMonthsSummary, bookTitles,
                "Most Popular Books - Last 6 Months",
                new Color(255, 140, 0), 10
        );
        chartPanel.add(sixMonthsChart, "📅 Last 6 Months");

        // Refresh the layout
        chartPanel.revalidate();
        chartPanel.repaint();
    }

    private JPanel createStatisticsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 5, 15, 15));
        statsPanel.setBackground(new Color(245, 245, 245));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Calculate statistics from actual data
        Map<String, Integer> stats = calculateRealStatistics();

        statsPanel.add(createStatCard("Total Books", stats.get("totalBooks"),
                new Color(70, 130, 180), "📚"));
        statsPanel.add(createStatCard("Available Books", stats.get("availableBooks"),
                new Color(34, 139, 34), "✅"));
        statsPanel.add(createStatCard("Issued Books", stats.get("issuedBooks"),
                new Color(255, 165, 0), "📖"));
        statsPanel.add(createStatCard("Active Transactions", stats.get("activeTransactions"),
                new Color(148, 0, 211), "🔄"));
        statsPanel.add(createStatCard("Overdue Transactions", stats.get("overdueTransactions"),
                new Color(220, 53, 69), "⏰"));

        return statsPanel;
    }

    private Map<String, Integer> calculateRealStatistics() {
        // Get actual data from services
        List<Book> allBooks = reportService.getAvailableBooks();
        List<Transaction> allTransactions = reportService.getTransactionHistory();
        List<Transaction> overdueTransactions = reportService.getOverdueTransactions();

        // Calculate real statistics
        int totalBooks = allBooks.size(); // Number of distinct book titles

        // Count books that have at least one copy available (not completely issued)
        int availableBooks = (int) allBooks.stream()
                .filter(book -> book.getAvailable() > 0)
                .count();

        // Count books that are currently issued (have at least one copy issued out)
        // A book is considered "issued" if it has fewer available copies than total copies
        int issuedBooks = (int) allBooks.stream()
                .filter(book -> book.getAvailable() < book.getQuantity())
                .count();

        int totalCopies = allBooks.stream().mapToInt(Book::getQuantity).sum(); // Total copies
        int availableCopies = allBooks.stream().mapToInt(Book::getAvailable).sum(); // Available copies
        int issuedCopies = totalCopies - availableCopies; // Issued copies

        long activeTransactions = allTransactions.stream()
                .filter(t -> "Issued".equals(t.getStatus()))
                .count();
        int overdueTransactionsCount = overdueTransactions.size();

        return Map.of(
                "totalBooks", totalBooks,                    // Number of distinct book titles
                "totalCopies", totalCopies,                  // Total physical copies
                "availableBooks", availableBooks,            // Books with at least 1 copy available
                "issuedBooks", issuedBooks,                  // Books with at least 1 copy issued
                "availableCopies", availableCopies,          // Total available copies
                "issuedCopies", issuedCopies,                // Total issued copies
                "activeTransactions", (int) activeTransactions,
                "overdueTransactions", overdueTransactionsCount
        );
    }

    private JPanel createStatCard(String title, int value, Color color, String icon) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 2),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // Icon and title
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(color);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        topPanel.add(iconLabel, BorderLayout.NORTH);
        topPanel.add(titleLabel, BorderLayout.SOUTH);

        // Value
        JLabel valueLabel = new JLabel(String.valueOf(value), SwingConstants.CENTER);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(color);

        card.add(topPanel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createControlPanel() {
        JPanel controlPanel = new JPanel(new BorderLayout());
        controlPanel.setBackground(Color.WHITE);
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 15, 20));

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);

        JButton exportReportButton = createStyledButton("📄 Export PDF Report", new Color(70, 130, 180));
        JButton refreshButton = createStyledButton("🔄 Refresh Data", new Color(108, 117, 125));
        JButton exportDataButton = createStyledButton("💾 Export CSV Data", new Color(40, 167, 69));

        // Add action listeners
        exportDataButton.addActionListener(e -> exportData());
        refreshButton.addActionListener(e -> refreshAllData());
        exportReportButton.addActionListener(e -> exportReport());

        buttonPanel.add(exportDataButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(exportReportButton);

        controlPanel.add(buttonPanel, BorderLayout.EAST);

        return controlPanel;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });

        return button;
    }

    private void setupListeners() {
        // Time period combo box listener
        timePeriodComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selectedPeriod = (String) timePeriodComboBox.getSelectedItem();
                chartCardLayout.show(chartPanel, selectedPeriod);
                updateLastUpdatedTime();
            }
        });
    }

    private void loadReportsData() {
        loadAvailableBooks();
        loadOverdueBooks();
        loadTransactionHistory();
        updateLastUpdatedTime();
    }

    private void loadAnalyticsData() {
        initializeCharts();
        updateLastUpdatedTime();
    }

    private void updateLastUpdatedTime() {
        String time = new SimpleDateFormat("MMM dd, yyyy HH:mm:ss").format(new java.util.Date());
        lastUpdatedLabel.setText("Last updated: " + time);
    }

    private void exportData() {
        int selectedTab = tabbedPane.getSelectedIndex();
        String tabTitle = tabbedPane.getTitleAt(selectedTab);

        // Create file chooser
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Data as CSV - " + tabTitle);
        fileChooser.setSelectedFile(new File("library_" + getExportFileName(selectedTab) + "_" + System.currentTimeMillis() + ".csv"));

        // Set file filter for CSV
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV Files (*.csv)", "csv"));

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            String filePath = fileToSave.getAbsolutePath();

            // Ensure .csv extension
            if (!filePath.toLowerCase().endsWith(".csv")) {
                filePath += ".csv";
            }

            boolean success = false;
            String message = "";

            try {
                switch (selectedTab) {
                    case 0: // Available Books
                        success = CSVExportService.exportTableToCSV(availableBooksTable, filePath);
                        message = "Available Books data exported successfully as CSV!";
                        break;

                    case 1: // Overdue Books
                        success = CSVExportService.exportTableToCSV(overdueBooksTable, filePath);
                        message = "Overdue Books data exported successfully as CSV!";
                        break;

                    case 2: // Transaction History
                        success = CSVExportService.exportTableToCSV(transactionHistoryTable, filePath);
                        message = "Transaction History exported successfully as CSV!";
                        break;

                    case 3: // Analytics
                        success = exportAnalyticsData(filePath);
                        message = "Analytics data exported successfully as CSV!";
                        break;
                }

                if (success) {
                    JOptionPane.showMessageDialog(this, message, "CSV Export Successful",
                            JOptionPane.INFORMATION_MESSAGE);

                    // Open file location
                    try {
                        Desktop.getDesktop().open(new File(filePath).getParentFile());
                    } catch (Exception ex) {
                        // Ignore if can't open file location
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "CSV export failed. Please try again.",
                            "Export Error", JOptionPane.ERROR_MESSAGE);
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "Error during CSV export: " + ex.getMessage(),
                        "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private String getExportFileName(int tabIndex) {
        switch (tabIndex) {
            case 0: return "available_books";
            case 1: return "overdue_books";
            case 2: return "transaction_history";
            case 3: return "analytics";
            default: return "data";
        }
    }

    private boolean exportAnalyticsData(String filePath) {
        String selectedPeriod = (String) timePeriodComboBox.getSelectedItem();
        Map<String, Integer> analyticsData = null;
        String reportType = "";

        switch (selectedPeriod) {
            case "📊 Overall Trends":
                analyticsData = analyticsService.getOverallBookUsage();
                reportType = "Overall Book Usage Trends";
                break;
            case "📈 Current Month":
                analyticsData = analyticsService.getCurrentMonthUsage();
                reportType = "Current Month Book Trends";
                break;
            case "📅 Last 6 Months":
                analyticsData = analyticsService.getLastSixMonthsSummary();
                reportType = "Last 6 Months Book Usage";
                break;
        }

        Map<String, String> bookTitles = analyticsService.getBookTitles();
        return CSVExportService.exportAnalyticsToCSV(analyticsData, bookTitles, filePath, reportType);
    }

    private void exportReport() {
        int selectedTab = tabbedPane.getSelectedIndex();
        String tabTitle = tabbedPane.getTitleAt(selectedTab);

        // Create file chooser for PDF
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export PDF Report - " + tabTitle);
        fileChooser.setSelectedFile(new File("library_" + getExportFileName(selectedTab) + "_" + System.currentTimeMillis() + ".pdf"));
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF Files (*.pdf)", "pdf"));

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            String filePath = fileToSave.getAbsolutePath();

            // Ensure .pdf extension
            if (!filePath.toLowerCase().endsWith(".pdf")) {
                filePath += ".pdf";
            }

            boolean success = false;
            String message = "";

            try {
                switch (selectedTab) {
                    case 0: // Available Books
                        success = SimplePDFExportService.exportBooksToPDF(availableBooksTable, filePath);
                        message = "Available Books report exported successfully as PDF!";
                        break;

                    case 1: // Overdue Books
                        success = SimplePDFExportService.exportTransactionsToPDF(overdueBooksTable, "Overdue Books Report", filePath);
                        message = "Overdue books report exported successfully as PDF!";
                        break;

                    case 2: // Transaction History
                        success = SimplePDFExportService.exportTransactionsToPDF(transactionHistoryTable, "Transaction History Report", filePath);
                        message = "Transaction history exported successfully as PDF!";
                        break;

                    case 3: // Analytics
                        Map<String, Integer> overallUsage = analyticsService.getOverallBookUsage();
                        Map<String, String> bookTitles = analyticsService.getBookTitles();
                        success = SimplePDFExportService.exportAnalyticsToPDF(overallUsage, bookTitles, "Book Analytics Report", filePath);
                        message = "Analytics report exported successfully as PDF!";
                        break;
                }

                if (success) {
                    JOptionPane.showMessageDialog(this, message, "PDF Export Successful",
                            JOptionPane.INFORMATION_MESSAGE);

                    // Ask to open file
                    int openFile = JOptionPane.showConfirmDialog(this,
                            "Would you like to open the exported PDF file?",
                            "Open PDF", JOptionPane.YES_NO_OPTION);

                    if (openFile == JOptionPane.YES_OPTION) {
                        try {
                            Desktop.getDesktop().open(new File(filePath));
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(this,
                                    "PDF exported but cannot open automatically.",
                                    "Info", JOptionPane.INFORMATION_MESSAGE);
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "PDF export failed. Please try again.",
                            "Export Error", JOptionPane.ERROR_MESSAGE);
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "Error during PDF export: " + ex.getMessage(),
                        "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Public method to refresh all data
    public void refreshAllData() {
        loadReportsData();
        loadAnalyticsData();

        // Refresh statistics panel
        remove(1); // Remove the stats panel
        add(createStatisticsPanel(), BorderLayout.NORTH);
        revalidate();
        repaint();

        // Show success message
        JOptionPane.showMessageDialog(this,
                "All report data has been refreshed successfully!\n" +
                        "Charts and statistics are now up-to-date.",
                "Data Refreshed",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadAvailableBooks() {
        DefaultTableModel availableModel = (DefaultTableModel) availableBooksTable.getModel();
        availableModel.setRowCount(0);

        List<Book> availableBooks = reportService.getAvailableBooks();
        for (Book book : availableBooks) {
            String status = book.getAvailable() > 0 ? "Available" : "Out of Stock";
            availableModel.addRow(new Object[]{
                    book.getBookId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getAvailable(),
                    book.getQuantity(),
                    status
            });
        }
    }

    private void loadOverdueBooks() {
        DefaultTableModel overdueModel = (DefaultTableModel) overdueBooksTable.getModel();
        overdueModel.setRowCount(0);

        List<Transaction> overdueTransactions = reportService.getOverdueTransactions();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        for (Transaction transaction : overdueTransactions) {
            long daysOverdue = (System.currentTimeMillis() - transaction.getDueDate().getTime()) / (1000 * 60 * 60 * 24);
            double fineAmount = daysOverdue * 5.0; // ₹5 per day fine

            overdueModel.addRow(new Object[]{
                    transaction.getTransactionId(),
                    transaction.getBookTitle(),
                    transaction.getStudentName(),
                    dateFormat.format(transaction.getDueDate()),
                    daysOverdue,
                    String.format("₹%.2f", fineAmount)
            });
        }
    }

    private void loadTransactionHistory() {
        DefaultTableModel historyModel = (DefaultTableModel) transactionHistoryTable.getModel();
        historyModel.setRowCount(0);

        List<Transaction> transactions = reportService.getTransactionHistory();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        for (Transaction transaction : transactions) {
            String returnDate = transaction.getReturnDate() != null ?
                    dateFormat.format(transaction.getReturnDate()) : "Not Returned";

            String status = transaction.getStatus();
            if ("Overdue".equals(status) && transaction.getReturnDate() != null) {
                status = "Returned (Was Overdue)";
            }

            historyModel.addRow(new Object[]{
                    transaction.getTransactionId(),
                    transaction.getBookTitle(),
                    transaction.getStudentName(),
                    dateFormat.format(transaction.getIssueDate()),
                    returnDate,
                    status
            });
        }
    }
}
