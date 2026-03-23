package frontend;

import backend.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.print.PrinterException;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Main Dashboard - Enhanced with advanced features:
 * - Statistics cards with live counts
 * - Advanced search & multi-filter panel
 * - Crime records table with CRUD + color coded rows
 * - Keyboard shortcuts (Ctrl+N, Ctrl+E, Ctrl+D, Ctrl+F, Ctrl+P, F5)
 * - Print support
 * - Session timeout (10 min)
 * - Audit logging
 */
public class MainDashboard extends JFrame {

    private User currentUser;
    private JTable recordsTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JPanel contentPanel;

    // Filter controls
    private JComboBox<String> filterType, filterStatus, filterSeverity;
    private JTextField filterDateFrom, filterDateTo;
    private boolean filtersVisible = false;
    private JPanel filterPanel;

    // Session timer & clock
    private Timer sessionTimer;
    private Timer clockTimer;
    private JLabel clockLabel;
    private JLabel recordCountLabel;
    private static final int SESSION_TIMEOUT = 600000; // 10 minutes

    public MainDashboard(User user) {
        this.currentUser = user;

        // Initialize audit log table
        AuditLog.initTable();
        AuditLog.log(user.getUsername(), "LOGIN", "User logged in");

        setTitle("CRMS Dashboard - " + user.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1200, 700));

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UIUtils.BG_DARK);

        // Top Navigation Bar
        mainPanel.add(createNavBar(), BorderLayout.NORTH);

        // Content Area
        contentPanel = new JPanel(new BorderLayout(0, 10));
        contentPanel.setBackground(UIUtils.BG_DARK);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        // Stats Row
        contentPanel.add(createStatsPanel(), BorderLayout.NORTH);

        // Main Table Area (with filter panel)
        JPanel centerPanel = new JPanel(new BorderLayout(0, 8));
        centerPanel.setBackground(UIUtils.BG_DARK);

        filterPanel = createFilterPanel();
        filterPanel.setVisible(false);
        centerPanel.add(filterPanel, BorderLayout.NORTH);
        centerPanel.add(createTablePanel(), BorderLayout.CENTER);

        contentPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);

        // Keyboard shortcuts
        setupKeyboardShortcuts();

        // Session timeout
        setupSessionTimer();

        setVisible(true);

        // Load data
        refreshData();
    }

    private void setupKeyboardShortcuts() {
        JRootPane rootPane = getRootPane();
        InputMap im = rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = rootPane.getActionMap();

        // Ctrl+N = Add new record
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), "addNew");
        am.put("addNew", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { openRecordDialog(null); }
        });

        // Ctrl+E = Edit selected
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_E, InputEvent.CTRL_DOWN_MASK), "editSel");
        am.put("editSel", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { editSelected(); }
        });

        // Ctrl+D = Delete selected
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_D, InputEvent.CTRL_DOWN_MASK), "delSel");
        am.put("delSel", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { deleteSelected(); }
        });

        // Ctrl+F = Focus search
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK), "focusSearch");
        am.put("focusSearch", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                searchField.requestFocusInWindow();
                searchField.selectAll();
            }
        });

        // Ctrl+P = Print
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_P, InputEvent.CTRL_DOWN_MASK), "printTable");
        am.put("printTable", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { printRecords(); }
        });

        // F5 = Refresh
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "refresh");
        am.put("refresh", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { refreshData(); }
        });
    }

    private void setupSessionTimer() {
        sessionTimer = new Timer(SESSION_TIMEOUT, e -> {
            sessionTimer.stop();
            UIUtils.showMessage(MainDashboard.this,
                "Session expired due to inactivity.\nPlease login again.",
                "Session Timeout", JOptionPane.WARNING_MESSAGE);
            AuditLog.log(currentUser.getUsername(), "SESSION_TIMEOUT", "Auto logged out");
            dispose();
            new LoginFrame();
        });
        sessionTimer.setRepeats(false);
        sessionTimer.start();

        // Reset timer on any mouse/key activity
        Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
            if (sessionTimer != null && sessionTimer.isRunning()) {
                sessionTimer.restart();
            }
        }, AWTEvent.MOUSE_EVENT_MASK | AWTEvent.KEY_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK);
    }

    private JPanel createNavBar() {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(UIUtils.BG_PANEL);
        nav.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UIUtils.BORDER),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));

        // Left - Logo & Title
        JPanel leftNav = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftNav.setBackground(UIUtils.BG_PANEL);

        JLabel logo = new JLabel("\u26E8 ");
        logo.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 24));
        logo.setForeground(UIUtils.ACCENT_BLUE);

        JLabel appName = UIUtils.createLabel("CRMS", new Font("Segoe UI", Font.BOLD, 20), UIUtils.TEXT_PRIMARY);
        JLabel separator = UIUtils.createLabel("  |  ", UIUtils.FONT_BODY, UIUtils.BORDER_LIGHT);
        JLabel pageName = UIUtils.createLabel("Dashboard", UIUtils.FONT_BODY, UIUtils.TEXT_SECONDARY);

        leftNav.add(logo);
        leftNav.add(appName);
        leftNav.add(separator);
        leftNav.add(pageName);

        // Right - User Info & Logout
        JPanel rightNav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightNav.setBackground(UIUtils.BG_PANEL);

        JLabel userIcon = new JLabel("\u25CF ");
        userIcon.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        userIcon.setForeground(UIUtils.ACCENT_GREEN);

        JLabel userName = UIUtils.createLabel(currentUser.getFullName() + " (" + currentUser.getRole() + ")", UIUtils.FONT_BODY, UIUtils.TEXT_PRIMARY);

        JButton logoutBtn = UIUtils.createButton("Logout", UIUtils.ACCENT_RED);
        logoutBtn.setPreferredSize(new Dimension(90, 32));
        logoutBtn.addActionListener(e -> {
            AuditLog.log(currentUser.getUsername(), "LOGOUT", "User logged out");
            dispose();
            new LoginFrame();
        });

        rightNav.add(userIcon);
        rightNav.add(userName);
        rightNav.add(Box.createHorizontalStrut(10));
        rightNav.add(logoutBtn);

        nav.add(leftNav, BorderLayout.WEST);
        nav.add(rightNav, BorderLayout.EAST);

        return nav;
    }

    private JPanel createStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 6, 10, 0));
        statsPanel.setBackground(UIUtils.BG_DARK);
        statsPanel.setPreferredSize(new Dimension(0, 95));

        int total = CrimeRecordDAO.getRecordCount();
        int investigation = CrimeRecordDAO.getCountByStatus("UNDER_INVESTIGATION");
        int arrested = CrimeRecordDAO.getCountByStatus("ARRESTED");
        int chargesheeted = CrimeRecordDAO.getCountByStatus("CHARGESHEETED");
        int registered = CrimeRecordDAO.getCountByStatus("REGISTERED");
        int closed = CrimeRecordDAO.getCountByStatus("CLOSED");

        statsPanel.add(UIUtils.createStatCard("TOTAL RECORDS", String.valueOf(total), UIUtils.ACCENT_BLUE));
        statsPanel.add(UIUtils.createStatCard("REGISTERED", String.valueOf(registered), UIUtils.ACCENT_CYAN));
        statsPanel.add(UIUtils.createStatCard("INVESTIGATING", String.valueOf(investigation), UIUtils.ACCENT_YELLOW));
        statsPanel.add(UIUtils.createStatCard("ARRESTED", String.valueOf(arrested), UIUtils.ACCENT_GREEN));
        statsPanel.add(UIUtils.createStatCard("CHARGESHEETED", String.valueOf(chargesheeted), UIUtils.ACCENT_ORANGE));
        statsPanel.add(UIUtils.createStatCard("CLOSED", String.valueOf(closed), UIUtils.TEXT_MUTED));

        return statsPanel;
    }

    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panel.setBackground(UIUtils.BG_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIUtils.BORDER, 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        // Crime Type filter
        panel.add(UIUtils.createLabel("Crime Type:", UIUtils.FONT_LABEL, UIUtils.TEXT_SECONDARY));
        List<String> types = CrimeRecordDAO.getDistinctCrimeTypes();
        types.add(0, "All");
        filterType = new JComboBox<>(types.toArray(new String[0]));
        filterType.setFont(UIUtils.FONT_SMALL);
        filterType.setBackground(UIUtils.BG_INPUT);
        filterType.setForeground(UIUtils.TEXT_PRIMARY);
        filterType.setPreferredSize(new Dimension(140, 30));
        panel.add(filterType);

        panel.add(Box.createHorizontalStrut(5));

        // Status filter
        panel.add(UIUtils.createLabel("Status:", UIUtils.FONT_LABEL, UIUtils.TEXT_SECONDARY));
        filterStatus = new JComboBox<>(new String[]{"All", "REGISTERED", "UNDER_INVESTIGATION", "ARRESTED", "CHARGESHEETED", "CLOSED"});
        filterStatus.setFont(UIUtils.FONT_SMALL);
        filterStatus.setBackground(UIUtils.BG_INPUT);
        filterStatus.setForeground(UIUtils.TEXT_PRIMARY);
        filterStatus.setPreferredSize(new Dimension(150, 30));
        panel.add(filterStatus);

        panel.add(Box.createHorizontalStrut(5));

        // Severity filter
        panel.add(UIUtils.createLabel("Severity:", UIUtils.FONT_LABEL, UIUtils.TEXT_SECONDARY));
        filterSeverity = new JComboBox<>(new String[]{"All", "LOW", "MEDIUM", "HIGH", "CRITICAL"});
        filterSeverity.setFont(UIUtils.FONT_SMALL);
        filterSeverity.setBackground(UIUtils.BG_INPUT);
        filterSeverity.setForeground(UIUtils.TEXT_PRIMARY);
        filterSeverity.setPreferredSize(new Dimension(110, 30));
        panel.add(filterSeverity);

        panel.add(Box.createHorizontalStrut(5));

        // Date From
        panel.add(UIUtils.createLabel("From:", UIUtils.FONT_LABEL, UIUtils.TEXT_SECONDARY));
        filterDateFrom = new JTextField(8);
        filterDateFrom.setFont(UIUtils.FONT_SMALL);
        filterDateFrom.setForeground(UIUtils.TEXT_PRIMARY);
        filterDateFrom.setBackground(UIUtils.BG_INPUT);
        filterDateFrom.setCaretColor(UIUtils.TEXT_PRIMARY);
        filterDateFrom.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIUtils.BORDER), BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        filterDateFrom.setToolTipText("YYYY-MM-DD");
        panel.add(filterDateFrom);

        // Date To
        panel.add(UIUtils.createLabel("To:", UIUtils.FONT_LABEL, UIUtils.TEXT_SECONDARY));
        filterDateTo = new JTextField(8);
        filterDateTo.setFont(UIUtils.FONT_SMALL);
        filterDateTo.setForeground(UIUtils.TEXT_PRIMARY);
        filterDateTo.setBackground(UIUtils.BG_INPUT);
        filterDateTo.setCaretColor(UIUtils.TEXT_PRIMARY);
        filterDateTo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIUtils.BORDER), BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        filterDateTo.setToolTipText("YYYY-MM-DD");
        panel.add(filterDateTo);

        panel.add(Box.createHorizontalStrut(5));

        // Apply filter button
        JButton applyBtn = UIUtils.createButton("Apply", UIUtils.ACCENT_BLUE);
        applyBtn.setPreferredSize(new Dimension(80, 30));
        applyBtn.addActionListener(e -> applyFilters());
        panel.add(applyBtn);

        // Clear filters button
        JButton clearBtn = UIUtils.createButton("Clear", UIUtils.BG_HOVER);
        clearBtn.setPreferredSize(new Dimension(80, 30));
        clearBtn.addActionListener(e -> clearFilters());
        panel.add(clearBtn);

        return panel;
    }

    private void applyFilters() {
        String type = (String) filterType.getSelectedItem();
        String status = (String) filterStatus.getSelectedItem();
        String severity = (String) filterSeverity.getSelectedItem();
        String dateFrom = filterDateFrom.getText().trim();
        String dateTo = filterDateTo.getText().trim();

        List<CrimeRecord> filtered = CrimeRecordDAO.filterRecords(type, status, severity, dateFrom, dateTo);
        loadRecords(filtered);
    }

    private void clearFilters() {
        filterType.setSelectedIndex(0);
        filterStatus.setSelectedIndex(0);
        filterSeverity.setSelectedIndex(0);
        filterDateFrom.setText("");
        filterDateTo.setText("");
        refreshData();
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout(0, 8));
        tablePanel.setBackground(UIUtils.BG_DARK);

        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout(15, 0));
        toolbar.setBackground(UIUtils.BG_DARK);
        toolbar.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));

        // Search + Filter Toggle
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchPanel.setBackground(UIUtils.BG_DARK);

        searchField = UIUtils.createTextField("Search records...");
        searchField.setPreferredSize(new Dimension(300, 34));
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String text = searchField.getText().trim();
                if (text.equals("Search records...")) text = "";
                if (!text.isEmpty()) {
                    loadRecords(CrimeRecordDAO.searchRecords(text));
                } else {
                    loadRecords(CrimeRecordDAO.getAllRecords());
                }
            }
        });

        JButton filterToggleBtn = UIUtils.createButton("\u2630 Filters", UIUtils.ACCENT_PURPLE);
        filterToggleBtn.setPreferredSize(new Dimension(100, 34));
        filterToggleBtn.addActionListener(e -> {
            filtersVisible = !filtersVisible;
            filterPanel.setVisible(filtersVisible);
            filterToggleBtn.setText(filtersVisible ? "\u2715 Filters" : "\u2630 Filters");
        });

        JButton refreshBtn = UIUtils.createButton("\u21BB Refresh", UIUtils.BG_HOVER);
        refreshBtn.setPreferredSize(new Dimension(95, 34));
        refreshBtn.setToolTipText("Refresh (F5)");
        refreshBtn.addActionListener(e -> refreshData());

        searchPanel.add(searchField);
        searchPanel.add(filterToggleBtn);
        searchPanel.add(refreshBtn);

        // Action Buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actionPanel.setBackground(UIUtils.BG_DARK);

        JButton addBtn = UIUtils.createButton("+ Add", UIUtils.ACCENT_GREEN);
        addBtn.setToolTipText("Add new record (Ctrl+N)");
        addBtn.setPreferredSize(new Dimension(85, 34));
        addBtn.addActionListener(e -> openRecordDialog(null));

        JButton editBtn = UIUtils.createButton("\u270E Edit", UIUtils.ACCENT_BLUE);
        editBtn.setToolTipText("Edit selected (Ctrl+E)");
        editBtn.setPreferredSize(new Dimension(85, 34));
        editBtn.addActionListener(e -> editSelected());

        JButton viewBtn = UIUtils.createButton("\u25B6 View", UIUtils.ACCENT_PURPLE);
        viewBtn.setPreferredSize(new Dimension(85, 34));
        viewBtn.addActionListener(e -> viewSelected());

        JButton deleteBtn = UIUtils.createButton("\u2716 Delete", UIUtils.ACCENT_RED);
        deleteBtn.setToolTipText("Delete selected (Ctrl+D)");
        deleteBtn.setPreferredSize(new Dimension(90, 34));
        deleteBtn.addActionListener(e -> deleteSelected());

        JButton printBtn = UIUtils.createButton("\u2399 Print", UIUtils.BG_HOVER);
        printBtn.setToolTipText("Print records (Ctrl+P)");
        printBtn.setPreferredSize(new Dimension(85, 34));
        printBtn.addActionListener(e -> printRecords());

        // Role-based access: disable buttons based on user role
        String role = currentUser.getRole() != null ? currentUser.getRole().toUpperCase() : "VIEWER";
        if (role.equals("VIEWER")) {
            addBtn.setEnabled(false);
            addBtn.setToolTipText("Add disabled (Viewer role)");
            editBtn.setEnabled(false);
            editBtn.setToolTipText("Edit disabled (Viewer role)");
            deleteBtn.setEnabled(false);
            deleteBtn.setToolTipText("Delete disabled (Viewer role)");
        } else if (role.equals("OFFICER")) {
            deleteBtn.setEnabled(false);
            deleteBtn.setToolTipText("Delete disabled (Officer role - Admin only)");
        }

        // CSV Export button
        JButton csvBtn = UIUtils.createButton("\u2913 CSV", UIUtils.ACCENT_CYAN);
        csvBtn.setToolTipText("Export to CSV");
        csvBtn.setPreferredSize(new Dimension(85, 34));
        csvBtn.addActionListener(e -> exportToCSV());

        // Stats button
        JButton statsBtn = UIUtils.createButton("\u2261 Stats", UIUtils.ACCENT_ORANGE);
        statsBtn.setToolTipText("View statistics summary");
        statsBtn.setPreferredSize(new Dimension(85, 34));
        statsBtn.addActionListener(e -> showStatisticsWindow());

        actionPanel.add(addBtn);
        actionPanel.add(editBtn);
        actionPanel.add(viewBtn);
        actionPanel.add(deleteBtn);
        actionPanel.add(printBtn);
        actionPanel.add(csvBtn);
        actionPanel.add(statsBtn);

        toolbar.add(searchPanel, BorderLayout.WEST);
        toolbar.add(actionPanel, BorderLayout.EAST);

        // Table
        String[] columns = {"ID", "FIR Number", "Crime Type", "Victim", "Suspect", "Location", "Date", "Status", "Severity", "Officer"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        recordsTable = new JTable(tableModel);
        recordsTable.setFont(UIUtils.FONT_BODY);
        recordsTable.setForeground(UIUtils.TEXT_PRIMARY);
        recordsTable.setBackground(UIUtils.BG_CARD);
        recordsTable.setSelectionBackground(new Color(59, 130, 246, 80));
        recordsTable.setSelectionForeground(Color.WHITE);
        recordsTable.setGridColor(UIUtils.BORDER);
        recordsTable.setRowHeight(36);
        recordsTable.setShowGrid(true);
        recordsTable.setIntercellSpacing(new Dimension(1, 1));
        recordsTable.getTableHeader().setReorderingAllowed(false);
        recordsTable.setAutoCreateRowSorter(true);  // Enable column sorting!

        // Custom header renderer
        JTableHeader header = recordsTable.getTableHeader();
        header.setFont(UIUtils.FONT_LABEL);
        header.setForeground(UIUtils.TEXT_SECONDARY);
        header.setBackground(UIUtils.BG_PANEL);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, UIUtils.ACCENT_BLUE));
        header.setPreferredSize(new Dimension(0, 40));
        header.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Custom cell renderer for alternating rows + colored status/severity + severity row highlight
        recordsTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (isSelected) {
                    c.setBackground(new Color(59, 130, 246, 80));
                    c.setForeground(Color.WHITE);
                } else {
                    // Get severity for row highlighting
                    int modelRow = table.convertRowIndexToModel(row);
                    Object sevVal = tableModel.getValueAt(modelRow, 8);
                    String severity = sevVal != null ? sevVal.toString() : "";

                    // Color-coded row backgrounds based on severity
                    switch (severity) {
                        case "CRITICAL":
                            c.setBackground(new Color(239, 68, 68, 25)); // subtle red
                            break;
                        case "HIGH":
                            c.setBackground(new Color(249, 115, 22, 20)); // subtle orange
                            break;
                        default:
                            c.setBackground(row % 2 == 0 ? UIUtils.BG_CARD : UIUtils.BG_PANEL);
                    }
                    c.setForeground(UIUtils.TEXT_PRIMARY);

                    // Status column coloring
                    if (column == 7 && value != null) {
                        c.setForeground(UIUtils.getStatusColor(value.toString()));
                        setFont(UIUtils.FONT_LABEL);
                    }
                    // Severity column coloring
                    if (column == 8 && value != null) {
                        c.setForeground(UIUtils.getSeverityColor(value.toString()));
                        setFont(UIUtils.FONT_LABEL);
                    }
                }

                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });

        // Column widths
        recordsTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        recordsTable.getColumnModel().getColumn(1).setPreferredWidth(110);
        recordsTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        recordsTable.getColumnModel().getColumn(3).setPreferredWidth(130);
        recordsTable.getColumnModel().getColumn(4).setPreferredWidth(130);
        recordsTable.getColumnModel().getColumn(5).setPreferredWidth(160);
        recordsTable.getColumnModel().getColumn(6).setPreferredWidth(90);
        recordsTable.getColumnModel().getColumn(7).setPreferredWidth(140);
        recordsTable.getColumnModel().getColumn(8).setPreferredWidth(80);
        recordsTable.getColumnModel().getColumn(9).setPreferredWidth(120);

        // Double-click to view + Right-click context menu
        recordsTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewSelected();
                }
            }
            public void mousePressed(MouseEvent e) { showContextMenu(e); }
            public void mouseReleased(MouseEvent e) { showContextMenu(e); }
        });

        JScrollPane scrollPane = new JScrollPane(recordsTable);
        scrollPane.setBackground(UIUtils.BG_DARK);
        scrollPane.getViewport().setBackground(UIUtils.BG_CARD);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIUtils.BORDER, 1));

        // Bottom status bar - Enhanced with live clock, user info, record count
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(UIUtils.BG_PANEL);
        statusBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, UIUtils.BORDER),
            BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
        statusBar.setPreferredSize(new Dimension(0, 30));

        JLabel shortcutHint = UIUtils.createLabel(
            "Shortcuts:  Ctrl+N Add  |  Ctrl+E Edit  |  Ctrl+D Delete  |  Ctrl+F Search  |  Ctrl+P Print  |  F5 Refresh",
            UIUtils.FONT_SMALL, UIUtils.TEXT_MUTED
        );
        statusBar.add(shortcutHint, BorderLayout.WEST);

        // Right side: connection + user + clock + record count
        JPanel statusRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        statusRight.setBackground(UIUtils.BG_PANEL);

        JLabel connLabel = UIUtils.createLabel("\u25CF Connected", UIUtils.FONT_SMALL, UIUtils.ACCENT_GREEN);
        JLabel userLabel = UIUtils.createLabel("\u25CB " + currentUser.getUsername(), UIUtils.FONT_SMALL, UIUtils.TEXT_SECONDARY);
        recordCountLabel = UIUtils.createLabel("Records: ...", UIUtils.FONT_SMALL, UIUtils.TEXT_SECONDARY);

        clockLabel = UIUtils.createLabel("", UIUtils.FONT_SMALL, UIUtils.TEXT_SECONDARY);
        updateClock();
        clockTimer = new Timer(1000, e -> updateClock());
        clockTimer.start();

        statusRight.add(connLabel);
        statusRight.add(userLabel);
        statusRight.add(recordCountLabel);
        statusRight.add(clockLabel);
        statusBar.add(statusRight, BorderLayout.EAST);

        tablePanel.add(toolbar, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        tablePanel.add(statusBar, BorderLayout.SOUTH);

        return tablePanel;
    }

    private void updateClock() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy  hh:mm:ss a");
        clockLabel.setText(sdf.format(new Date()));
    }

    private void refreshData() {
        loadRecords(CrimeRecordDAO.getAllRecords());
        updateStats();
        if (recordCountLabel != null) {
            recordCountLabel.setText("Records: " + tableModel.getRowCount());
        }
    }

    private void loadRecords(List<CrimeRecord> records) {
        tableModel.setRowCount(0);
        for (CrimeRecord r : records) {
            tableModel.addRow(new Object[]{
                r.getId(), r.getFirNumber(), r.getCrimeType(), r.getVictimName(),
                r.getSuspectName(), r.getLocation(), r.getCrimeDate(),
                r.getStatus(), r.getSeverity(), r.getOfficerName()
            });
        }
    }

    private void updateStats() {
        // Remove old stats panel and rebuild
        contentPanel.remove(0);
        contentPanel.add(createStatsPanel(), BorderLayout.NORTH, 0);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void printRecords() {
        try {
            boolean printed = recordsTable.print(
                JTable.PrintMode.FIT_WIDTH,
                new java.text.MessageFormat("Crime Record Management System - Records Report"),
                new java.text.MessageFormat("Page {0} | Printed by: " + currentUser.getFullName())
            );
            if (printed) {
                AuditLog.log(currentUser.getUsername(), "PRINT", "Printed records table");
            }
        } catch (PrinterException e) {
            UIUtils.showMessage(this, "Print failed: " + e.getMessage(), "Print Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewSelected() {
        int row = recordsTable.getSelectedRow();
        if (row == -1) {
            UIUtils.showMessage(this, "Please select a record to view!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = recordsTable.convertRowIndexToModel(row);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        CrimeRecord record = CrimeRecordDAO.getRecordById(id);
        if (record != null) {
            AuditLog.log(currentUser.getUsername(), "VIEW", "Viewed FIR: " + record.getFirNumber());
            showRecordDetails(record);
        }
    }

    private void editSelected() {
        int row = recordsTable.getSelectedRow();
        if (row == -1) {
            UIUtils.showMessage(this, "Please select a record to edit!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = recordsTable.convertRowIndexToModel(row);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        CrimeRecord record = CrimeRecordDAO.getRecordById(id);
        if (record != null) {
            openRecordDialog(record);
        }
    }

    private void deleteSelected() {
        int row = recordsTable.getSelectedRow();
        if (row == -1) {
            UIUtils.showMessage(this, "Please select a record to delete!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = recordsTable.convertRowIndexToModel(row);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        String fir = (String) tableModel.getValueAt(modelRow, 1);

        int confirm = UIUtils.showConfirm(this, "Are you sure you want to delete record " + fir + "?", "Confirm Delete");
        if (confirm == JOptionPane.YES_OPTION) {
            if (CrimeRecordDAO.deleteRecord(id)) {
                AuditLog.log(currentUser.getUsername(), "DELETE", "Deleted FIR: " + fir);
                UIUtils.showMessage(this, "Record deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                UIUtils.showMessage(this, "Failed to delete record!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showRecordDetails(CrimeRecord r) {
        JDialog dialog = new JDialog(this, "Crime Record Details - " + r.getFirNumber(), true);
        dialog.setSize(620, 680);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UIUtils.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // Title
        JLabel title = UIUtils.createLabel("Case Details: " + r.getFirNumber(), UIUtils.FONT_SUBTITLE, UIUtils.ACCENT_BLUE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(15));

        // Status & Severity badges
        JPanel badges = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        badges.setBackground(UIUtils.BG_DARK);
        badges.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel statusBadge = new JLabel(" " + r.getStatus() + " ");
        statusBadge.setFont(UIUtils.FONT_LABEL);
        statusBadge.setForeground(Color.WHITE);
        statusBadge.setOpaque(true);
        statusBadge.setBackground(UIUtils.getStatusColor(r.getStatus()));
        statusBadge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        JLabel sevBadge = new JLabel(" " + r.getSeverity() + " ");
        sevBadge.setFont(UIUtils.FONT_LABEL);
        sevBadge.setForeground(Color.WHITE);
        sevBadge.setOpaque(true);
        sevBadge.setBackground(UIUtils.getSeverityColor(r.getSeverity()));
        sevBadge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        badges.add(statusBadge);
        badges.add(sevBadge);
        panel.add(badges);
        panel.add(Box.createVerticalStrut(15));

        // Details grid
        addDetailRow(panel, "Crime Type", r.getCrimeType());
        addDetailRow(panel, "Description", r.getDescription());
        addDetailRow(panel, "Location", r.getLocation());
        addDetailRow(panel, "Crime Date", r.getCrimeDate());
        addDetailRow(panel, "Victim Name", r.getVictimName());
        addDetailRow(panel, "Victim Contact", r.getVictimContact());
        addDetailRow(panel, "Suspect Name", r.getSuspectName());
        addDetailRow(panel, "Suspect Description", r.getSuspectDescription());
        addDetailRow(panel, "Officer Assigned", r.getOfficerName());
        addDetailRow(panel, "Reported By", r.getReportedBy());
        addDetailRow(panel, "Created At", r.getCreatedAt());
        addDetailRow(panel, "Updated At", r.getUpdatedAt());

        panel.add(Box.createVerticalStrut(15));

        JButton closeBtn = UIUtils.createButton("Close", UIUtils.ACCENT_BLUE);
        closeBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        closeBtn.addActionListener(e -> dialog.dispose());
        panel.add(closeBtn);

        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.setBackground(UIUtils.BG_DARK);
        scrollPane.getViewport().setBackground(UIUtils.BG_DARK);
        scrollPane.setBorder(null);

        dialog.setContentPane(scrollPane);
        dialog.setVisible(true);
    }

    private void addDetailRow(JPanel panel, String label, String value) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBackground(UIUtils.BG_DARK);
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UIUtils.BORDER),
            BorderFactory.createEmptyBorder(8, 0, 8, 0)
        ));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

        JLabel labelComp = UIUtils.createLabel(label + ":", UIUtils.FONT_LABEL, UIUtils.TEXT_SECONDARY);
        labelComp.setPreferredSize(new Dimension(150, 25));

        JLabel valueComp = UIUtils.createLabel(value != null ? value : "N/A", UIUtils.FONT_BODY, UIUtils.TEXT_PRIMARY);

        row.add(labelComp, BorderLayout.WEST);
        row.add(valueComp, BorderLayout.CENTER);
        panel.add(row);
    }

    private void openRecordDialog(CrimeRecord existing) {
        boolean isEdit = existing != null;
        JDialog dialog = new JDialog(this, isEdit ? "Edit Crime Record" : "Add New Crime Record", true);
        dialog.setSize(650, 720);
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(UIUtils.BG_DARK);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = UIUtils.createLabel(
            isEdit ? "Edit Crime Record" : "Register New Crime",
            UIUtils.FONT_SUBTITLE, UIUtils.ACCENT_BLUE
        );
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(title);
        formPanel.add(Box.createVerticalStrut(15));

        // Form fields
        JTextField firField = createFormField(formPanel, "FIR Number", isEdit ? existing.getFirNumber() : "");
        JComboBox<String> crimeTypeCombo = createFormCombo(formPanel, "Crime Type",
            new String[]{"Theft", "Burglary", "Assault", "Fraud", "Murder", "Robbery", "Kidnapping",
                "Drug Trafficking", "Domestic Violence", "Cybercrime", "Vehicle Theft", "Chain Snatching",
                "Cheating", "Eve Teasing", "Extortion", "Forgery", "Hit and Run", "Arson",
                "Pickpocketing", "Attempt to Murder", "Stalking", "Missing Person", "Vandalism",
                "Bribery", "Smuggling", "Other"});
        if (isEdit) crimeTypeCombo.setSelectedItem(existing.getCrimeType());

        JTextField victimField = createFormField(formPanel, "Victim Name", isEdit ? existing.getVictimName() : "");
        JTextField victimContactField = createFormField(formPanel, "Victim Contact", isEdit ? existing.getVictimContact() : "");
        JTextField suspectField = createFormField(formPanel, "Suspect Name", isEdit ? existing.getSuspectName() : "");
        JTextField locationField = createFormField(formPanel, "Location", isEdit ? existing.getLocation() : "");
        JTextField dateField = createFormField(formPanel, "Crime Date (YYYY-MM-DD)", isEdit ? existing.getCrimeDate() : "");
        JTextField officerField = createFormField(formPanel, "Officer Assigned", isEdit ? existing.getOfficerName() : currentUser.getFullName());
        JTextField reportedByField = createFormField(formPanel, "Reported By", isEdit ? existing.getReportedBy() : "");

        JComboBox<String> statusCombo = createFormCombo(formPanel, "Status",
            new String[]{"REGISTERED", "UNDER_INVESTIGATION", "ARRESTED", "CHARGESHEETED", "CLOSED"});
        if (isEdit) statusCombo.setSelectedItem(existing.getStatus());

        JComboBox<String> severityCombo = createFormCombo(formPanel, "Severity",
            new String[]{"LOW", "MEDIUM", "HIGH", "CRITICAL"});
        if (isEdit) severityCombo.setSelectedItem(existing.getSeverity());

        // Description text area
        JLabel descLabel = UIUtils.createLabel("Description", UIUtils.FONT_LABEL, UIUtils.TEXT_SECONDARY);
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(descLabel);
        formPanel.add(Box.createVerticalStrut(3));

        JTextArea descArea = UIUtils.createTextArea(3, 30);
        if (isEdit && existing.getDescription() != null) descArea.setText(existing.getDescription());
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        descScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        descScroll.setBorder(BorderFactory.createLineBorder(UIUtils.BORDER, 1));
        formPanel.add(descScroll);
        formPanel.add(Box.createVerticalStrut(8));

        // Suspect description
        JLabel suspDescLabel = UIUtils.createLabel("Suspect Description", UIUtils.FONT_LABEL, UIUtils.TEXT_SECONDARY);
        suspDescLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(suspDescLabel);
        formPanel.add(Box.createVerticalStrut(3));

        JTextArea suspDescArea = UIUtils.createTextArea(2, 30);
        if (isEdit && existing.getSuspectDescription() != null) suspDescArea.setText(existing.getSuspectDescription());
        JScrollPane suspDescScroll = new JScrollPane(suspDescArea);
        suspDescScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        suspDescScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        suspDescScroll.setBorder(BorderFactory.createLineBorder(UIUtils.BORDER, 1));
        formPanel.add(suspDescScroll);
        formPanel.add(Box.createVerticalStrut(15));

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setBackground(UIUtils.BG_DARK);
        btnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton saveBtn = UIUtils.createButton(isEdit ? "Update Record" : "Save Record", UIUtils.ACCENT_GREEN);
        JButton cancelBtn = UIUtils.createButton("Cancel", UIUtils.BG_HOVER);

        cancelBtn.addActionListener(e -> dialog.dispose());
        saveBtn.addActionListener(e -> {
            CrimeRecord record = isEdit ? existing : new CrimeRecord();
            record.setFirNumber(firField.getText().trim());
            record.setCrimeType((String) crimeTypeCombo.getSelectedItem());
            record.setDescription(descArea.getText().trim());
            record.setVictimName(victimField.getText().trim());
            record.setVictimContact(victimContactField.getText().trim());
            record.setSuspectName(suspectField.getText().trim());
            record.setSuspectDescription(suspDescArea.getText().trim());
            record.setLocation(locationField.getText().trim());
            record.setCrimeDate(dateField.getText().trim());
            record.setStatus((String) statusCombo.getSelectedItem());
            record.setSeverity((String) severityCombo.getSelectedItem());
            record.setOfficerName(officerField.getText().trim());
            record.setReportedBy(reportedByField.getText().trim());

            if (record.getFirNumber().isEmpty()) {
                UIUtils.showMessage(dialog, "FIR Number is required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean success;
            if (isEdit) {
                success = CrimeRecordDAO.updateRecord(record);
                if (success) AuditLog.log(currentUser.getUsername(), "UPDATE", "Updated FIR: " + record.getFirNumber());
            } else {
                success = CrimeRecordDAO.addRecord(record);
                if (success) AuditLog.log(currentUser.getUsername(), "ADD", "Added FIR: " + record.getFirNumber());
            }

            if (success) {
                UIUtils.showMessage(dialog, isEdit ? "Record updated!" : "Record added!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                refreshData();
            } else {
                UIUtils.showMessage(dialog, "Operation failed! FIR number may be duplicate.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);
        formPanel.add(btnPanel);

        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBackground(UIUtils.BG_DARK);
        scrollPane.getViewport().setBackground(UIUtils.BG_DARK);
        scrollPane.setBorder(null);

        dialog.setContentPane(scrollPane);
        dialog.setVisible(true);
    }

    private JTextField createFormField(JPanel parent, String label, String value) {
        JLabel l = UIUtils.createLabel(label, UIUtils.FONT_LABEL, UIUtils.TEXT_SECONDARY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(l);
        parent.add(Box.createVerticalStrut(3));

        JTextField field = new JTextField(value != null ? value : "");
        field.setFont(UIUtils.FONT_BODY);
        field.setForeground(UIUtils.TEXT_PRIMARY);
        field.setBackground(UIUtils.BG_INPUT);
        field.setCaretColor(UIUtils.TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIUtils.BORDER, 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        parent.add(field);
        parent.add(Box.createVerticalStrut(8));
        return field;
    }

    private JComboBox<String> createFormCombo(JPanel parent, String label, String[] items) {
        JLabel l = UIUtils.createLabel(label, UIUtils.FONT_LABEL, UIUtils.TEXT_SECONDARY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(l);
        parent.add(Box.createVerticalStrut(3));

        JComboBox<String> combo = UIUtils.createComboBox(items);
        combo.setAlignmentX(Component.LEFT_ALIGNMENT);
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        parent.add(combo);
        parent.add(Box.createVerticalStrut(8));
        return combo;
    }

    // ===== RIGHT-CLICK CONTEXT MENU =====
    private void showContextMenu(MouseEvent e) {
        if (!e.isPopupTrigger()) return;
        int row = recordsTable.rowAtPoint(e.getPoint());
        if (row >= 0) {
            recordsTable.setRowSelectionInterval(row, row);

            JPopupMenu menu = new JPopupMenu();
            menu.setBackground(UIUtils.BG_CARD);
            menu.setBorder(BorderFactory.createLineBorder(UIUtils.BORDER));

            JMenuItem viewItem = createMenuItem("\u25B6  View Details", UIUtils.ACCENT_BLUE);
            viewItem.addActionListener(a -> viewSelected());
            menu.add(viewItem);

            JMenuItem editItem = createMenuItem("\u270E  Edit Record", UIUtils.ACCENT_GREEN);
            editItem.addActionListener(a -> editSelected());
            String role = currentUser.getRole() != null ? currentUser.getRole().toUpperCase() : "VIEWER";
            if (role.equals("VIEWER")) editItem.setEnabled(false);
            menu.add(editItem);

            JMenuItem deleteItem = createMenuItem("\u2716  Delete Record", UIUtils.ACCENT_RED);
            deleteItem.addActionListener(a -> deleteSelected());
            if (role.equals("VIEWER") || role.equals("OFFICER")) deleteItem.setEnabled(false);
            menu.add(deleteItem);

            menu.addSeparator();

            // Copy FIR Number
            int modelRow = recordsTable.convertRowIndexToModel(row);
            String fir = (String) tableModel.getValueAt(modelRow, 1);
            JMenuItem copyItem = createMenuItem("\u2398  Copy FIR: " + fir, UIUtils.TEXT_SECONDARY);
            copyItem.addActionListener(a -> {
                java.awt.datatransfer.StringSelection sel = new java.awt.datatransfer.StringSelection(fir);
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(sel, null);
            });
            menu.add(copyItem);

            menu.show(recordsTable, e.getX(), e.getY());
        }
    }

    private JMenuItem createMenuItem(String text, Color fg) {
        JMenuItem item = new JMenuItem(text);
        item.setFont(UIUtils.FONT_BODY);
        item.setForeground(fg);
        item.setBackground(UIUtils.BG_CARD);
        item.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        return item;
    }

    // ===== CSV EXPORT =====
    private void exportToCSV() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Records to CSV");
        chooser.setSelectedFile(new java.io.File("CRMS_Export_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".csv"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (FileWriter fw = new FileWriter(chooser.getSelectedFile())) {
                // Header
                fw.write("ID,FIR Number,Crime Type,Victim,Suspect,Location,Date,Status,Severity,Officer\n");

                // Data rows
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    StringBuilder sb = new StringBuilder();
                    for (int j = 0; j < tableModel.getColumnCount(); j++) {
                        if (j > 0) sb.append(",");
                        Object val = tableModel.getValueAt(i, j);
                        String cell = val != null ? val.toString().replace(",", " ").replace("\n", " ") : "";
                        sb.append("\"" + cell + "\"");
                    }
                    fw.write(sb.toString() + "\n");
                }

                AuditLog.log(currentUser.getUsername(), "EXPORT_CSV", "Exported " + tableModel.getRowCount() + " records");
                UIUtils.showMessage(this, "CSV exported successfully!\n" + chooser.getSelectedFile().getAbsolutePath(), "Export Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                UIUtils.showMessage(this, "Export failed: " + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ===== STATISTICS SUMMARY WINDOW =====
    private void showStatisticsWindow() {
        JDialog dialog = new JDialog(this, "Crime Statistics Summary", true);
        dialog.setSize(700, 650);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UIUtils.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // Title
        JLabel title = UIUtils.createLabel("\u2261  Crime Statistics Summary", UIUtils.FONT_TITLE, UIUtils.ACCENT_BLUE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(5));
        JLabel dateLabel = UIUtils.createLabel("Generated: " + new SimpleDateFormat("dd-MM-yyyy hh:mm a").format(new Date()), UIUtils.FONT_SMALL, UIUtils.TEXT_MUTED);
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(dateLabel);
        panel.add(Box.createVerticalStrut(20));

        // === Overview Section ===
        addSectionHeader(panel, "Overview");
        int total = CrimeRecordDAO.getRecordCount();
        int registered = CrimeRecordDAO.getCountByStatus("REGISTERED");
        int investigation = CrimeRecordDAO.getCountByStatus("UNDER_INVESTIGATION");
        int arrested = CrimeRecordDAO.getCountByStatus("ARRESTED");
        int chargesheeted = CrimeRecordDAO.getCountByStatus("CHARGESHEETED");
        int closed = CrimeRecordDAO.getCountByStatus("CLOSED");

        addStatRow(panel, "Total Records", String.valueOf(total), UIUtils.ACCENT_BLUE);
        addStatRow(panel, "Registered", String.valueOf(registered), UIUtils.ACCENT_CYAN);
        addStatRow(panel, "Under Investigation", String.valueOf(investigation), UIUtils.ACCENT_YELLOW);
        addStatRow(panel, "Arrested", String.valueOf(arrested), UIUtils.ACCENT_GREEN);
        addStatRow(panel, "Chargesheeted", String.valueOf(chargesheeted), UIUtils.ACCENT_ORANGE);
        addStatRow(panel, "Closed", String.valueOf(closed), UIUtils.TEXT_MUTED);

        double solvedRate = total > 0 ? ((closed + arrested + chargesheeted) * 100.0 / total) : 0;
        addStatRow(panel, "Resolution Rate", String.format("%.1f%%", solvedRate), UIUtils.ACCENT_GREEN);

        panel.add(Box.createVerticalStrut(15));

        // === Severity Breakdown ===
        addSectionHeader(panel, "Severity Breakdown");
        int low = CrimeRecordDAO.getCountBySeverity("LOW");
        int medium = CrimeRecordDAO.getCountBySeverity("MEDIUM");
        int high = CrimeRecordDAO.getCountBySeverity("HIGH");
        int critical = CrimeRecordDAO.getCountBySeverity("CRITICAL");

        addStatRow(panel, "LOW", low + " (" + pct(low, total) + ")", UIUtils.ACCENT_GREEN);
        addStatRow(panel, "MEDIUM", medium + " (" + pct(medium, total) + ")", UIUtils.ACCENT_YELLOW);
        addStatRow(panel, "HIGH", high + " (" + pct(high, total) + ")", UIUtils.ACCENT_ORANGE);
        addStatRow(panel, "CRITICAL", critical + " (" + pct(critical, total) + ")", UIUtils.ACCENT_RED);

        panel.add(Box.createVerticalStrut(15));

        // === Crime Type Distribution ===
        addSectionHeader(panel, "Crime Type Distribution");
        List<String[]> typeCounts = CrimeRecordDAO.getCrimeTypeCounts();
        for (String[] tc : typeCounts) {
            String barLabel = tc[0];
            int count = Integer.parseInt(tc[1]);
            addStatBarRow(panel, barLabel, count, total);
        }

        panel.add(Box.createVerticalStrut(20));

        JButton closeBtn = UIUtils.createButton("Close", UIUtils.ACCENT_BLUE);
        closeBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        closeBtn.addActionListener(e -> dialog.dispose());
        panel.add(closeBtn);

        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.setBackground(UIUtils.BG_DARK);
        scrollPane.getViewport().setBackground(UIUtils.BG_DARK);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(10);

        dialog.setContentPane(scrollPane);
        AuditLog.log(currentUser.getUsername(), "VIEW_STATS", "Viewed statistics summary");
        dialog.setVisible(true);
    }

    private String pct(int count, int total) {
        if (total == 0) return "0%";
        return String.format("%.1f%%", count * 100.0 / total);
    }

    private void addSectionHeader(JPanel panel, String text) {
        JLabel header = UIUtils.createLabel(text, UIUtils.FONT_SUBTITLE, UIUtils.TEXT_PRIMARY);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UIUtils.BORDER),
            BorderFactory.createEmptyBorder(0, 0, 5, 0)
        ));
        panel.add(header);
        panel.add(Box.createVerticalStrut(8));
    }

    private void addStatRow(JPanel panel, String label, String value, Color color) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBackground(UIUtils.BG_DARK);
        row.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel l = UIUtils.createLabel(label, UIUtils.FONT_BODY, UIUtils.TEXT_SECONDARY);
        JLabel v = UIUtils.createLabel(value, UIUtils.FONT_LABEL, color);
        v.setHorizontalAlignment(SwingConstants.RIGHT);

        row.add(l, BorderLayout.WEST);
        row.add(v, BorderLayout.EAST);
        panel.add(row);
    }

    private void addStatBarRow(JPanel panel, String label, int count, int total) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBackground(UIUtils.BG_DARK);
        row.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JLabel l = UIUtils.createLabel(label, UIUtils.FONT_SMALL, UIUtils.TEXT_SECONDARY);
        l.setPreferredSize(new Dimension(160, 20));

        // Visual bar
        int barWidth = total > 0 ? (int) (count * 200.0 / total) : 0;
        JPanel barPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        barPanel.setBackground(UIUtils.BG_DARK);

        JPanel bar = new JPanel();
        bar.setBackground(UIUtils.ACCENT_BLUE);
        bar.setPreferredSize(new Dimension(Math.max(barWidth, 4), 14));

        JLabel countLabel = UIUtils.createLabel(count + " (" + pct(count, total) + ")", UIUtils.FONT_SMALL, UIUtils.TEXT_MUTED);

        barPanel.add(bar);
        barPanel.add(countLabel);

        row.add(l, BorderLayout.WEST);
        row.add(barPanel, BorderLayout.CENTER);
        panel.add(row);
    }
}
