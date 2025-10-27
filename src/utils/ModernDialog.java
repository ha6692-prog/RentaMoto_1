package utils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ModernDialog {

    private static final Color PRIMARY_COLOR = new Color(26, 35, 126);
    private static final Color SUCCESS_COLOR = new Color(76, 175, 80);
    private static final Color WARNING_COLOR = new Color(255, 152, 0);
    private static final Color ERROR_COLOR = new Color(244, 67, 54);
    private static final Color INFO_COLOR = new Color(33, 150, 243);

    /**
     * Shows a modern styled message dialog
     */
    public static void showMessage(Component parent, String message, String title, int messageType) {
        JDialog dialog = createBaseDialog(parent, title);

        // Create rounded content panel
        JPanel contentWrapper = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw shadow
                g2.setColor(new Color(0, 0, 0, 30));
                g2.fillRoundRect(3, 3, getWidth() - 6, getHeight() - 6, 20, 20);

                // Draw white rounded background
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 6, getHeight() - 6, 20, 20);

                // Draw border
                g2.setColor(new Color(200, 200, 200));
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth() - 7, getHeight() - 7, 20, 20);
            }
        };
        contentWrapper.setOpaque(false);
        contentWrapper.setLayout(new BorderLayout(20, 20));
        contentWrapper.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Icon panel
        JPanel iconPanel = new JPanel();
        iconPanel.setBackground(Color.WHITE);
        String icon = getIconForType(messageType);
        Color iconColor = getColorForType(messageType);

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        iconLabel.setForeground(iconColor);
        iconPanel.add(iconLabel);

        // Message panel
        JPanel messagePanel = new JPanel();
        messagePanel.setBackground(Color.WHITE);
        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));
        messagePanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(50, 50, 50));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextArea messageArea = new JTextArea(message);
        messageArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageArea.setForeground(new Color(80, 80, 80));
        messageArea.setBackground(Color.WHITE);
        messageArea.setEditable(false);
        messageArea.setWrapStyleWord(true);
        messageArea.setLineWrap(true);
        messageArea.setBorder(new EmptyBorder(10, 0, 0, 0));
        messageArea.setAlignmentX(Component.CENTER_ALIGNMENT);

        messagePanel.add(iconPanel);
        messagePanel.add(Box.createVerticalStrut(15));
        messagePanel.add(titleLabel);
        messagePanel.add(Box.createVerticalStrut(10));
        messagePanel.add(messageArea);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        buttonPanel.setBackground(Color.WHITE);

        JButton okButton = createModernButton("OK", iconColor);
        okButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(okButton);

        contentWrapper.add(messagePanel, BorderLayout.CENTER);
        contentWrapper.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(contentWrapper);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    /**
     * Shows a modern styled confirmation dialog
     * 
     * @return JOptionPane.YES_OPTION or JOptionPane.NO_OPTION
     */
    public static int showConfirm(Component parent, String message, String title) {
        JDialog dialog = createBaseDialog(parent, title);

        // Create rounded content panel
        JPanel contentWrapper = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw shadow
                g2.setColor(new Color(0, 0, 0, 30));
                g2.fillRoundRect(3, 3, getWidth() - 6, getHeight() - 6, 20, 20);

                // Draw white rounded background
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 6, getHeight() - 6, 20, 20);

                // Draw border
                g2.setColor(new Color(200, 200, 200));
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth() - 7, getHeight() - 7, 20, 20);
            }
        };
        contentWrapper.setOpaque(false);
        contentWrapper.setLayout(new BorderLayout(20, 20));
        contentWrapper.setBorder(new EmptyBorder(20, 20, 20, 20));

        final int[] result = { JOptionPane.NO_OPTION };

        // Icon panel
        JPanel iconPanel = new JPanel();
        iconPanel.setBackground(Color.WHITE);

        JLabel iconLabel = new JLabel("❓");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        iconLabel.setForeground(WARNING_COLOR);
        iconPanel.add(iconLabel);

        // Message panel
        JPanel messagePanel = new JPanel();
        messagePanel.setBackground(Color.WHITE);
        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));
        messagePanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(50, 50, 50));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextArea messageArea = new JTextArea(message);
        messageArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageArea.setForeground(new Color(80, 80, 80));
        messageArea.setBackground(Color.WHITE);
        messageArea.setEditable(false);
        messageArea.setWrapStyleWord(true);
        messageArea.setLineWrap(true);
        messageArea.setBorder(new EmptyBorder(10, 0, 0, 0));
        messageArea.setAlignmentX(Component.CENTER_ALIGNMENT);

        messagePanel.add(iconPanel);
        messagePanel.add(Box.createVerticalStrut(15));
        messagePanel.add(titleLabel);
        messagePanel.add(Box.createVerticalStrut(10));
        messagePanel.add(messageArea);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setBackground(Color.WHITE);

        JButton yesButton = createModernButton("Yes", SUCCESS_COLOR);
        yesButton.addActionListener(e -> {
            result[0] = JOptionPane.YES_OPTION;
            dialog.dispose();
        });

        JButton noButton = createModernButton("No", new Color(120, 120, 120));
        noButton.addActionListener(e -> {
            result[0] = JOptionPane.NO_OPTION;
            dialog.dispose();
        });

        buttonPanel.add(yesButton);
        buttonPanel.add(noButton);

        contentWrapper.add(messagePanel, BorderLayout.CENTER);
        contentWrapper.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(contentWrapper);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        return result[0];
    }

    /**
     * Shows a modern styled input dialog with custom panel
     */
    public static int showInputDialog(Component parent, JPanel inputPanel, String title) {
        JDialog dialog = createBaseDialog(parent, title);

        // Create rounded content panel
        JPanel contentWrapper = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw shadow
                g2.setColor(new Color(0, 0, 0, 30));
                g2.fillRoundRect(3, 3, getWidth() - 6, getHeight() - 6, 20, 20);

                // Draw white rounded background
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 6, getHeight() - 6, 20, 20);

                // Draw border
                g2.setColor(new Color(200, 200, 200));
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth() - 7, getHeight() - 7, 20, 20);
            }
        };
        contentWrapper.setOpaque(false);
        contentWrapper.setLayout(new BorderLayout(15, 15));

        final int[] result = { JOptionPane.CANCEL_OPTION };

        // Header panel with gradient and rounded top
        JPanel headerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, PRIMARY_COLOR, getWidth(), 0,
                        new Color(74, 20, 140));
                g2.setPaint(gp);
                // Rounded top corners
                g2.fillRoundRect(0, 0, getWidth(), getHeight() + 20, 20, 20);
            }
        };
        headerPanel.setPreferredSize(new Dimension(0, 60));
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        // Content panel
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        inputPanel.setBackground(Color.WHITE);
        contentPanel.add(inputPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(new EmptyBorder(0, 20, 20, 20));

        JButton confirmButton = createModernButton("Confirm", SUCCESS_COLOR);
        confirmButton.setPreferredSize(new Dimension(120, 40));
        confirmButton.addActionListener(e -> {
            result[0] = JOptionPane.OK_OPTION;
            dialog.dispose();
        });

        JButton cancelButton = createModernButton("Cancel", new Color(120, 120, 120));
        cancelButton.setPreferredSize(new Dimension(120, 40));
        cancelButton.addActionListener(e -> {
            result[0] = JOptionPane.CANCEL_OPTION;
            dialog.dispose();
        });

        buttonPanel.add(cancelButton);
        buttonPanel.add(confirmButton);

        contentWrapper.add(headerPanel, BorderLayout.NORTH);
        contentWrapper.add(contentPanel, BorderLayout.CENTER);
        contentWrapper.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(contentWrapper);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(450, dialog.getHeight()));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        return result[0];
    }

    private static JDialog createBaseDialog(Component parent, String title) {
        Window parentWindow = parent instanceof Window ? (Window) parent
                : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(parentWindow, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);

        // Make the dialog background transparent to show rounded corners
        dialog.setBackground(new Color(0, 0, 0, 0));

        // Remove default border - we'll paint our own rounded border
        dialog.getRootPane().setBorder(new EmptyBorder(5, 5, 5, 5)); // Add padding for shadow

        return dialog;
    }

    private static JButton createModernButton(String text, Color color) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color bgColor = color;
                if (getModel().isPressed()) {
                    bgColor = color.darker();
                } else if (getModel().isRollover()) {
                    bgColor = color.brighter();
                }

                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(getText(), x, y);
            }
        };

        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setPreferredSize(new Dimension(100, 40));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private static String getIconForType(int messageType) {
        return switch (messageType) {
            case JOptionPane.ERROR_MESSAGE -> "❌";
            case JOptionPane.WARNING_MESSAGE -> "⚠️";
            case JOptionPane.INFORMATION_MESSAGE -> "ℹ️";
            case JOptionPane.QUESTION_MESSAGE -> "❓";
            default -> "✓";
        };
    }

    private static Color getColorForType(int messageType) {
        return switch (messageType) {
            case JOptionPane.ERROR_MESSAGE -> ERROR_COLOR;
            case JOptionPane.WARNING_MESSAGE -> WARNING_COLOR;
            case JOptionPane.INFORMATION_MESSAGE -> INFO_COLOR;
            case JOptionPane.QUESTION_MESSAGE -> PRIMARY_COLOR;
            default -> SUCCESS_COLOR;
        };
    }
}
