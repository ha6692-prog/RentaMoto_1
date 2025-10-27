package utils;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class ModernToast extends JWindow {

    private static final int TOAST_WIDTH = 400;
    private static final int TOAST_HEIGHT = 80;
    private static final int ANIMATION_STEPS = 20;
    private static final int DISPLAY_TIME = 2000; // 2 seconds

    public enum ToastType {
        SUCCESS, ERROR, INFO, WARNING
    }

    public static void showToast(Component parent, String message, ToastType type) {
        SwingUtilities.invokeLater(() -> {
            ModernToast toast = new ModernToast(parent, message, type);
            toast.display();
        });
    }

    private final String message;
    private final ToastType type;
    private final Component parent;
    private float opacity = 0.0f;

    private ModernToast(Component parent, String message, ToastType type) {
        this.parent = parent;
        this.message = message;
        this.type = type;
        initComponents();
    }

    private void initComponents() {
        setSize(TOAST_WIDTH, TOAST_HEIGHT);
        setAlwaysOnTop(true);
        setShape(new RoundRectangle2D.Double(0, 0, TOAST_WIDTH, TOAST_HEIGHT, 15, 15));

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Background with type-specific color
                Color bgColor = getBackgroundColor();
                GradientPaint gp = new GradientPaint(
                        0, 0, bgColor,
                        0, getHeight(), bgColor.darker());
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                // Shine effect
                g2d.setColor(new Color(255, 255, 255, 30));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight() / 2, 15, 15);
            }
        };

        panel.setLayout(new BorderLayout(15, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Icon
        JLabel iconLabel = new JLabel(getIcon(), SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        iconLabel.setPreferredSize(new Dimension(50, 50));
        panel.add(iconLabel, BorderLayout.WEST);

        // Message
        JLabel messageLabel = new JLabel("<html>" + message + "</html>");
        messageLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        messageLabel.setForeground(Color.WHITE);
        panel.add(messageLabel, BorderLayout.CENTER);

        setContentPane(panel);
        positionToast();
    }

    private Color getBackgroundColor() {
        return switch (type) {
            case SUCCESS -> new Color(46, 204, 113);
            case ERROR -> new Color(231, 76, 60);
            case WARNING -> new Color(241, 196, 15);
            case INFO -> new Color(14, 97, 243);
        };
    }

    private String getIcon() {
        return switch (type) {
            case SUCCESS -> "✓";
            case ERROR -> "✗";
            case WARNING -> "⚠";
            case INFO -> "ℹ";
        };
    }

    private void positionToast() {
        if (parent != null) {
            Point parentLocation = parent.getLocationOnScreen();
            Dimension parentSize = parent.getSize();
            int x = parentLocation.x + (parentSize.width - TOAST_WIDTH) / 2;
            int y = parentLocation.y + parentSize.height - TOAST_HEIGHT - 50;
            setLocation(x, y);
        } else {
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            int x = (screenSize.width - TOAST_WIDTH) / 2;
            int y = screenSize.height - TOAST_HEIGHT - 100;
            setLocation(x, y);
        }
    }

    private void display() {
        // Fade in
        Timer fadeIn = new Timer(20, null);
        fadeIn.addActionListener(e -> {
            opacity += 1.0f / ANIMATION_STEPS;
            if (opacity >= 1.0f) {
                opacity = 1.0f;
                fadeIn.stop();
                // Hold for display time, then fade out
                Timer hold = new Timer(DISPLAY_TIME, ev -> fadeOut());
                hold.setRepeats(false);
                hold.start();
            }
            setOpacity(Math.min(opacity, 1.0f));
        });

        setOpacity(0);
        setVisible(true);
        fadeIn.start();
    }

    private void fadeOut() {
        Timer fadeOut = new Timer(20, null);
        fadeOut.addActionListener(e -> {
            opacity -= 1.0f / ANIMATION_STEPS;
            if (opacity <= 0.0f) {
                opacity = 0.0f;
                fadeOut.stop();
                dispose();
            }
            setOpacity(Math.max(opacity, 0.0f));
        });
        fadeOut.start();
    }
}
