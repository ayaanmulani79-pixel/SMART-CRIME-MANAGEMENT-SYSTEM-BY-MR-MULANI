package frontend;

import backend.UserDAO;

import javax.swing.*;
import java.awt.*;

/**
 * Signup Frame - Registration screen for new users.
 */
public class SignupFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField fullNameField;
    private JTextField emailField;
    private JComboBox<String> roleCombo;
    private JButton signupButton;

    public SignupFrame() {
        setTitle("CRMS - Create Account");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 680);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));
        mainPanel.setBackground(UIUtils.BG_DARK);

        // Left panel - Branding
        JPanel leftPanel = createBrandingPanel();
        // Right panel - Signup Form
        JPanel rightPanel = createSignupPanel();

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

                GradientPaint gp = new GradientPaint(0, 0, new Color(88, 28, 135), getWidth(), getHeight(), new Color(30, 58, 138));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                g2d.setColor(new Color(255, 255, 255, 15));
                g2d.fillOval(getWidth() - 200, -80, 350, 350);
                g2d.fillOval(-100, getHeight() - 150, 300, 300);
            }
        };
        panel.setLayout(new GridBagLayout());

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel iconLabel = new JLabel("\u2726");
        iconLabel.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 64));
        iconLabel.setForeground(new Color(196, 181, 253));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("Join CRMS");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Create your officer account");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(196, 181, 253));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descLabel = new JLabel("<html><center>Register to access the Crime<br>Record Management System</center></html>");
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

    private JPanel createSignupPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIUtils.BG_DARK);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(UIUtils.BG_DARK);
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 50, 15, 50));

        // Header
        JLabel titleLabel = UIUtils.createLabel("Create Account", UIUtils.FONT_TITLE, UIUtils.TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subLabel = UIUtils.createLabel("Fill in your details to register", UIUtils.FONT_BODY, UIUtils.TEXT_SECONDARY);
        subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Full Name
        JLabel nameLabel = UIUtils.createLabel("FULL NAME", UIUtils.FONT_LABEL, UIUtils.TEXT_SECONDARY);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        fullNameField = UIUtils.createTextField("Enter your full name");
        fullNameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        fullNameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        // Email
        JLabel emailLabel = UIUtils.createLabel("EMAIL", UIUtils.FONT_LABEL, UIUtils.TEXT_SECONDARY);
        emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        emailField = UIUtils.createTextField("Enter your email");
        emailField.setAlignmentX(Component.LEFT_ALIGNMENT);
        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        // Username
        JLabel userLabel = UIUtils.createLabel("USERNAME", UIUtils.FONT_LABEL, UIUtils.TEXT_SECONDARY);
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameField = UIUtils.createTextField("Choose a username");
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        // Password row
        JPanel passRow = new JPanel(new GridLayout(1, 2, 15, 0));
        passRow.setBackground(UIUtils.BG_DARK);
        passRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        passRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JPanel passCol1 = new JPanel();
        passCol1.setLayout(new BoxLayout(passCol1, BoxLayout.Y_AXIS));
        passCol1.setBackground(UIUtils.BG_DARK);
        JLabel passLabel = UIUtils.createLabel("PASSWORD", UIUtils.FONT_LABEL, UIUtils.TEXT_SECONDARY);
        passwordField = UIUtils.createPasswordField("Password");
        passCol1.add(passLabel);
        passCol1.add(Box.createVerticalStrut(3));
        passCol1.add(passwordField);

        JPanel passCol2 = new JPanel();
        passCol2.setLayout(new BoxLayout(passCol2, BoxLayout.Y_AXIS));
        passCol2.setBackground(UIUtils.BG_DARK);
        JLabel confirmLabel = UIUtils.createLabel("CONFIRM PASSWORD", UIUtils.FONT_LABEL, UIUtils.TEXT_SECONDARY);
        confirmPasswordField = UIUtils.createPasswordField("Confirm");
        passCol2.add(confirmLabel);
        passCol2.add(Box.createVerticalStrut(3));
        passCol2.add(confirmPasswordField);

        passRow.add(passCol1);
        passRow.add(passCol2);

        // Role
        JLabel roleLabel = UIUtils.createLabel("ROLE", UIUtils.FONT_LABEL, UIUtils.TEXT_SECONDARY);
        roleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        roleCombo = UIUtils.createComboBox(new String[]{"OFFICER", "INSPECTOR", "SUB_INSPECTOR", "CONSTABLE", "ADMIN"});
        roleCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        roleCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        // Signup Button
        signupButton = UIUtils.createButton("Create Account", UIUtils.ACCENT_PURPLE);
        signupButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        signupButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        signupButton.addActionListener(e -> handleSignup());

        // Login link
        JPanel loginPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        loginPanel.setBackground(UIUtils.BG_DARK);
        loginPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hasAccount = UIUtils.createLabel("Already have an account? ", UIUtils.FONT_BODY, UIUtils.TEXT_SECONDARY);
        JButton loginBtn = new JButton("Sign In");
        loginBtn.setFont(UIUtils.FONT_BUTTON);
        loginBtn.setForeground(UIUtils.ACCENT_PURPLE);
        loginBtn.setBackground(UIUtils.BG_DARK);
        loginBtn.setBorderPainted(false);
        loginBtn.setFocusPainted(false);
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginBtn.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        loginPanel.add(hasAccount);
        loginPanel.add(loginBtn);

        // Build form
        formPanel.add(titleLabel);
        formPanel.add(Box.createVerticalStrut(3));
        formPanel.add(subLabel);
        formPanel.add(Box.createVerticalStrut(18));
        formPanel.add(nameLabel);
        formPanel.add(Box.createVerticalStrut(3));
        formPanel.add(fullNameField);
        formPanel.add(Box.createVerticalStrut(12));
        formPanel.add(emailLabel);
        formPanel.add(Box.createVerticalStrut(3));
        formPanel.add(emailField);
        formPanel.add(Box.createVerticalStrut(12));
        formPanel.add(userLabel);
        formPanel.add(Box.createVerticalStrut(3));
        formPanel.add(usernameField);
        formPanel.add(Box.createVerticalStrut(12));
        formPanel.add(passRow);
        formPanel.add(Box.createVerticalStrut(12));
        formPanel.add(roleLabel);
        formPanel.add(Box.createVerticalStrut(3));
        formPanel.add(roleCombo);
        formPanel.add(Box.createVerticalStrut(18));
        formPanel.add(signupButton);
        formPanel.add(Box.createVerticalStrut(12));
        formPanel.add(loginPanel);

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

    private void handleSignup() {
        String fullName = getFieldText(fullNameField, "Enter your full name");
        String email = getFieldText(emailField, "Enter your email");
        String username = getFieldText(usernameField, "Choose a username");
        String password = getPasswordText(passwordField, "Password");
        String confirmPassword = getPasswordText(confirmPasswordField, "Confirm");
        String role = (String) roleCombo.getSelectedItem();

        // Validation
        if (fullName.isEmpty() || email.isEmpty() || username.isEmpty() || password.isEmpty()) {
            UIUtils.showMessage(this, "Please fill in all fields!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (username.length() < 3) {
            UIUtils.showMessage(this, "Username must be at least 3 characters!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (password.length() < 6) {
            UIUtils.showMessage(this, "Password must be at least 6 characters!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            UIUtils.showMessage(this, "Passwords do not match!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            UIUtils.showMessage(this, "Please enter a valid email address!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        signupButton.setEnabled(false);
        signupButton.setText("Creating Account...");

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                if (UserDAO.usernameExists(username)) {
                    return null; // username exists
                }
                return UserDAO.signup(username, password, fullName, email, role);
            }

            @Override
            protected void done() {
                try {
                    Boolean result = get();
                    if (result == null) {
                        UIUtils.showMessage(SignupFrame.this, "Username already exists! Please choose another.", "Registration Error", JOptionPane.ERROR_MESSAGE);
                    } else if (result) {
                        UIUtils.showMessage(SignupFrame.this, "Account created successfully! Please login.", "Success", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                        new LoginFrame();
                    } else {
                        UIUtils.showMessage(SignupFrame.this, "Registration failed! Email may already be in use.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    UIUtils.showMessage(SignupFrame.this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
                signupButton.setEnabled(true);
                signupButton.setText("Create Account");
            }
        };
        worker.execute();
    }
}
