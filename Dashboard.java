package library.management.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Dashboard extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private BooksPanel booksPanel;
    private StudentsPanel studentsPanel;
    private TransactionsPanel transactionsPanel;
    private ReportsPanel reportsPanel;

    public Dashboard() {
        initComponents();
        setupLayout();
        setupListeners();
    }

    private void initComponents() {
        setTitle("Library Management System - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Initialize panels
        booksPanel = new BooksPanel();
        studentsPanel = new StudentsPanel();
        transactionsPanel = new TransactionsPanel();
        reportsPanel = new ReportsPanel();
    }

    private void setupLayout() {
        // Create sidebar
        JPanel sidebar = createSidebar();

        // Add panels to card layout
        mainPanel.add(booksPanel, "BOOKS");
        mainPanel.add(studentsPanel, "STUDENTS");
        mainPanel.add(transactionsPanel, "TRANSACTIONS");
        mainPanel.add(reportsPanel, "REPORTS");

        // Main layout
        setLayout(new BorderLayout());
        add(sidebar, BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(50, 50, 50));
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JLabel titleLabel = new JLabel("Library System");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Navigation buttons
        String[] navItems = {"Books Management", "Students Management",
                "Transactions", "Reports", "Logout"};
        String[] panelNames = {"BOOKS", "STUDENTS", "TRANSACTIONS", "REPORTS", "LOGOUT"};

        sidebar.add(titleLabel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 30)));

        for (int i = 0; i < navItems.length; i++) {
            JButton navButton = createNavButton(navItems[i], panelNames[i]);
            sidebar.add(navButton);
            sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        return sidebar;
    }

    private JButton createNavButton(String text, String panelName) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(180, 40));
        button.setBackground(new Color(70, 130, 180));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));

        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(100, 149, 237));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(70, 130, 180));
            }
        });

        button.setActionCommand(panelName);
        return button;
    }

    private void setupListeners() {
        // Add action listeners to all buttons in sidebar
        Component[] components = ((JPanel)getContentPane().getComponent(0)).getComponents();
        for (Component comp : components) {
            if (comp instanceof JButton) {
                ((JButton)comp).addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        String command = e.getActionCommand();
                        if (command.equals("LOGOUT")) {
                            int confirm = JOptionPane.showConfirmDialog(Dashboard.this,
                                    "Are you sure you want to logout?", "Confirm Logout",
                                    JOptionPane.YES_NO_OPTION);
                            if (confirm == JOptionPane.YES_OPTION) {
                                new LoginScreen().setVisible(true);
                                dispose();
                            }
                        } else {
                            cardLayout.show(mainPanel, command);
                        }
                    }
                });
            }
        }
    }
}
