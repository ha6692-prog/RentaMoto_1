package utils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Modern UI Helper - Reusable modern components
 */
public class ModernUIHelper {

    // Modern color palette
    public static final Color PRIMARY_COLOR = new Color(14, 97, 243); // #0E61F3
    public static final Color SECONDARY_COLOR = new Color(94, 151, 214); // #5E97D6
    public static final Color ACCENT_COLOR = new Color(247, 116, 93); // #F7745D
    public static final Color GRADIENT_START = new Color(26, 35, 126); // Deep blue
    public static final Color GRADIENT_END = new Color(74, 20, 140); // Purple
    public static final Color DARK_TEXT = new Color(50, 50, 50);
    public static final Color LIGHT_TEXT = new Color(120, 120, 120);
    public static final Color BACKGROUND_LIGHT = new Color(245, 245, 245);
    public static final Color CARD_BACKGROUND = Color.WHITE;
    public static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    public static final Color WARNING_COLOR = new Color(241, 196, 15);
    public static final Color ERROR_COLOR = new Color(231, 76, 60);

    /**
     * Create a modern rounded panel with shadow
     */
    public static JPanel createModernCard() {
        return createModernCard(400, 300);
    }

    public static JPanel createModernCard(int width, int height) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Shadow
                g2d.setColor(new Color(0, 0, 0, 15));
                g2d.fillRoundRect(6, 6, getWidth() - 6, getHeight() - 6, 20, 20);

                // Card
                g2d.setColor(CARD_BACKGROUND);
                g2d.fillRoundRect(0, 0, getWidth() - 12, getHeight() - 12, 20, 20);
            }
        };

        card.setOpaque(false);
        card.setPreferredSize(new Dimension(width, height));
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        return card;
    }

    /**
     * Create a modern button with rounded corners
     */
    public static JButton createModernButton(String text, Color bgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color color = bgColor;
                if (getModel().isPressed()) {
                    color = darker(bgColor, 0.2f);
                } else if (getModel().isRollover()) {
                    color = brighter(bgColor, 0.1f);
                }

                g2d.setColor(color);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                // Text
                g2d.setColor(getForeground());
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2d.drawString(getText(), x, y);
            }
        };

        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 40));

        return button;
    }

    /**
     * Create a modern text field with rounded corners
     */
    public static JTextField createModernTextField(int columns) {
        JTextField field = new JTextField(columns) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                super.paintComponent(g);
            }
        };

        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(DARK_TEXT);
        field.setBackground(BACKGROUND_LIGHT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        field.setOpaque(false);

        return field;
    }

    /**
     * Create a modern label with custom styling
     */
    public static JLabel createModernLabel(String text, int fontSize, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, fontSize));
        label.setForeground(color);
        return label;
    }

    public static JLabel createModernBoldLabel(String text, int fontSize, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, fontSize));
        label.setForeground(color);
        return label;
    }

    /**
     * Create a modern panel with gradient background
     */
    public static JPanel createGradientPanel(Color color1, Color color2) {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(
                        0, 0, color1,
                        getWidth(), getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
    }

    /**
     * Create a modern stat card for dashboard
     */
    public static JPanel createStatCard(String icon, String title, String value, Color accentColor) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Shadow
                g2d.setColor(new Color(0, 0, 0, 10));
                g2d.fillRoundRect(4, 4, getWidth() - 4, getHeight() - 4, 15, 15);

                // Card with gradient
                GradientPaint gp = new GradientPaint(
                        0, 0, Color.WHITE,
                        0, getHeight(), new Color(250, 250, 250));
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth() - 8, getHeight() - 8, 15, 15);

                // Accent line
                g2d.setColor(accentColor);
                g2d.fillRoundRect(0, 0, 5, getHeight() - 8, 15, 15);
            }
        };

        card.setLayout(new BorderLayout(15, 10));
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(20, 25, 20, 25));
        card.setPreferredSize(new Dimension(250, 120));

        // Icon
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(iconLabel, BorderLayout.WEST);

        // Content
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        JLabel titleLabel = createModernLabel(title, 12, LIGHT_TEXT);
        JLabel valueLabel = createModernBoldLabel(value, 28, DARK_TEXT);

        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(valueLabel);

        card.add(contentPanel, BorderLayout.CENTER);

        return card;
    }

    /**
     * Style a table with modern design
     */
    public static void styleModernTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(35);
        table.setSelectionBackground(PRIMARY_COLOR);
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(230, 230, 230));
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));

        // Header
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(250, 250, 250));
        table.getTableHeader().setForeground(DARK_TEXT);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, PRIMARY_COLOR));
    }

    /**
     * Create a modern scroll pane
     */
    public static JScrollPane createModernScrollPane(Component component) {
        JScrollPane scrollPane = new JScrollPane(component);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230), 1, true));
        scrollPane.getViewport().setBackground(Color.WHITE);
        return scrollPane;
    }

    /**
     * Helper methods for color manipulation
     */
    private static Color brighter(Color color, float factor) {
        int r = Math.min(255, (int) (color.getRed() * (1 + factor)));
        int g = Math.min(255, (int) (color.getGreen() * (1 + factor)));
        int b = Math.min(255, (int) (color.getBlue() * (1 + factor)));
        return new Color(r, g, b);
    }

    private static Color darker(Color color, float factor) {
        int r = Math.max(0, (int) (color.getRed() * (1 - factor)));
        int g = Math.max(0, (int) (color.getGreen() * (1 - factor)));
        int b = Math.max(0, (int) (color.getBlue() * (1 - factor)));
        return new Color(r, g, b);
    }

    /**
     * Create a modern title panel
     */
    public static JPanel createTitlePanel(String icon, String title) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

        JLabel titleLabel = createModernBoldLabel(title, 24, DARK_TEXT);

        panel.add(iconLabel);
        panel.add(titleLabel);

        return panel;
    }

    /**
     * Show modern dialog
     */
    public static void showModernDialog(Component parent, String message, String title, int messageType) {
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("OptionPane.messageForeground", DARK_TEXT);
        UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.PLAIN, 14));

        JOptionPane.showMessageDialog(parent, message, title, messageType);
    }

    /**
     * Create a modern hoverable card with shadow and rounded corners
     */
    public static JPanel createHoverCard(int width, int height) {
        JPanel card = new JPanel() {
            private boolean hovered = false;
            private float shadowAlpha = 0.1f;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Shadow
                if (hovered) {
                    g2d.setColor(new Color(0, 0, 0, (int) (shadowAlpha * 50)));
                    g2d.fillRoundRect(3, 3, getWidth() - 6, getHeight() - 6, 20, 20);
                }

                // Card background
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                // Border
                g2d.setColor(new Color(230, 230, 230));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            }

            public void setHovered(boolean hovered) {
                this.hovered = hovered;
                this.shadowAlpha = hovered ? 0.3f : 0.1f;
                repaint();
            }
        };

        card.setOpaque(false);
        card.setPreferredSize(new Dimension(width, height));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return card;
    }

    /**
     * Create a gradient button with hover effects
     */
    public static JButton createGradientButton(String text, Color color) {
        JButton button = new JButton(text) {
            private boolean hovered = false;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color startColor = hovered ? color.brighter() : color;
                Color endColor = hovered ? color : color.darker();

                GradientPaint gp = new GradientPaint(0, 0, startColor, 0, getHeight(), endColor);
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                super.paintComponent(g);
            }
        };

        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(140, 38));

        // Add hover listeners
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                try {
                    button.getClass().getDeclaredField("hovered").set(button, true);
                    button.repaint();
                } catch (Exception ex) {
                    // Ignore
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                try {
                    button.getClass().getDeclaredField("hovered").set(button, false);
                    button.repaint();
                } catch (Exception ex) {
                    // Ignore
                }
            }
        });

        return button;
    }

    /**
     * Create a status badge with rounded background
     */
    public static JLabel createStatusBadge(String text, Color bgColor) {
        JLabel badge = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(bgColor);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                super.paintComponent(g);
            }
        };

        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setForeground(Color.WHITE);
        badge.setOpaque(false);
        badge.setBorder(new EmptyBorder(5, 12, 5, 12));

        return badge;
    }
}
