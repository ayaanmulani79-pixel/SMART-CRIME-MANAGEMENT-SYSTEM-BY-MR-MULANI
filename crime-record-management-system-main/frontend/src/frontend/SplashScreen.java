package frontend;

import javax.swing.*;
import java.awt.*;

/**
 * Animated Splash Screen shown on application startup.
 * Professional loading screen with progress bar.
 */
public class SplashScreen extends JWindow {

    private JProgressBar progressBar;
    private JLabel statusLabel;

    public SplashScreen() {
        setSize(520, 340);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Gradient background
                GradientPaint gp = new GradientPaint(0, 0, new Color(15, 23, 42), getWidth(), getHeight(), new Color(30, 58, 138));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                // Decorative circles
                g2d.setColor(new Color(59, 130, 246, 20));
                g2d.fillOval(-60, -60, 250, 250);
                g2d.fillOval(getWidth() - 120, getHeight() - 150, 220, 220);
                g2d.setColor(new Color(139, 92, 246, 15));
                g2d.fillOval(200, -30, 180, 180);

                // Border
                g2d.setColor(new Color(59, 130, 246, 60));
                g2d.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
            }
        };
        panel.setLayout(null);

        // Shield icon
        JLabel icon = new JLabel("\u26E8", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 56));
        icon.setForeground(new Color(96, 165, 250));
        icon.setBounds(0, 40, 520, 60);
        panel.add(icon);

        // Title
        JLabel title = new JLabel("CRMS", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 40));
        title.setForeground(Color.WHITE);
        title.setBounds(0, 105, 520, 50);
        panel.add(title);

        // Subtitle
        JLabel subtitle = new JLabel("Crime Record Management System", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(148, 163, 184));
        subtitle.setBounds(0, 155, 520, 25);
        panel.add(subtitle);

        // Version
        JLabel version = new JLabel("v2.0  |  Powered by Java & MySQL", SwingConstants.CENTER);
        version.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        version.setForeground(new Color(100, 116, 139));
        version.setBounds(0, 185, 520, 20);
        panel.add(version);

        // Status label
        statusLabel = new JLabel("Initializing...", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(148, 163, 184));
        statusLabel.setBounds(30, 250, 460, 20);
        panel.add(statusLabel);

        // Progress bar
        progressBar = new JProgressBar(0, 100);
        progressBar.setBounds(30, 275, 460, 8);
        progressBar.setBorderPainted(false);
        progressBar.setBackground(new Color(30, 41, 59));
        progressBar.setForeground(new Color(59, 130, 246));
        progressBar.setStringPainted(false);
        panel.add(progressBar);

        // Copyright
        JLabel copyright = new JLabel("\u00A9 2026 CRMS. All rights reserved.", SwingConstants.CENTER);
        copyright.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        copyright.setForeground(new Color(71, 85, 105));
        copyright.setBounds(0, 300, 520, 20);
        panel.add(copyright);

        setContentPane(panel);
    }

    /**
     * Show splash with animated progress then launch the login screen.
     */
    public void showSplash() {
        setVisible(true);

        new Thread(() -> {
            String[] steps = {
                "Loading modules...",
                "Connecting to database...",
                "Initializing tables...",
                "Loading crime records...",
                "Preparing user interface...",
                "Starting application..."
            };

            try {
                for (int i = 0; i < steps.length; i++) {
                    final int step = i;
                    final int target = (i + 1) * 100 / steps.length;
                    final int start = i * 100 / steps.length;

                    SwingUtilities.invokeLater(() -> statusLabel.setText(steps[step]));

                    // Smooth progress animation
                    for (int p = start; p <= target; p++) {
                        final int progress = p;
                        SwingUtilities.invokeLater(() -> progressBar.setValue(progress));
                        Thread.sleep(20);
                    }
                    Thread.sleep(200);
                }

                // Done - open login
                SwingUtilities.invokeLater(() -> {
                    dispose();
                    new LoginFrame();
                });

            } catch (InterruptedException e) {
                SwingUtilities.invokeLater(() -> {
                    dispose();
                    new LoginFrame();
                });
            }
        }).start();
    }
}
