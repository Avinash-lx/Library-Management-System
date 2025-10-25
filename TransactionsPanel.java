package library.management.system;

import library.management.system.dao.BookDAO;
import library.management.system.dao.StudentDAO;
import library.management.system.dao.TransactionDAO;
import library.management.system.model.Book;
import library.management.system.model.Student;
import library.management.system.model.Transaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;

public class TransactionsPanel extends JPanel {
    private JTable transactionsTable;
    private DefaultTableModel tableModel;
    private JButton issueButton, returnButton, refreshButton;
    private TransactionDAO transactionDAO;
    private BookDAO bookDAO;
    private StudentDAO studentDAO;

    public TransactionsPanel() {
        transactionDAO = new TransactionDAO();
        bookDAO = new BookDAO();
        studentDAO = new StudentDAO();
        initComponents();
        setupLayout();
        setupListeners();
        loadTransactionsFromDatabase();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Table setup
        String[] columns = {"Transaction ID", "Book ID", "Student ID", "Issue Date", "Due Date", "Return Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        transactionsTable = new JTable(tableModel);
        transactionsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        transactionsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        transactionsTable.setRowHeight(25);

        // Buttons
        issueButton = createStyledButton("Issue Book", new Color(34, 139, 34));
        returnButton = createStyledButton("Return Book", new Color(70, 130, 180));
        refreshButton = createStyledButton("Refresh", new Color(108, 117, 125));
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        return button;
    }

    private void setupLayout() {
        // Header
        JLabel headerLabel = new JLabel("Transactions Management");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Table panel
        JScrollPane tableScrollPane = new JScrollPane(transactionsTable);
        tableScrollPane.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        buttonPanel.add(issueButton);
        buttonPanel.add(returnButton);
        buttonPanel.add(refreshButton);

        // Main layout
        add(headerLabel, BorderLayout.NORTH);
        add(tableScrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void setupListeners() {
        issueButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showIssueBookForm();
            }
        });

        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = transactionsTable.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(TransactionsPanel.this,
                            "Please select a transaction to return.", "No Selection",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String transactionId = tableModel.getValueAt(selectedRow, 0).toString();
                String status = tableModel.getValueAt(selectedRow, 6).toString();
                if ("Returned".equals(status)) {
                    JOptionPane.showMessageDialog(TransactionsPanel.this,
                            "This book is already returned.", "Already Returned",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int confirm = JOptionPane.showConfirmDialog(TransactionsPanel.this,
                        "Are you sure you want to mark this book as returned?", "Confirm Return",
                        JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {
                    boolean success = transactionDAO.returnBook(transactionId);
                    if (success) {
                        loadTransactionsFromDatabase();
                        // Refresh books data to show updated availability
                        refreshBooksPanel();
                        JOptionPane.showMessageDialog(TransactionsPanel.this,
                                "Book returned successfully!", "Success",
                                JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(TransactionsPanel.this,
                                "Error returning book. Please try again.", "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadTransactionsFromDatabase();
                JOptionPane.showMessageDialog(TransactionsPanel.this,
                        "Transactions refreshed!", "Refresh",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
    }

    private void showIssueBookForm() {
        JDialog issueDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Issue Book", true);
        issueDialog.setLayout(new BorderLayout());
        issueDialog.setSize(400, 350);
        issueDialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Get available books and students
        List<Book> availableBooks = bookDAO.getAllBooks();
        availableBooks.removeIf(book -> book.getAvailable() <= 0);
        List<Student> students = studentDAO.getAllStudents();

        JComboBox<String> bookComboBox = new JComboBox<>();
        for (Book book : availableBooks) {
            bookComboBox.addItem(book.getBookId() + " - " + book.getTitle() + " (Available: " + book.getAvailable() + ")");
        }

        JComboBox<String> studentComboBox = new JComboBox<>();
        for (Student student : students) {
            studentComboBox.addItem(student.getStudentId() + " - " + student.getName());
        }

        // Calculate due date (14 days from now)
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, 14);
        Date dueDate = new Date(cal.getTimeInMillis());
        JTextField dueDateField = new JTextField(sdf.format(dueDate));
        dueDateField.setEditable(false);

        // Generate transaction ID
        String transactionId = generateTransactionId();
        JTextField transactionIdField = new JTextField(transactionId);
        transactionIdField.setEditable(false);

        formPanel.add(new JLabel("Transaction ID:"));
        formPanel.add(transactionIdField);
        formPanel.add(new JLabel("Book:"));
        formPanel.add(bookComboBox);
        formPanel.add(new JLabel("Student:"));
        formPanel.add(studentComboBox);
        formPanel.add(new JLabel("Due Date:"));
        formPanel.add(dueDateField);

        JButton issueConfirmButton = new JButton("Issue Book");
        JButton cancelButton = new JButton("Cancel");

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(issueConfirmButton);
        buttonPanel.add(cancelButton);

        issueDialog.add(formPanel, BorderLayout.CENTER);
        issueDialog.add(buttonPanel, BorderLayout.SOUTH);

        issueConfirmButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (bookComboBox.getSelectedItem() == null || studentComboBox.getSelectedItem() == null) {
                    JOptionPane.showMessageDialog(issueDialog,
                            "Please select both book and student.", "Validation Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String selectedBook = (String) bookComboBox.getSelectedItem();
                String selectedStudent = (String) studentComboBox.getSelectedItem();

                String bookId = selectedBook.split(" - ")[0];
                String studentId = selectedStudent.split(" - ")[0];
                Date issueDate = new Date(System.currentTimeMillis());

                // Check if student has overdue books
                if (transactionDAO.hasOverdueBooks(studentId)) {
                    int choice = JOptionPane.showConfirmDialog(issueDialog,
                            "This student has overdue books. Do you still want to issue the book?",
                            "Overdue Books Warning",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE);

                    if (choice != JOptionPane.YES_OPTION) {
                        return;
                    }
                }

                // Create transaction
                Transaction transaction = new Transaction();
                transaction.setTransactionId(transactionId);
                transaction.setBookId(bookId);
                transaction.setStudentId(studentId);
                transaction.setIssueDate(issueDate);
                transaction.setDueDate(dueDate);
                transaction.setStatus("Issued");

                boolean success = transactionDAO.issueBook(transaction);

                if (success) {
                    JOptionPane.showMessageDialog(issueDialog,
                            "Book issued successfully!", "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    issueDialog.dispose();
                    loadTransactionsFromDatabase();
                    refreshBooksPanel();
                } else {
                    JOptionPane.showMessageDialog(issueDialog,
                            "Error issuing book. Please try again.", "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                issueDialog.dispose();
            }
        });

        issueDialog.setVisible(true);
    }

    private String generateTransactionId() {
        List<Transaction> transactions = transactionDAO.getAllTransactions();
        int nextId = transactions.size() + 1;
        return "TXN" + String.format("%04d", nextId);
    }

    private void loadTransactionsFromDatabase() {
        tableModel.setRowCount(0); // Clear existing data

        List<Transaction> transactions = transactionDAO.getAllTransactions();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        for (Transaction transaction : transactions) {
            Object[] rowData = {
                    transaction.getTransactionId(),
                    transaction.getBookId(),
                    transaction.getStudentId(),
                    sdf.format(transaction.getIssueDate()),
                    sdf.format(transaction.getDueDate()),
                    transaction.getReturnDate() != null ? sdf.format(transaction.getReturnDate()) : "Not Returned",
                    transaction.getStatus()
            };
            tableModel.addRow(rowData);
        }
    }

    private void refreshBooksPanel() {
        // This method should refresh the books panel if it exists in the parent container
        Container parent = getParent();
        if (parent != null) {
            // Look for BooksPanel in the parent container and refresh it
            Component[] components = parent.getComponents();
            for (Component comp : components) {
                if (comp instanceof BooksPanel) {
                    ((BooksPanel) comp).loadBooksFromDatabase();
                    break;
                }
            }
        }

        // Alternative approach: if using tabs or card layout, you might need to access differently
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window instanceof JFrame) {
            // Try to find and refresh books panel in the entire frame
            refreshComponent((Container) window);
        }
    }

    private void refreshComponent(Container container) {
        for (Component comp : container.getComponents()) {
            if (comp instanceof BooksPanel) {
                ((BooksPanel) comp).loadBooksFromDatabase();
                return;
            }
            if (comp instanceof Container) {
                refreshComponent((Container) comp);
            }
        }
    }
}
