package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

public class SplashScreen extends JWindow {

    private static final Color C1 = new Color(26, 35, 126);
    private static final Color C2 = new Color(74, 20, 140);
    private static final Color C3 = new Color(255, 255, 255, 200);

    private JLabel statusLabel;
    private JProgressBar progressBar;
    private Timer progressTimer;
    private Timer wheelTimer;
    private int progress = 0;
    private double wheelAngle = 0;
    private WheelPanel wheelPanel;

    public SplashScreen() {
        initComponents();
        startAnimations();
    }

    private void initComponents() {
        setSize(500, 650);
        setLocationRelativeTo(null);
        setShape(new RoundRectangle2D.Double(0, 0, 500, 650, 30, 30));

        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Same gradient as login page
                GradientPaint gradient = new GradientPaint(
                        0, 0, C1,
                        getWidth(), getHeight(), C2);
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
            }
        };

        mainPanel.setLayout(new BorderLayout());
        mainPanel.setOpaque(false);

        // Top spacing
        mainPanel.add(Box.createVerticalStrut(60), BorderLayout.NORTH);

        // Center panel
        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));

        // Logo/Icon area
        JLabel iconLabel = new JLabel("🚲");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(iconLabel);

        centerPanel.add(Box.createVerticalStrut(30));

        // Title
        JLabel titleLabel = new JLabel("RENTAMOTO");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(titleLabel);

        centerPanel.add(Box.createVerticalStrut(10));

        // Subtitle
        JLabel subtitleLabel = new JLabel("Bike Rental Management System");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(C3);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(subtitleLabel);

        centerPanel.add(Box.createVerticalStrut(50));

        // Animated wheel
        wheelPanel = new WheelPanel();
        wheelPanel.setPreferredSize(new Dimension(120, 120));
        wheelPanel.setMaximumSize(new Dimension(120, 120));
        wheelPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(wheelPanel);

        centerPanel.add(Box.createVerticalStrut(40));

        // Modern progress bar
        progressBar = new JProgressBar(0, 100) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Background
                g2d.setColor(new Color(255, 255, 255, 30));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);

                // Progress fill
                int fillWidth = (int) (getWidth() * (getValue() / 100.0));
                GradientPaint gp = new GradientPaint(0, 0, new Color(255, 255, 255),
                        fillWidth, 0, new Color(200, 200, 255));
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, fillWidth, getHeight(), 25, 25);
            }
        };
        progressBar.setValue(0);
        progressBar.setBorderPainted(false);
        progressBar.setStringPainted(false);
        progressBar.setOpaque(false);
        progressBar.setPreferredSize(new Dimension(350, 8));
        progressBar.setMaximumSize(new Dimension(350, 8));
        progressBar.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(progressBar);

        centerPanel.add(Box.createVerticalStrut(20));

        // Status label
        statusLabel = new JLabel("Loading...");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        statusLabel.setForeground(C3);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(statusLabel);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Footer
        JPanel footerPanel = new JPanel();
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 25, 0));
        JLabel footerLabel = new JLabel("© 2025 RENTAMOTO Team");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footerLabel.setForeground(new Color(255, 255, 255, 120));
        footerPanel.add(footerLabel);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private void startAnimations() {
        // Wheel rotation animation
        wheelTimer = new Timer(30, _ -> {
            wheelAngle += 5;
            if (wheelAngle >= 360)
                wheelAngle = 0;
            wheelPanel.setAngle(wheelAngle);
            wheelPanel.repaint();
        });
        wheelTimer.start();

        // Progress animation
        progressTimer = new Timer(40, _ -> {
            progress += 1;
            progressBar.setValue(progress);

            // Update status messages
            if (progress >= 15 && progress < 20)
                statusLabel.setText("Loading resources...");
            else if (progress >= 30 && progress < 35)
                statusLabel.setText("Connecting to database...");
            else if (progress >= 50 && progress < 55)
                statusLabel.setText("Initializing components...");
            else if (progress >= 70 && progress < 75)
                statusLabel.setText("Loading user interface...");
            else if (progress >= 85 && progress < 90)
                statusLabel.setText("Almost ready...");
            else if (progress >= 95)
                statusLabel.setText("Launching application...");

            if (progress >= 100) {
                progressTimer.stop();
                wheelTimer.stop();
                Timer closeTimer = new Timer(600, _ -> {
                    dispose();
                    // Launch login frame after splash screen closes
                    SwingUtilities.invokeLater(() -> {
                        ModernLoginFrame loginFrame = new ModernLoginFrame();
                        loginFrame.setVisible(true);
                    });
                });
                closeTimer.setRepeats(false);
                closeTimer.start();
            }
        });
        progressTimer.start();
    }

    // Custom panel for animated bike wheel
    private class WheelPanel extends JPanel {
        private double angle = 0;

        public WheelPanel() {
            setOpaque(false);
        }

        public void setAngle(double angle) {
            this.angle = angle;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int centerX = getWidth() / 2;
            int centerY = getHeight() / 2;
            int outerRadius = 50;
            int innerRadius = 12;

            // Outer glow effect
            for (int i = 4; i > 0; i--) {
                g2d.setColor(new Color(255, 255, 255, 15 - i * 3));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawOval(centerX - outerRadius - i * 3, centerY - outerRadius - i * 3,
                        (outerRadius + i * 3) * 2, (outerRadius + i * 3) * 2);
            }

            // Outer rim - white with opacity
            g2d.setColor(new Color(255, 255, 255, 220));
            g2d.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawOval(centerX - outerRadius, centerY - outerRadius, outerRadius * 2, outerRadius * 2);

            // Inner rim
            g2d.setColor(new Color(255, 255, 255, 150));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval(centerX - outerRadius + 8, centerY - outerRadius + 8,
                    (outerRadius - 8) * 2, (outerRadius - 8) * 2);

            // Spokes (8 spokes for cleaner look)
            g2d.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 8; i++) {
                double spokeAngle = Math.toRadians(angle + i * 45);
                int x1 = (int) (centerX + Math.cos(spokeAngle) * innerRadius);
                int y1 = (int) (centerY + Math.sin(spokeAngle) * innerRadius);
                int x2 = (int) (centerX + Math.cos(spokeAngle) * (outerRadius - 8));
                int y2 = (int) (centerY + Math.sin(spokeAngle) * (outerRadius - 8));

                // Gradient spokes
                GradientPaint spokeGradient = new GradientPaint(
                        x1, y1, new Color(255, 255, 255, 200),
                        x2, y2, new Color(255, 255, 255, 80));
                g2d.setPaint(spokeGradient);
                g2d.drawLine(x1, y1, x2, y2);
            }

            // Center hub with gradient
            RadialGradientPaint hubGradient = new RadialGradientPaint(
                    centerX, centerY, innerRadius,
                    new float[] { 0.0f, 0.7f, 1.0f },
                    new Color[] {
                            new Color(255, 255, 255, 250),
                            new Color(255, 255, 255, 200),
                            new Color(255, 255, 255, 180)
                    });
            g2d.setPaint(hubGradient);
            g2d.fillOval(centerX - innerRadius, centerY - innerRadius, innerRadius * 2, innerRadius * 2);

            // Hub highlight
            g2d.setColor(new Color(255, 255, 255, 255));
            g2d.fillOval(centerX - innerRadius / 2, centerY - innerRadius / 2, innerRadius, innerRadius);

            // Center dot
            g2d.setColor(new Color(200, 200, 255));
            g2d.fillOval(centerX - 3, centerY - 3, 6, 6);
        }
    }
}
