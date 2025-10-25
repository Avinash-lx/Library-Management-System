package library.management.system;

import library.management.system.dao.StudentDAO;
import library.management.system.model.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class StudentsPanel extends JPanel {
    private JTable studentsTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JButton addButton, updateButton, deleteButton, searchButton, clearButton, refreshButton;
    private StudentDAO studentDAO;

    public StudentsPanel() {
        studentDAO = new StudentDAO();
        initComponents();
        setupLayout();
        setupListeners();
        loadStudentsFromDatabase();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Table setup
        String[] columns = {"Student ID", "Name", "Course", "Contact", "Email"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentsTable = new JTable(tableModel);
        studentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        studentsTable.setRowHeight(25);

        // Form components
        searchField = new JTextField(20);
        addButton = createStyledButton("Add Student", new Color(34, 139, 34));
        updateButton = createStyledButton("Update Student", new Color(70, 130, 180));
        deleteButton = createStyledButton("Delete Student", new Color(220, 53, 69));
        searchButton = createStyledButton("Search", new Color(108, 117, 125));
        clearButton = createStyledButton("Clear", new Color(108, 117, 125));
        refreshButton = createStyledButton("Refresh", new Color(255, 193, 7));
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

        JLabel headerLabel = new JLabel("🎓 Students Management");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        headerLabel.setForeground(Color.WHITE);

        JLabel subHeaderLabel = new JLabel("Manage student information and records");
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

        JLabel searchLabel = new JLabel("🔍 Search Students:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        searchLabel.setForeground(new Color(70, 130, 180));

        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        searchField.setToolTipText("Search by name, course, student ID, or email");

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

        searchPanel.add(searchControlsPanel, BorderLayout.WEST);
        searchPanel.add(actionButtonsPanel, BorderLayout.EAST);

        // Table panel
        JScrollPane tableScrollPane = new JScrollPane(studentsTable);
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

        JLabel infoLabel = new JLabel("💡 Search by student name, course, ID, or email address");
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
                showStudentForm("Add New Student", null);
            }
        });

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = studentsTable.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(StudentsPanel.this,
                            "Please select a student to update.", "No Selection",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
                showStudentForm("Update Student", selectedRow);
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = studentsTable.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(StudentsPanel.this,
                            "Please select a student to delete.", "No Selection",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String studentId = tableModel.getValueAt(selectedRow, 0).toString();
                String studentName = tableModel.getValueAt(selectedRow, 1).toString();

                int confirm = JOptionPane.showConfirmDialog(StudentsPanel.this,
                        "Are you sure you want to delete student:\n" +
                                "\"" + studentName + "\" (ID: " + studentId + ")?\n\n" +
                                "This action cannot be undone.",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);

                if (confirm == JOptionPane.YES_OPTION) {
                    boolean success = studentDAO.deleteStudent(studentId);
                    if (success) {
                        loadStudentsFromDatabase();
                        JOptionPane.showMessageDialog(StudentsPanel.this,
                                "Student deleted successfully!", "Success",
                                JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(StudentsPanel.this,
                                "Error deleting student. The student might have active transactions.", "Error",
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
                loadStudentsFromDatabase();
                searchField.requestFocus();
            }
        });

        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadStudentsFromDatabase();
                JOptionPane.showMessageDialog(StudentsPanel.this,
                        "Students data refreshed!", "Refresh",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
    }

    private void performSearch() {
        String searchText = searchField.getText().trim();
        if (searchText.isEmpty()) {
            JOptionPane.showMessageDialog(StudentsPanel.this,
                    "Please enter search criteria.", "Search Error",
                    JOptionPane.WARNING_MESSAGE);
            searchField.requestFocus();
            return;
        }

        List<Student> students = studentDAO.searchStudents(searchText);
        if (students.isEmpty()) {
            JOptionPane.showMessageDialog(StudentsPanel.this,
                    "No students found matching: \"" + searchText + "\"", "No Results",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            updateTableWithSearchResults(students);
            JOptionPane.showMessageDialog(StudentsPanel.this,
                    "Found " + students.size() + " student(s) matching: \"" + searchText + "\"", "Search Results",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showStudentForm(String title, Integer rowToUpdate) {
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

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 15, 15));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formPanel.setBackground(Color.WHITE);

        JTextField nameField = new JTextField();
        JTextField courseField = new JTextField();
        JTextField contactField = new JTextField();
        JTextField emailField = new JTextField();

        // Style form fields
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 14);
        nameField.setFont(fieldFont);
        courseField.setFont(fieldFont);
        contactField.setFont(fieldFont);
        emailField.setFont(fieldFont);

        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        courseField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        contactField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        emailField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));

        if (rowToUpdate != null) {
            nameField.setText(tableModel.getValueAt(rowToUpdate, 1).toString());
            courseField.setText(tableModel.getValueAt(rowToUpdate, 2).toString());
            contactField.setText(tableModel.getValueAt(rowToUpdate, 3).toString());
            emailField.setText(tableModel.getValueAt(rowToUpdate, 4).toString());
        }

        formPanel.add(createFormLabel("Name:*"));
        formPanel.add(nameField);
        formPanel.add(createFormLabel("Course:*"));
        formPanel.add(courseField);
        formPanel.add(createFormLabel("Contact:"));
        formPanel.add(contactField);
        formPanel.add(createFormLabel("Email:"));
        formPanel.add(emailField);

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
                if (nameField.getText().trim().isEmpty() || courseField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(formDialog,
                            "Please fill in all required fields (Name and Course).", "Validation Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Validate email format if provided
                String email = emailField.getText().trim();
                if (!email.isEmpty() && !isValidEmail(email)) {
                    JOptionPane.showMessageDialog(formDialog,
                            "Please enter a valid email address.", "Validation Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Student student = new Student();
                student.setName(nameField.getText().trim());
                student.setCourse(courseField.getText().trim());
                student.setContact(contactField.getText().trim());
                student.setEmail(email);

                boolean success;
                if (rowToUpdate == null) {
                    // Add new student
                    String studentId = generateStudentId();
                    student.setStudentId(studentId);
                    success = studentDAO.addStudent(student);
                } else {
                    // Update existing student
                    String studentId = tableModel.getValueAt(rowToUpdate, 0).toString();
                    student.setStudentId(studentId);
                    success = studentDAO.updateStudent(student);
                }

                if (success) {
                    formDialog.dispose();
                    loadStudentsFromDatabase();
                    JOptionPane.showMessageDialog(StudentsPanel.this,
                            "Student saved successfully!", "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(formDialog,
                            "Error saving student. Please try again.", "Database Error",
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

    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }

    private String generateStudentId() {
        List<Student> students = studentDAO.getAllStudents();
        int nextId = students.size() + 1;
        return "S" + String.format("%03d", nextId);
    }

    private void loadStudentsFromDatabase() {
        tableModel.setRowCount(0);

        List<Student> students = studentDAO.getAllStudents();
        for (Student student : students) {
            tableModel.addRow(new Object[]{
                    student.getStudentId(),
                    student.getName(),
                    student.getCourse(),
                    student.getContact(),
                    student.getEmail()
            });
        }
    }

    private void updateTableWithSearchResults(List<Student> students) {
        tableModel.setRowCount(0);

        for (Student student : students) {
            tableModel.addRow(new Object[]{
                    student.getStudentId(),
                    student.getName(),
                    student.getCourse(),
                    student.getContact(),
                    student.getEmail()
            });
        }
    }

    // Public method to refresh data from other panels
    public void refreshStudentsData() {
        loadStudentsFromDatabase();
    }
}
