package ui;

import backend.models.Bike;
import backend.models.User;
import backend.services.BikeService;
import utils.ModernUIHelper;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class ModernBikeListPanel extends JPanel {

    private BikeService bikeService;
    private JPanel cardsContainer;
    private JTextField searchField;
    private JComboBox<String> filterCombo;
    private List<Bike> allBikes;
    private ModernDashboard dashboard;

    public ModernBikeListPanel(User user, ModernDashboard dashboard) {
        this.dashboard = dashboard;
        this.bikeService = new BikeService();
        initComponents();
        loadBikes();
    }

    private void initComponents() {
        setLayout(new BorderLayout(20, 20));
        setBackground(ModernUIHelper.BACKGROUND_LIGHT);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(ModernUIHelper.createTitlePanel("🚲", "Available Bikes"), BorderLayout.WEST);

        // View toggle panel (future enhancement)
        JPanel viewToggle = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        viewToggle.setOpaque(false);
        JLabel viewLabel = new JLabel("Grid View");
        viewLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        viewLabel.setForeground(new Color(120, 120, 120));
        viewToggle.add(viewLabel);
        header.add(viewToggle, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // Top filter/search panel
        JPanel filterPanel = createFilterPanel();
        add(filterPanel, BorderLayout.PAGE_START);

        // Cards container with scroll
        cardsContainer = new JPanel();
        cardsContainer.setLayout(new GridLayout(0, 3, 20, 20));
        cardsContainer.setBackground(ModernUIHelper.BACKGROUND_LIGHT);
        cardsContainer.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(cardsContainer);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 10));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(15, 0, 15, 0));

        // Left side - Search
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        searchPanel.setOpaque(false);

        searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        searchField.addActionListener(_ -> applyFilters());

        JButton searchBtn = ModernUIHelper.createModernButton("🔍 Search", ModernUIHelper.PRIMARY_COLOR);
        searchBtn.setPreferredSize(new Dimension(120, 36));
        searchBtn.addActionListener(_ -> applyFilters());

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);

        // Right side - Filters
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        filterPanel.setOpaque(false);

        filterCombo = new JComboBox<>(
                new String[] { "All Bikes", "Available Only", "Rented Only", "Under Maintenance" });
        filterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        filterCombo.setPreferredSize(new Dimension(180, 36));
        filterCombo.addActionListener(_ -> applyFilters());

        JButton refreshButton = ModernUIHelper.createModernButton("🔄 Refresh", ModernUIHelper.SECONDARY_COLOR);
        refreshButton.setPreferredSize(new Dimension(120, 36));
        refreshButton.addActionListener(_ -> refreshBikes());

        filterPanel.add(new JLabel("Filter:"));
        filterPanel.add(filterCombo);
        filterPanel.add(refreshButton);

        panel.add(searchPanel, BorderLayout.WEST);
        panel.add(filterPanel, BorderLayout.EAST);

        return panel;
    }

    private void applyFilters() {
        String searchText = searchField.getText().toLowerCase().trim();
        String filter = (String) filterCombo.getSelectedItem();

        cardsContainer.removeAll();

        List<Bike> filteredBikes = allBikes.stream()
                .filter(bike -> {
                    // Search filter
                    boolean matchesSearch = searchText.isEmpty() ||
                            bike.getModel().toLowerCase().contains(searchText) ||
                            String.valueOf(bike.getId()).contains(searchText);

                    // Status filter
                    boolean matchesFilter = switch (filter) {
                        case "Available Only" -> bike.isAvailable();
                        case "Rented Only" -> !bike.isAvailable();
                        case "Under Maintenance" -> "Under Maintenance".equalsIgnoreCase(bike.getMaintenanceStatus());
                        default -> true; // "All Bikes"
                    };

                    return matchesSearch && matchesFilter;
                })
                .toList();

        if (filteredBikes.isEmpty()) {
            JLabel emptyLabel = new JLabel("No bikes match your search criteria");
            emptyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            emptyLabel.setForeground(Color.GRAY);
            cardsContainer.add(emptyLabel);
        } else {
            for (Bike bike : filteredBikes) {
                cardsContainer.add(createBikeCard(bike));
            }
        }

        cardsContainer.revalidate();
        cardsContainer.repaint();
    }

    private void loadBikes() {
        allBikes = bikeService.getAllBikes();
        applyFilters(); // Apply current filters
    }

    private JPanel createBikeCard(Bike bike) {
        JPanel card = ModernUIHelper.createHoverCard(350, 420);
        card.setLayout(new BorderLayout(0, 15));
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Bike image panel
        JPanel imagePanel = createBikeImagePanel(bike);
        card.add(imagePanel, BorderLayout.NORTH);

        // Bike details panel
        JPanel detailsPanel = createBikeDetailsPanel(bike);
        card.add(detailsPanel, BorderLayout.CENTER);

        // Bottom action panel
        JPanel actionPanel = createActionPanel(bike);
        card.add(actionPanel, BorderLayout.SOUTH);

        // Hover effect
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                try {
                    card.getClass().getMethod("setHovered", boolean.class).invoke(card, true);
                } catch (Exception ex) {
                    // Ignore
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                try {
                    card.getClass().getMethod("setHovered", boolean.class).invoke(card, false);
                } catch (Exception ex) {
                    // Ignore
                }
            }
        });

        return card;
    }

    private JPanel createBikeImagePanel(Bike bike) {
        ModernBikeListPanel outerThis = this;
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Gradient background based on availability
                Color startColor, endColor;
                if (bike.isAvailable()) {
                    startColor = new Color(76, 175, 80, 30);
                    endColor = new Color(129, 199, 132, 30);
                } else {
                    startColor = new Color(244, 67, 54, 30);
                    endColor = new Color(239, 83, 80, 30);
                }

                GradientPaint gp = new GradientPaint(0, 0, startColor, getWidth(), getHeight(), endColor);
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                // Draw realistic vehicle illustration
                outerThis.drawVehicleIllustration(g2d, bike, getWidth(), getHeight());
            }
        };

        panel.setLayout(new BorderLayout());
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(300, 180));

        // Availability badge
        JLabel statusBadge = createStatusBadge(bike);
        JPanel badgePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        badgePanel.setOpaque(false);
        badgePanel.add(statusBadge);
        panel.add(badgePanel, BorderLayout.NORTH);

        return panel;
    }

    private void drawVehicleIllustration(Graphics2D g2d, Bike bike, int width, int height) {
        String model = bike.getModel().toLowerCase();

        // Determine vehicle type and draw accordingly
        if (model.contains("activa") || model.contains("access") || model.contains("jupiter")) {
            drawScooter(g2d, width, height, bike);
        } else if (model.contains("scooter")) {
            drawScooter(g2d, width, height, bike);
        } else {
            // All other bikes - motorcycles (Hero Splendor, Bajaj Pulsar, Royal Enfield,
            // etc.)
            drawMotorcycle(g2d, width, height, bike);
        }
    }

    private void drawScooter(Graphics2D g2d, int width, int height, Bike bike) {
        int centerX = width / 2;
        int centerY = height / 2;

        // Main colors
        Color bodyColor = bike.isAvailable() ? new Color(33, 150, 243) : new Color(120, 120, 120);
        Color accentColor = bike.isAvailable() ? new Color(25, 118, 210) : new Color(90, 90, 90);
        Color wheelColor = new Color(50, 50, 50);

        // Wheels
        g2d.setColor(wheelColor);
        g2d.fillOval(centerX - 80, centerY + 20, 35, 35); // Rear wheel
        g2d.fillOval(centerX + 45, centerY + 20, 35, 35); // Front wheel

        // Wheel rims
        g2d.setColor(new Color(180, 180, 180));
        g2d.fillOval(centerX - 75, centerY + 25, 25, 25);
        g2d.fillOval(centerX + 50, centerY + 25, 25, 25);

        // Body platform
        g2d.setColor(bodyColor);
        g2d.fillRoundRect(centerX - 70, centerY + 10, 130, 20, 10, 10);

        // Front panel
        g2d.fillRoundRect(centerX + 50, centerY - 15, 30, 45, 15, 15);

        // Seat
        g2d.setColor(accentColor);
        g2d.fillRoundRect(centerX - 50, centerY - 20, 80, 30, 20, 20);

        // Handlebar
        g2d.setStroke(new BasicStroke(4));
        g2d.setColor(new Color(70, 70, 70));
        g2d.drawArc(centerX + 50, centerY - 35, 30, 30, 0, 180);

        // Mirror
        g2d.fillOval(centerX + 45, centerY - 40, 8, 8);
        g2d.fillOval(centerX + 77, centerY - 40, 8, 8);

        // Headlight
        g2d.setColor(new Color(255, 255, 200));
        g2d.fillOval(centerX + 62, centerY - 5, 12, 12);

        // Model name label
        g2d.setColor(new Color(50, 50, 50));
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 11));
        String displayName = bike.getModel().length() > 20 ? bike.getModel().substring(0, 17) + "..." : bike.getModel();
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(displayName);
        g2d.drawString(displayName, centerX - textWidth / 2, height - 15);
    }

    private void drawMotorcycle(Graphics2D g2d, int width, int height, Bike bike) {
        int centerX = width / 2;
        int centerY = height / 2;

        // Main colors
        Color frameColor = bike.isAvailable() ? new Color(230, 74, 25) : new Color(120, 120, 120);
        Color accentColor = bike.isAvailable() ? new Color(198, 40, 40) : new Color(90, 90, 90);
        Color wheelColor = new Color(40, 40, 40);

        // Wheels (larger than bicycle)
        g2d.setColor(wheelColor);
        g2d.fillOval(centerX - 75, centerY + 10, 45, 45); // Rear wheel
        g2d.fillOval(centerX + 35, centerY + 10, 45, 45); // Front wheel

        // Wheel rims with shine
        g2d.setColor(new Color(160, 160, 160));
        g2d.fillOval(centerX - 70, centerY + 15, 35, 35);
        g2d.fillOval(centerX + 40, centerY + 15, 35, 35);

        // Disc brakes
        g2d.setColor(new Color(100, 100, 100));
        g2d.fillOval(centerX - 63, centerY + 22, 21, 21);
        g2d.fillOval(centerX + 47, centerY + 22, 21, 21);

        // Engine block
        g2d.setColor(new Color(60, 60, 60));
        g2d.fillRoundRect(centerX - 35, centerY + 15, 45, 25, 5, 5);

        // Exhaust pipe
        g2d.setStroke(new BasicStroke(4));
        g2d.setColor(new Color(100, 100, 100));
        g2d.drawLine(centerX - 20, centerY + 27, centerX - 55, centerY + 35);
        g2d.fillOval(centerX - 62, centerY + 32, 10, 10);

        // Frame
        g2d.setColor(frameColor);
        g2d.setStroke(new BasicStroke(6));

        // Main frame lines
        g2d.drawLine(centerX - 52, centerY + 32, centerX - 10, centerY - 5); // Rear to seat area
        g2d.drawLine(centerX - 10, centerY - 5, centerX + 57, centerY + 32); // Seat to front wheel
        g2d.drawLine(centerX - 10, centerY - 5, centerX + 30, centerY - 8); // Top frame

        // Fuel tank
        g2d.setColor(frameColor);
        int[] tankX = { centerX - 20, centerX + 20, centerX + 25, centerX - 15 };
        int[] tankY = { centerY - 5, centerY - 5, centerY + 10, centerY + 10 };
        g2d.fillPolygon(tankX, tankY, 4);

        // Tank highlight
        g2d.setColor(new Color(255, 255, 255, 80));
        g2d.fillRoundRect(centerX - 10, centerY - 3, 20, 8, 5, 5);

        // Seat
        g2d.setColor(new Color(40, 40, 40));
        g2d.fillRoundRect(centerX - 35, centerY - 15, 50, 12, 8, 8);

        // Seat shine
        g2d.setColor(new Color(80, 80, 80));
        g2d.fillRoundRect(centerX - 32, centerY - 13, 44, 4, 3, 3);

        // Front fork
        g2d.setStroke(new BasicStroke(5));
        g2d.setColor(new Color(90, 90, 90));
        g2d.drawLine(centerX + 57, centerY + 32, centerX + 50, centerY - 10);
        g2d.drawLine(centerX + 57, centerY + 32, centerX + 64, centerY - 10);

        // Handlebars
        g2d.setStroke(new BasicStroke(4));
        g2d.setColor(new Color(70, 70, 70));
        g2d.drawLine(centerX + 42, centerY - 15, centerX + 72, centerY - 15);
        g2d.drawLine(centerX + 57, centerY - 10, centerX + 57, centerY - 15);

        // Side mirrors
        g2d.fillOval(centerX + 38, centerY - 18, 6, 6);
        g2d.fillOval(centerX + 70, centerY - 18, 6, 6);

        // Headlight
        g2d.setColor(new Color(255, 255, 220));
        g2d.fillOval(centerX + 52, centerY - 8, 10, 10);
        g2d.setColor(new Color(200, 200, 200));
        g2d.drawOval(centerX + 52, centerY - 8, 10, 10);

        // Tail light
        g2d.setColor(new Color(220, 50, 50));
        g2d.fillOval(centerX - 48, centerY - 8, 6, 6);

        // Model name label
        g2d.setColor(new Color(50, 50, 50));
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 11));
        String displayName = bike.getModel().length() > 20 ? bike.getModel().substring(0, 17) + "..." : bike.getModel();
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(displayName);
        g2d.drawString(displayName, centerX - textWidth / 2, height - 15);
    }

    private JLabel createStatusBadge(Bike bike) {
        String status = bike.isAvailable() ? "✓ Available" : "✗ Rented";
        Color bgColor = bike.isAvailable() ? new Color(76, 175, 80) : new Color(244, 67, 54);
        return ModernUIHelper.createStatusBadge(status, bgColor);
    }

    private JPanel createBikeDetailsPanel(Bike bike) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(10, 0, 10, 0));

        // Bike model
        JLabel modelLabel = new JLabel(bike.getModel());
        modelLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        modelLabel.setForeground(new Color(50, 50, 50));
        modelLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Bike ID
        JLabel idLabel = new JLabel("ID: #" + bike.getId());
        idLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        idLabel.setForeground(new Color(120, 120, 120));
        idLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(modelLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(idLabel);
        panel.add(Box.createVerticalStrut(15));

        // Info grid
        JPanel infoGrid = new JPanel(new GridLayout(2, 2, 10, 10));
        infoGrid.setOpaque(false);
        infoGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoGrid.setMaximumSize(new Dimension(300, 80));

        infoGrid.add(createInfoItem("💰", "Rate/Hour", "₹" + bike.getRatePerHour()));
        infoGrid.add(createInfoItem("🔧", "Maintenance", bike.getMaintenanceStatus()));

        panel.add(infoGrid);

        return panel;
    }

    private JPanel createInfoItem(String emoji, String label, String value) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel emojiLabel = new JLabel(emoji);
        emojiLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        emojiLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(label);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        titleLabel.setForeground(new Color(120, 120, 120));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        valueLabel.setForeground(new Color(50, 50, 50));
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(emojiLabel);
        panel.add(Box.createVerticalStrut(3));
        panel.add(titleLabel);
        panel.add(valueLabel);

        return panel;
    }

    private JPanel createActionPanel(Bike bike) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        panel.setOpaque(false);

        JButton viewButton = ModernUIHelper.createGradientButton("View Details", ModernUIHelper.PRIMARY_COLOR);
        viewButton.addActionListener(_ -> showBikeDetails(bike));

        panel.add(viewButton);

        return panel;
    }

    private void showBikeDetails(Bike bike) {
        String details = String.format(
                "� Scooter Details\n\n" +
                        "Model: %s\n" +
                        "ID: #%d\n" +
                        "Rate per Hour: ₹%.2f\n" +
                        "Availability: %s\n" +
                        "Maintenance: %s",
                bike.getModel(),
                bike.getId(),
                bike.getRatePerHour(),
                bike.getAvailabilityStatus(),
                bike.getMaintenanceStatus());

        ModernUIHelper.showModernDialog(this, details, "Bike Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public void refreshBikes() {
        loadBikes();
        ModernUIHelper.showModernDialog(this,
                "Bikes refreshed successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
