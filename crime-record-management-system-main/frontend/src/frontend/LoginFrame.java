package frontend;

import backend.User;
import backend.UserDAO;
import backend.DatabaseConnection;
import backend.DataSeeder;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Login Frame - Entry point of the CRMS application.
 * Modern dark-themed login screen with animated elements.
 */
public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton signupButton;
    private int failedAttempts = 0;
    private static final int MAX_ATTEMPTS = 3;
    private boolean isLocked = false;
    private JLabel attemptsLabel;

    public LoginFrame() {
        // Initialize database
        DatabaseConnection.initializeDatabase();
        DataSeeder.seedData();

        setTitle("CRMS - Crime Record Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 620);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));
        mainPanel.setBackground(UIUtils.BG_DARK);

        // Left panel - Branding
        JPanel leftPanel = createBrandingPanel();
        // Right panel - Login Form
        JPanel rightPanel = createLoginPanel();

        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);

        setContentPane(mainPanel);
        setVisible(true);
    }

    private JPanel createBrandingPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Gradient background
                GradientPaint gp = new GradientPaint(0, 0, new Color(30, 58, 138), getWidth(), getHeight(), new Color(88, 28, 135));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                // Decorative circles
                g2d.setColor(new Color(255, 255, 255, 15));
                g2d.fillOval(-50, -50, 300, 300);
                g2d.fillOval(getWidth() - 150, getHeight() - 200, 250, 250);
                g2d.setColor(new Color(255, 255, 255, 10));
                g2d.fillOval(100, getHeight() - 100, 200, 200);
            }
        };
        panel.setLayout(new GridBagLayout());

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        // Shield icon
        JLabel iconLabel = new JLabel("\u26E8");
        iconLabel.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 72));
        iconLabel.setForeground(new Color(147, 197, 253));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("CRMS");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 42));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Crime Record Management System");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(191, 219, 254));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descLabel = new JLabel("<html><center>Secure & Efficient Crime<br>Record Management</center></html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descLabel.setForeground(new Color(148, 163, 184));
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(iconLabel);
        content.add(Box.createVerticalStrut(10));
        content.add(titleLabel);
        content.add(Box.createVerticalStrut(5));
        content.add(subtitleLabel);
        content.add(Box.createVerticalStrut(20));
        content.add(descLabel);

        panel.add(content);
        return panel;
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIUtils.BG_DARK);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(UIUtils.BG_DARK);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        // Header
        JLabel welcomeLabel = UIUtils.createLabel("Welcome Back", UIUtils.FONT_TITLE, UIUtils.TEXT_PRIMARY);
        welcomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subLabel = UIUtils.createLabel("Sign in to continue to CRMS", UIUtils.FONT_BODY, UIUtils.TEXT_SECONDARY);
        subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Username
        JLabel userLabel = UIUtils.createLabel("USERNAME", UIUtils.FONT_LABEL, UIUtils.TEXT_SECONDARY);
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameField = UIUtils.createTextField("Enter your username");
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        // Password
        JLabel passLabel = UIUtils.createLabel("PASSWORD", UIUtils.FONT_LABEL, UIUtils.TEXT_SECONDARY);
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField = UIUtils.createPasswordField("Enter your password");
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        // Login Button
        loginButton = UIUtils.createButton("Sign In", UIUtils.ACCENT_BLUE);
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginButton.addActionListener(e -> handleLogin());

        // Signup link
        JPanel signupPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        signupPanel.setBackground(UIUtils.BG_DARK);
        signupPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel noAccount = UIUtils.createLabel("Don't have an account? ", UIUtils.FONT_BODY, UIUtils.TEXT_SECONDARY);
        signupButton = new JButton("Sign Up");
        signupButton.setFont(UIUtils.FONT_BUTTON);
        signupButton.setForeground(UIUtils.ACCENT_BLUE);
        signupButton.setBackground(UIUtils.BG_DARK);
        signupButton.setBorderPainted(false);
        signupButton.setFocusPainted(false);
        signupButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        signupButton.addActionListener(e -> openSignup());

        signupPanel.add(noAccount);
        signupPanel.add(signupButton);

        // Default credential hint
        JPanel hintPanel = new JPanel();
        hintPanel.setLayout(new BoxLayout(hintPanel, BoxLayout.Y_AXIS));
        hintPanel.setBackground(new Color(30, 58, 138, 60));
        hintPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(59, 130, 246, 80), 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        hintPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        hintPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JLabel hintTitle = UIUtils.createLabel("\u24D8  Default Credentials", UIUtils.FONT_SMALL, UIUtils.ACCENT_BLUE);
        JLabel hintText = UIUtils.createLabel("Username: admin  |  Password: admin123", UIUtils.FONT_SMALL, UIUtils.TEXT_SECONDARY);
        hintPanel.add(hintTitle);
        hintPanel.add(hintText);

        // Build form
        formPanel.add(welcomeLabel);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(subLabel);
        formPanel.add(Box.createVerticalStrut(30));
        formPanel.add(userLabel);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(usernameField);
        formPanel.add(Box.createVerticalStrut(18));
        formPanel.add(passLabel);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(passwordField);
        formPanel.add(Box.createVerticalStrut(25));
        formPanel.add(loginButton);
        formPanel.add(Box.createVerticalStrut(8));

        // Attempts warning label
        attemptsLabel = UIUtils.createLabel("", UIUtils.FONT_SMALL, UIUtils.ACCENT_RED);
        attemptsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(attemptsLabel);

        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(signupPanel);
        formPanel.add(Box.createVerticalStrut(20));
        formPanel.add(hintPanel);

        panel.add(formPanel);
        return panel;
    }

    private String getFieldText(JTextField field, String placeholder) {
        String text = field.getText().trim();
        return text.equals(placeholder) ? "" : text;
    }

    private String getPasswordText(JPasswordField field, String placeholder) {
        String text = new String(field.getPassword());
        return text.equals(placeholder) ? "" : text;
    }

    private void handleLogin() {
        if (isLocked) {
            UIUtils.showMessage(this, "Account temporarily locked!\nPlease wait 30 seconds before trying again.", "Account Locked", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String username = getFieldText(usernameField, "Enter your username");
        String password = getPasswordText(passwordField, "Enter your password");

        if (username.isEmpty() || password.isEmpty()) {
            UIUtils.showMessage(this, "Please enter both username and password!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        loginButton.setEnabled(false);
        loginButton.setText("Signing in...");

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() {
                return UserDAO.login(username, password);
            }

            @Override
            protected void done() {
                try {
                    User user = get();
                    if (user != null) {
                        failedAttempts = 0;
                        dispose();
                        new MainDashboard(user);
                    } else {
                        failedAttempts++;
                        int remaining = MAX_ATTEMPTS - failedAttempts;

                        if (remaining <= 0) {
                            // Lock account for 30 seconds
                            isLocked = true;
                            attemptsLabel.setText("\u26A0 Account locked! Wait 30 seconds...");
                            loginButton.setEnabled(false);
                            loginButton.setText("Locked");

                            Timer lockTimer = new Timer(30000, ev -> {
                                isLocked = false;
                                failedAttempts = 0;
                                attemptsLabel.setText("");
                                loginButton.setEnabled(true);
                                loginButton.setText("Sign In");
                            });
                            lockTimer.setRepeats(false);
                            lockTimer.start();
                        } else {
                            attemptsLabel.setText("\u26A0 Invalid credentials! " + remaining + " attempt(s) remaining");
                            shakeWindow();
                            loginButton.setEnabled(true);
                            loginButton.setText("Sign In");
                        }
                    }
                } catch (Exception ex) {
                    UIUtils.showMessage(LoginFrame.this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    loginButton.setEnabled(true);
                    loginButton.setText("Sign In");
                }
            }
        };
        worker.execute();
    }

    /**
     * Shake the window on failed login for visual feedback.
     */
    private void shakeWindow() {
        final Point original = getLocation();
        Timer shakeTimer = new Timer(30, null);
        final int[] count = {0};
        shakeTimer.addActionListener(e -> {
            if (count[0] >= 10) {
                shakeTimer.stop();
                setLocation(original);
                return;
            }
            int dx = (count[0] % 2 == 0) ? 8 : -8;
            setLocation(original.x + dx, original.y);
            count[0]++;
        });
        shakeTimer.start();
    }

    private void openSignup() {
        dispose();
        new SignupFrame();
    }
}
