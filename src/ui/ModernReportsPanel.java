package ui;

import backend.services.RentalService;
import backend.services.SynchronizationService;
import utils.ModernUIHelper;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Map;

/**
 * Modern Reports Panel (Admin only)
 */
public class ModernReportsPanel extends JPanel {

    private RentalService rentalService;
    private JLabel totalRentalsValue;
    private JLabel totalRevenueValue;
    private JTextArea popularityArea;
    private SynchronizationService syncService;

    public ModernReportsPanel(ModernDashboard dashboard) {
        this.rentalService = new RentalService();
        this.syncService = SynchronizationService.getInstance();
        initComponents();
        loadReports();
    }

    private void initComponents() {
        setLayout(new BorderLayout(15, 15));
        setBackground(ModernUIHelper.BACKGROUND_LIGHT);

        // Title
        add(ModernUIHelper.createTitlePanel("📊", "Analytics & Reports"), BorderLayout.NORTH);

        // Main content
        JPanel contentPanel = new JPanel(new BorderLayout(20, 20));
        contentPanel.setOpaque(false);

        // Stats cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        statsPanel.setOpaque(false);

        JPanel totalRentalsCard = createStatCard();
        JPanel totalRevenueCard = createRevenueCard();

        statsPanel.add(totalRentalsCard);
        statsPanel.add(totalRevenueCard);

        contentPanel.add(statsPanel, BorderLayout.NORTH);

        // Bike popularity card
        JPanel popularityCard = ModernUIHelper.createModernCard(1100, 400);
        popularityCard.setLayout(new BorderLayout(10, 10));

        JLabel popularityTitle = ModernUIHelper.createModernBoldLabel(
                "🏆 Most Popular Bikes", 18, ModernUIHelper.DARK_TEXT);
        popularityTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        popularityCard.add(popularityTitle, BorderLayout.NORTH);

        popularityArea = new JTextArea();
        popularityArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        popularityArea.setForeground(ModernUIHelper.DARK_TEXT);
        popularityArea.setEditable(false);
        popularityArea.setBackground(ModernUIHelper.BACKGROUND_LIGHT);
        popularityArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(popularityArea);
        scrollPane.setBorder(null);
        popularityCard.add(scrollPane, BorderLayout.CENTER);

        // Refresh button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        JButton refreshButton = ModernUIHelper.createModernButton("🔄 Refresh Data", ModernUIHelper.PRIMARY_COLOR);
        refreshButton.setPreferredSize(new Dimension(160, 40));
        refreshButton.addActionListener(_ -> loadReports());
        buttonPanel.add(refreshButton);
        popularityCard.add(buttonPanel, BorderLayout.SOUTH);

        contentPanel.add(popularityCard, BorderLayout.CENTER);

        add(contentPanel, BorderLayout.CENTER);
    }

    private JPanel createStatCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Shadow
                g2d.setColor(new Color(0, 0, 0, 10));
                g2d.fillRoundRect(6, 6, getWidth() - 6, getHeight() - 6, 20, 20);

                // Gradient background
                GradientPaint gp = new GradientPaint(
                        0, 0, ModernUIHelper.PRIMARY_COLOR,
                        getWidth(), getHeight(), ModernUIHelper.SECONDARY_COLOR);
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth() - 12, getHeight() - 12, 20, 20);
            }
        };

        card.setLayout(new BorderLayout(15, 10));
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(30, 30, 30, 30));
        card.setPreferredSize(new Dimension(400, 150));

        // Icon
        JLabel icon = new JLabel("🎫");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 50));
        card.add(icon, BorderLayout.WEST);

        // Content
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Total Rentals");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);

        totalRentalsValue = new JLabel("0");
        totalRentalsValue.setFont(new Font("Segoe UI", Font.BOLD, 40));
        totalRentalsValue.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("All time");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(240, 240, 240));

        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(totalRentalsValue);
        contentPanel.add(Box.createVerticalStrut(2));
        contentPanel.add(subtitle);

        card.add(contentPanel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createRevenueCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Shadow
                g2d.setColor(new Color(0, 0, 0, 10));
                g2d.fillRoundRect(6, 6, getWidth() - 6, getHeight() - 6, 20, 20);

                // Gradient background
                GradientPaint gp = new GradientPaint(
                        0, 0, ModernUIHelper.SUCCESS_COLOR,
                        getWidth(), getHeight(), new Color(26, 188, 156));
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth() - 12, getHeight() - 12, 20, 20);
            }
        };

        card.setLayout(new BorderLayout(15, 10));
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(30, 30, 30, 30));
        card.setPreferredSize(new Dimension(400, 150));

        // Icon
        JLabel icon = new JLabel("💰");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 50));
        card.add(icon, BorderLayout.WEST);

        // Content
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Total Revenue");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);

        totalRevenueValue = new JLabel("₹0.00");
        totalRevenueValue.setFont(new Font("Segoe UI", Font.BOLD, 40));
        totalRevenueValue.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("All time earnings");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(240, 240, 240));

        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(totalRevenueValue);
        contentPanel.add(Box.createVerticalStrut(2));
        contentPanel.add(subtitle);

        card.add(contentPanel, BorderLayout.CENTER);

        return card;
    }

    private void loadReports() {
        // Get data
        int totalRentals = rentalService.getTotalRentalCount();
        double totalRevenue = rentalService.getTotalRevenue();
        Map<String, Integer> popularity = rentalService.getBikePopularity();

        // Update stat cards
        totalRentalsValue.setText(String.valueOf(totalRentals));
        totalRevenueValue.setText(String.format("₹%.2f", totalRevenue));

        // Build popularity table
        StringBuilder sb = new StringBuilder();
        sb.append("╔════════════════════════════════════════════════════════════════════════════╗\n");
        sb.append("║  Rank  │  Bike Model                              │  Total Rentals       ║\n");
        sb.append("╠════════════════════════════════════════════════════════════════════════════╣\n");

        int rank = 1;
        for (Map.Entry<String, Integer> entry : popularity.entrySet()) {
            String model = entry.getKey();
            int count = entry.getValue();

            String rankMedal = rank == 1 ? "🥇" : rank == 2 ? "🥈" : rank == 3 ? "🥉" : "  ";

            // Truncate model name if too long
            if (model.length() > 38) {
                model = model.substring(0, 35) + "...";
            }

            sb.append(String.format("║  %s%-3d  │  %-40s│  %-20d║\n",
                    rankMedal, rank, model, count));
            rank++;
        }

        sb.append("╚════════════════════════════════════════════════════════════════════════════╝\n");

        popularityArea.setText(sb.toString());
    }

    public void refreshReports() {
        loadReports();
    }
}
