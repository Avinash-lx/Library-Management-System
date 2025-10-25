package library.management.system;

import library.management.system.dao.BookDAO;
import library.management.system.dao.DatabaseFixer;
import library.management.system.model.Book;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class BooksPanel extends JPanel {
    private JTable booksTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JButton addButton, updateButton, deleteButton, searchButton, clearButton, refreshButton, fixDataButton;
    private BookDAO bookDAO;

    public BooksPanel() {
        bookDAO = new BookDAO();
        initComponents();
        setupLayout();
        setupListeners();
        loadBooksFromDatabase();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Table setup
        String[] columns = {"Book ID", "Title", "Author", "Publisher", "Total Copies", "Available Copies", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        booksTable = new JTable(tableModel);
        booksTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        booksTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        booksTable.setRowHeight(25);

        // Form components
        searchField = new JTextField(20);
        addButton = createStyledButton("Add Book", new Color(34, 139, 34));
        updateButton = createStyledButton("Update Book", new Color(70, 130, 180));
        deleteButton = createStyledButton("Delete Book", new Color(220, 53, 69));
        searchButton = createStyledButton("Search", new Color(108, 117, 125));
        clearButton = createStyledButton("Clear", new Color(108, 117, 125));
        refreshButton = createStyledButton("Refresh", new Color(255, 193, 7));
        fixDataButton = createStyledButton("Fix Data", new Color(153, 50, 204));
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));

        // Add hover effect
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

    private void setupLayout() {
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(70, 130, 180));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel headerLabel = new JLabel("📚 Books Management");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        headerLabel.setForeground(Color.WHITE);

        JLabel subHeaderLabel = new JLabel("Manage library book inventory and availability");
        subHeaderLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subHeaderLabel.setForeground(new Color(200, 220, 255));

        headerPanel.add(headerLabel, BorderLayout.WEST);
        headerPanel.add(subHeaderLabel, BorderLayout.EAST);

        // Search panel - Improved layout
        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        // Left side - Search components
        JPanel searchControlsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchControlsPanel.setBackground(Color.WHITE);

        JLabel searchLabel = new JLabel("🔍 Search Books:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        searchLabel.setForeground(new Color(70, 130, 180));

        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        searchField.setToolTipText("Search by title, author, publisher, or book ID");

        searchControlsPanel.add(searchLabel);
        searchControlsPanel.add(Box.createHorizontalStrut(10));
        searchControlsPanel.add(searchField);
        searchControlsPanel.add(Box.createHorizontalStrut(5));
        searchControlsPanel.add(searchButton);
        searchControlsPanel.add(Box.createHorizontalStrut(5));
        searchControlsPanel.add(clearButton);

        // Right side - Action buttons
        JPanel actionButtonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionButtonsPanel.setBackground(Color.WHITE);
        actionButtonsPanel.add(refreshButton);
        actionButtonsPanel.add(Box.createHorizontalStrut(5));
        actionButtonsPanel.add(fixDataButton);

        searchPanel.add(searchControlsPanel, BorderLayout.WEST);
        searchPanel.add(actionButtonsPanel, BorderLayout.EAST);

        // Table panel
        JScrollPane tableScrollPane = new JScrollPane(booksTable);
        tableScrollPane.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));
        tableScrollPane.getViewport().setBackground(Color.WHITE);

        // Button panel for CRUD operations
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 20, 20));
        buttonPanel.add(addButton);
        buttonPanel.add(Box.createHorizontalStrut(10));
        buttonPanel.add(updateButton);
        buttonPanel.add(Box.createHorizontalStrut(10));
        buttonPanel.add(deleteButton);

        // Info panel
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.setBackground(new Color(240, 245, 255));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel infoLabel = new JLabel("💡 Color coding: Green = All Available, Yellow = Partially Available, Red = All Issued");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoLabel.setForeground(new Color(80, 80, 80));
        infoPanel.add(infoLabel);

        // Main layout using proper nested panels
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.add(searchPanel, BorderLayout.NORTH);
        contentPanel.add(tableScrollPane, BorderLayout.CENTER);
        contentPanel.add(infoPanel, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void setupListeners() {
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showBookForm("Add New Book", null);
            }
        });

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = booksTable.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(BooksPanel.this,
                            "Please select a book to update.", "No Selection",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
                showBookForm("Update Book", selectedRow);
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = booksTable.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(BooksPanel.this,
                            "Please select a book to delete.", "No Selection",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String bookId = tableModel.getValueAt(selectedRow, 0).toString();
                String bookTitle = tableModel.getValueAt(selectedRow, 1).toString();

                int confirm = JOptionPane.showConfirmDialog(BooksPanel.this,
                        "Are you sure you want to delete the book:\n" +
                                "\"" + bookTitle + "\" (ID: " + bookId + ")?\n\n" +
                                "This action cannot be undone.",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);

                if (confirm == JOptionPane.YES_OPTION) {
                    boolean success = bookDAO.deleteBook(bookId);
                    if (success) {
                        loadBooksFromDatabase();
                        JOptionPane.showMessageDialog(BooksPanel.this,
                                "Book deleted successfully!", "Success",
                                JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(BooksPanel.this,
                                "Error deleting book. It might be currently issued to a student.", "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performSearch();
            }
        });

        // Add Enter key listener to search field
        searchField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performSearch();
            }
        });

        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchField.setText("");
                loadBooksFromDatabase();
                searchField.requestFocus();
            }
        });

        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadBooksFromDatabase();
                JOptionPane.showMessageDialog(BooksPanel.this,
                        "Books data refreshed!", "Refresh",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });

        fixDataButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int confirm = JOptionPane.showConfirmDialog(BooksPanel.this,
                        "This will fix all book availabilities based on current transactions.\n" +
                                "This operation may take a while. Continue?",
                        "Fix Database Data",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);

                if (confirm == JOptionPane.YES_OPTION) {
                    // Run in background thread to avoid freezing UI
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            DatabaseFixer.fixExistingData();
                            SwingUtilities.invokeLater(new Runnable() {
                                @Override
                                public void run() {
                                    loadBooksFromDatabase();
                                    JOptionPane.showMessageDialog(BooksPanel.this,
                                            "Database fix completed successfully!\n" +
                                                    "All book availabilities have been updated based on current transactions.",
                                            "Fix Complete",
                                            JOptionPane.INFORMATION_MESSAGE);
                                }
                            });
                        }
                    }).start();
                }
            }
        });
    }

    private void performSearch() {
        String searchText = searchField.getText().trim();
        if (searchText.isEmpty()) {
            JOptionPane.showMessageDialog(BooksPanel.this,
                    "Please enter search criteria.", "Search Error",
                    JOptionPane.WARNING_MESSAGE);
            searchField.requestFocus();
            return;
        }

        List<Book> books = bookDAO.searchBooks(searchText);
        if (books.isEmpty()) {
            JOptionPane.showMessageDialog(BooksPanel.this,
                    "No books found matching: \"" + searchText + "\"", "No Results",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            updateTableWithSearchResults(books);
            JOptionPane.showMessageDialog(BooksPanel.this,
                    "Found " + books.size() + " book(s) matching: \"" + searchText + "\"", "Search Results",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showBookForm(String title, Integer rowToUpdate) {
        JDialog formDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), title, true);
        formDialog.setLayout(new BorderLayout());
        formDialog.setSize(450, 400);
        formDialog.setLocationRelativeTo(this);
        formDialog.getContentPane().setBackground(Color.WHITE);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(70, 130, 180));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel headerLabel = new JLabel(title);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.add(headerLabel, BorderLayout.WEST);

        formDialog.add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 15, 15));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formPanel.setBackground(Color.WHITE);

        JTextField bookIdField = new JTextField();
        JTextField titleField = new JTextField();
        JTextField authorField = new JTextField();
        JTextField publisherField = new JTextField();
        JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));

        // Style form fields
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 14);
        bookIdField.setFont(fieldFont);
        titleField.setFont(fieldFont);
        authorField.setFont(fieldFont);
        publisherField.setFont(fieldFont);

        bookIdField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        titleField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        authorField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        publisherField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));

        // Configure the spinner to have a better size
        JSpinner.DefaultEditor spinnerEditor = (JSpinner.DefaultEditor) quantitySpinner.getEditor();
        spinnerEditor.getTextField().setColumns(5);
        spinnerEditor.getTextField().setFont(fieldFont);

        if (rowToUpdate == null) {
            // Add new book - generate ID and disable ID field
            String bookId = generateBookId();
            bookIdField.setText(bookId);
            bookIdField.setEditable(false);
            formPanel.add(createFormLabel("Book ID:*"));
            formPanel.add(bookIdField);
        } else {
            // Update existing book - show ID but don't allow editing
            String bookId = tableModel.getValueAt(rowToUpdate, 0).toString();
            bookIdField.setText(bookId);
            bookIdField.setEditable(false);
            formPanel.add(createFormLabel("Book ID:"));
            formPanel.add(bookIdField);

            titleField.setText(tableModel.getValueAt(rowToUpdate, 1).toString());
            authorField.setText(tableModel.getValueAt(rowToUpdate, 2).toString());
            publisherField.setText(tableModel.getValueAt(rowToUpdate, 3).toString());
            quantitySpinner.setValue(Integer.parseInt(tableModel.getValueAt(rowToUpdate, 4).toString()));
        }

        formPanel.add(createFormLabel("Title:*"));
        formPanel.add(titleField);
        formPanel.add(createFormLabel("Author:*"));
        formPanel.add(authorField);
        formPanel.add(createFormLabel("Publisher:"));
        formPanel.add(publisherField);
        formPanel.add(createFormLabel("Quantity:*"));
        formPanel.add(quantitySpinner);

        // Add info label for required fields
        JLabel infoLabel = new JLabel("* Required fields");
        infoLabel.setForeground(Color.GRAY);
        infoLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        formPanel.add(infoLabel);
        formPanel.add(new JLabel()); // Empty cell for alignment

        JButton saveButton = createStyledButton("Save", new Color(34, 139, 34));
        JButton cancelButton = createStyledButton("Cancel", new Color(108, 117, 125));

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        buttonPanel.add(saveButton);
        buttonPanel.add(Box.createHorizontalStrut(10));
        buttonPanel.add(cancelButton);

        formDialog.add(formPanel, BorderLayout.CENTER);
        formDialog.add(buttonPanel, BorderLayout.SOUTH);

        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (titleField.getText().trim().isEmpty() || authorField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(formDialog,
                            "Please fill in all required fields (Title and Author).", "Validation Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Book book = new Book();
                book.setTitle(titleField.getText().trim());
                book.setAuthor(authorField.getText().trim());
                book.setPublisher(publisherField.getText().trim());
                book.setQuantity((Integer) quantitySpinner.getValue());

                boolean success;
                if (rowToUpdate == null) {
                    // Add new book
                    book.setBookId(bookIdField.getText());
                    book.setAvailable(book.getQuantity()); // Available = total quantity for new books
                    success = bookDAO.addBook(book);
                } else {
                    // Update existing book
                    String bookId = bookIdField.getText();
                    book.setBookId(bookId);

                    // For update, calculate available copies based on current issued books
                    Book existingBook = bookDAO.getBookById(bookId);
                    if (existingBook != null) {
                        int currentIssued = existingBook.getQuantity() - existingBook.getAvailable();
                        int newAvailable = book.getQuantity() - currentIssued;

                        // Ensure available copies don't go negative
                        if (newAvailable < 0) {
                            JOptionPane.showMessageDialog(formDialog,
                                    "Cannot reduce quantity below currently issued copies (" + currentIssued + ").\n" +
                                            "Minimum required quantity: " + currentIssued,
                                    "Validation Error", JOptionPane.ERROR_MESSAGE);
                            return;
                        }

                        book.setAvailable(newAvailable);
                        success = bookDAO.updateBook(book);
                    } else {
                        JOptionPane.showMessageDialog(formDialog,
                                "Error: Book not found in database.", "Error",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }

                if (success) {
                    formDialog.dispose();
                    loadBooksFromDatabase();
                    JOptionPane.showMessageDialog(BooksPanel.this,
                            "Book saved successfully!", "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(formDialog,
                            "Error saving book. Please try again.", "Database Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                formDialog.dispose();
            }
        });

        formDialog.setVisible(true);
    }

    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return label;
    }

    private String generateBookId() {
        List<Book> books = bookDAO.getAllBooks();
        int nextId = books.size() + 1;
        return "B" + String.format("%03d", nextId);
    }

    public void loadBooksFromDatabase() {
        tableModel.setRowCount(0); // Clear existing data

        List<Book> books = bookDAO.getAllBooks();
        for (Book book : books) {
            String status;
            Color statusColor = Color.BLACK;

            if (book.getAvailable() == book.getQuantity()) {
                status = "All Available";
                statusColor = new Color(34, 139, 34); // Green
            } else if (book.getAvailable() == 0) {
                status = "All Issued";
                statusColor = new Color(220, 53, 69); // Red
            } else {
                status = "Partially Available";
                statusColor = new Color(255, 193, 7); // Yellow/Orange
            }

            tableModel.addRow(new Object[]{
                    book.getBookId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getPublisher(),
                    book.getQuantity(),
                    book.getAvailable(),
                    status
            });
        }

        // Apply row coloring based on status
        booksTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (!isSelected) {
                    String status = table.getValueAt(row, 6).toString();
                    switch (status) {
                        case "All Available":
                            c.setBackground(new Color(240, 255, 240)); // Light green
                            break;
                        case "All Issued":
                            c.setBackground(new Color(255, 240, 240)); // Light red
                            break;
                        case "Partially Available":
                            c.setBackground(new Color(255, 248, 225)); // Light yellow
                            break;
                        default:
                            c.setBackground(Color.WHITE);
                    }
                } else {
                    c.setBackground(new Color(220, 240, 255)); // Light blue for selection
                }

                return c;
            }
        });
    }

    private void updateTableWithSearchResults(List<Book> books) {
        tableModel.setRowCount(0);

        for (Book book : books) {
            String status;
            if (book.getAvailable() == book.getQuantity()) {
                status = "All Available";
            } else if (book.getAvailable() == 0) {
                status = "All Issued";
            } else {
                status = "Partially Available";
            }

            tableModel.addRow(new Object[]{
                    book.getBookId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getPublisher(),
                    book.getQuantity(),
                    book.getAvailable(),
                    status
            });
        }
    }

    // Public method to refresh data from other panels
    public void refreshBooksData() {
        loadBooksFromDatabase();
    }
}
