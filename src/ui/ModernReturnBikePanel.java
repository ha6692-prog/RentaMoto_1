package ui;

import backend.models.Rental;
import backend.models.User;
import backend.services.RentalService;
import backend.services.SynchronizationService;
import utils.ModernUIHelper;
import utils.ModernDialog;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ModernReturnBikePanel extends JPanel {

    private JTable rentalsTable;
    private DefaultTableModel tableModel;
    private RentalService rentalService;
    private User currentUser;
    private JPanel statsPanel;
    private SynchronizationService syncService;

    public ModernReturnBikePanel(User user, ModernDashboard dashboard) {
        this.currentUser = user;
        this.rentalService = new RentalService();
        this.syncService = SynchronizationService.getInstance();
        initComponents();
        loadActiveRentals();
    }

    private void initComponents() {
        setLayout(new BorderLayout(20, 20));
        setBackground(ModernUIHelper.BACKGROUND_LIGHT);

        add(ModernUIHelper.createTitlePanel("↩️", "Return Bike"), BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setOpaque(false);

        mainPanel.add(createStatsPanel(), BorderLayout.NORTH);
        mainPanel.add(createTablePanel(), BorderLayout.CENTER);
        mainPanel.add(createActionPanel(), BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createStatsPanel() {
        statsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(new EmptyBorder(0, 0, 15, 0));
        updateStatsPanel();
        return statsPanel;
    }

    private void updateStatsPanel() {
        statsPanel.removeAll();

        List<Rental> activeRentals = currentUser.isAdmin()
                ? rentalService.getAllActiveRentals()
                : rentalService.getActiveRentalsByUser(currentUser.getId());

        int totalActive = activeRentals.size();
        double totalCost = activeRentals.stream().mapToDouble(Rental::getTotalCost).sum();
        int totalHours = activeRentals.stream().mapToInt(Rental::getHours).sum();

        String title = currentUser.isAdmin() ? "All Active Rentals" : "Your Active Rentals";
        statsPanel.add(
                createMiniStatCard("🎫", title, String.valueOf(totalActive), ModernUIHelper.PRIMARY_COLOR));
        statsPanel.add(
                createMiniStatCard("⏱️", "Total Hours", String.valueOf(totalHours), ModernUIHelper.SECONDARY_COLOR));
        statsPanel.add(
                createMiniStatCard("💰", "Total Cost", String.format("₹%.2f", totalCost), ModernUIHelper.ACCENT_COLOR));

        statsPanel.revalidate();
        statsPanel.repaint();
    }

    private JPanel createMiniStatCard(String icon, String title, String value, Color color) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(new Color(0, 0, 0, 5));
                g2d.fillRoundRect(2, 2, getWidth() - 2, getHeight() - 2, 15, 15);

                GradientPaint gp = new GradientPaint(0, 0, Color.WHITE, 0, getHeight(), new Color(248, 250, 252));
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 15, 15);
            }
        };

        card.setLayout(new BorderLayout(10, 5));
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(300, 90));
        card.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        iconLabel.setForeground(color);
        card.add(iconLabel, BorderLayout.WEST);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLabel.setForeground(new Color(120, 120, 120));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(color);

        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(3));
        textPanel.add(valueLabel);

        card.add(textPanel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(new Color(0, 0, 0, 8));
                g2d.fillRoundRect(4, 4, getWidth() - 4, getHeight() - 4, 25, 25);

                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth() - 8, getHeight() - 8, 25, 25);
            }
        };

        panel.setLayout(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

        JLabel headerLabel = new JLabel(currentUser.isAdmin() ? "All Active Rentals" : "Your Active Rentals");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        headerLabel.setForeground(ModernUIHelper.DARK_TEXT);
        headerPanel.add(headerLabel, BorderLayout.WEST);

        panel.add(headerPanel, BorderLayout.NORTH);

        String[] columns = currentUser.isAdmin()
                ? new String[] { "ID", "User", "Bike Model", "Hours", "Cost", "Rental Date", "Status" }
                : new String[] { "ID", "Bike Model", "Hours", "Cost", "Rental Date", "Status" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        rentalsTable = new JTable(tableModel);
        ModernUIHelper.styleModernTable(rentalsTable);

        JScrollPane scrollPane = new JScrollPane(rentalsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(15, 0, 0, 0));

        JButton returnButton = ModernUIHelper.createModernButton("↩️ Return Selected", ModernUIHelper.PRIMARY_COLOR);
        returnButton.setPreferredSize(new Dimension(180, 50));
        returnButton.addActionListener(_ -> returnBike());

        JButton refreshButton = ModernUIHelper.createModernButton("🔄 Refresh", ModernUIHelper.SECONDARY_COLOR);
        refreshButton.setPreferredSize(new Dimension(130, 50));
        refreshButton.addActionListener(_ -> refreshTable());

        panel.add(refreshButton);
        panel.add(returnButton);

        return panel;
    }

    private void loadActiveRentals() {
        tableModel.setRowCount(0);
        List<Rental> rentals = currentUser.isAdmin()
                ? rentalService.getAllActiveRentals()
                : rentalService.getActiveRentalsByUser(currentUser.getId());

        for (Rental rental : rentals) {
            Object[] row;
            if (currentUser.isAdmin()) {
                row = new Object[] {
                        rental.getId(),
                        rental.getUserName(),
                        rental.getBikeModel(),
                        rental.getHours() + "h",
                        String.format("₹%.2f", rental.getTotalCost()),
                        rental.getRentalDate(),
                        "● Active"
                };
            } else {
                row = new Object[] {
                        rental.getId(),
                        rental.getBikeModel(),
                        rental.getHours() + "h",
                        String.format("₹%.2f", rental.getTotalCost()),
                        rental.getRentalDate(),
                        "● Active"
                };
            }
            tableModel.addRow(row);
        }

        updateStatsPanel();

        String message = currentUser.isAdmin()
                ? "There are no active rentals in the system."
                : "You have no active rentals!\n\nReady to rent a vehicle? Head to the Rent page!";

        if (rentals.isEmpty()) {
            ModernDialog.showMessage(this, message,
                    currentUser.isAdmin() ? "No Active Rentals" : "No Active Rentals",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void returnBike() {
        int selectedRow = rentalsTable.getSelectedRow();
        if (selectedRow == -1) {
            ModernUIHelper.showModernDialog(this,
                    "Please select a rental to return.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int rentalId = (int) tableModel.getValueAt(selectedRow, 0);
        String bikeModel = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = ModernDialog.showConfirm(this,
                "Return vehicle: " + bikeModel + "?\n\nThis action will complete the rental.",
                "Confirm Return");

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = syncService.completeRental(rentalId);

            if (success) {
                showSuccessAnimation();
                ModernDialog.showMessage(this,
                        "Vehicle returned successfully!\n\nThank you for using RENTAMOTO!",
                        "Return Successful",
                        JOptionPane.INFORMATION_MESSAGE);
                loadActiveRentals();
                // Note: dashboard refresh is handled automatically by SynchronizationService
            } else {
                ModernUIHelper.showModernDialog(this,
                        "Failed to return bike. Please try again.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showSuccessAnimation() {
        JWindow splash = new JWindow();
        splash.setSize(400, 180);
        splash.setLocationRelativeTo(this);

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(0, 0, ModernUIHelper.SUCCESS_COLOR,
                        getWidth(), getHeight(), ModernUIHelper.SUCCESS_COLOR.darker());
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
            }
        };

        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(5, 0, 5, 0);

        JLabel icon = new JLabel("✓");
        icon.setFont(new Font("Segoe UI", Font.BOLD, 60));
        icon.setForeground(Color.WHITE);
        panel.add(icon, gbc);

        gbc.gridy = 1;
        JLabel label1 = new JLabel("Return Confirmed!");
        label1.setFont(new Font("Segoe UI", Font.BOLD, 24));
        label1.setForeground(Color.WHITE);
        panel.add(label1, gbc);

        splash.setContentPane(panel);
        splash.setVisible(true);

        Timer timer = new Timer(1500, _ -> splash.dispose());
        timer.setRepeats(false);
        timer.start();
    }

    public void refreshTable() {
        loadActiveRentals();
    }
}
