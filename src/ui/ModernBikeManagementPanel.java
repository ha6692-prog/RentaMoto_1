package ui;

import backend.models.Bike;
import backend.services.BikeService;
import backend.services.SynchronizationService;
import utils.ModernUIHelper;
import utils.ModernDialog;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Modern Bike Management Panel (Admin only)
 */
public class ModernBikeManagementPanel extends JPanel {

    private JTable bikesTable;
    private DefaultTableModel tableModel;
    private BikeService bikeService;
    private SynchronizationService syncService;

    public ModernBikeManagementPanel(ModernDashboard dashboard) {
        this.bikeService = new BikeService();
        this.syncService = SynchronizationService.getInstance();
        initComponents();
        loadBikes();
    }

    private void initComponents() {
        setLayout(new BorderLayout(15, 15));
        setBackground(ModernUIHelper.BACKGROUND_LIGHT);

        // Title
        add(ModernUIHelper.createTitlePanel("⚙️", "Manage Bikes"), BorderLayout.NORTH);

        // Table card
        JPanel tableCard = ModernUIHelper.createModernCard(1100, 600);
        tableCard.setLayout(new BorderLayout());

        String[] columns = { "ID", "Model", "Rate/Hour", "Available", "Maintenance" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        bikesTable = new JTable(tableModel);
        ModernUIHelper.styleModernTable(bikesTable);

        JScrollPane scrollPane = ModernUIHelper.createModernScrollPane(bikesTable);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        buttonPanel.setOpaque(false);

        JButton addButton = ModernUIHelper.createModernButton("➕ Add Bike", ModernUIHelper.PRIMARY_COLOR);
        addButton.setPreferredSize(new Dimension(140, 40));
        addButton.addActionListener(_ -> addBike());

        JButton editButton = ModernUIHelper.createModernButton("✏️ Edit Bike", ModernUIHelper.SECONDARY_COLOR);
        editButton.setPreferredSize(new Dimension(140, 40));
        editButton.addActionListener(_ -> editBike());

        JButton deleteButton = ModernUIHelper.createModernButton("🗑️ Delete Bike", ModernUIHelper.ACCENT_COLOR);
        deleteButton.setPreferredSize(new Dimension(150, 40));
        deleteButton.addActionListener(_ -> deleteBike());

        JButton refreshButton = ModernUIHelper.createModernButton("🔄 Refresh", ModernUIHelper.SECONDARY_COLOR);
        refreshButton.addActionListener(_ -> refreshTable());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        tableCard.add(buttonPanel, BorderLayout.SOUTH);

        add(tableCard, BorderLayout.CENTER);
    }

    private void loadBikes() {
        tableModel.setRowCount(0);
        List<Bike> bikes = bikeService.getAllBikes();

        for (Bike bike : bikes) {
            Object[] row = {
                    bike.getId(),
                    bike.getModel(),
                    "₹" + bike.getRatePerHour(),
                    bike.getAvailabilityStatus(),
                    bike.getMaintenanceStatus()
            };
            tableModel.addRow(row);
        }
    }

    private void addBike() {
        JTextField modelField = ModernUIHelper.createModernTextField(20);
        JTextField rateField = ModernUIHelper.createModernTextField(10);
        JComboBox<String> maintenanceCombo = new JComboBox<>(
                new String[] { "good", "needs_service", "under_maintenance" });
        maintenanceCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JPanel panel = new JPanel(new GridLayout(3, 2, 15, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(ModernUIHelper.createModernBoldLabel("Model:", 14, ModernUIHelper.DARK_TEXT));
        panel.add(modelField);
        panel.add(ModernUIHelper.createModernBoldLabel("Rate/Hour (₹):", 14, ModernUIHelper.DARK_TEXT));
        panel.add(rateField);
        panel.add(ModernUIHelper.createModernBoldLabel("Maintenance:", 14, ModernUIHelper.DARK_TEXT));
        panel.add(maintenanceCombo);

        int result = ModernDialog.showInputDialog(this, panel, "Add New Vehicle");

        if (result == JOptionPane.OK_OPTION) {
            try {
                String model = modelField.getText().trim();
                double rate = Double.parseDouble(rateField.getText().trim());
                String maintenance = (String) maintenanceCombo.getSelectedItem();

                Bike bike = new Bike(model, rate, true, maintenance);
                boolean success = syncService.addBike(bike);

                if (success) {
                    ModernDialog.showMessage(this,
                            "Vehicle added successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    refreshTable();
                    // Note: dashboard refresh is handled automatically by SynchronizationService
                }
            } catch (NumberFormatException e) {
                ModernUIHelper.showModernDialog(this,
                        "Invalid rate value. Please enter a valid number.",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editBike() {
        int selectedRow = bikesTable.getSelectedRow();
        if (selectedRow == -1) {
            ModernUIHelper.showModernDialog(this,
                    "Please select a bike to edit.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int bikeId = (int) tableModel.getValueAt(selectedRow, 0);
        Bike bike = bikeService.getBikeById(bikeId);

        if (bike != null) {
            JTextField modelField = ModernUIHelper.createModernTextField(20);
            modelField.setText(bike.getModel());

            JTextField rateField = ModernUIHelper.createModernTextField(10);
            rateField.setText(String.valueOf(bike.getRatePerHour()));

            JComboBox<String> maintenanceCombo = new JComboBox<>(
                    new String[] { "good", "needs_service", "under_maintenance" });
            maintenanceCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            maintenanceCombo.setSelectedItem(bike.getMaintenanceStatus());

            JPanel panel = new JPanel(new GridLayout(3, 2, 15, 15));
            panel.setBackground(Color.WHITE);
            panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            panel.add(ModernUIHelper.createModernBoldLabel("Model:", 14, ModernUIHelper.DARK_TEXT));
            panel.add(modelField);
            panel.add(ModernUIHelper.createModernBoldLabel("Rate/Hour (₹):", 14, ModernUIHelper.DARK_TEXT));
            panel.add(rateField);
            panel.add(ModernUIHelper.createModernBoldLabel("Maintenance:", 14, ModernUIHelper.DARK_TEXT));
            panel.add(maintenanceCombo);

            int result = ModernDialog.showInputDialog(this, panel, "Edit Vehicle");

            if (result == JOptionPane.OK_OPTION) {
                try {
                    bike.setModel(modelField.getText().trim());
                    bike.setRatePerHour(Double.parseDouble(rateField.getText().trim()));
                    bike.setMaintenanceStatus((String) maintenanceCombo.getSelectedItem());

                    boolean success = syncService.updateBike(bike);
                    if (success) {
                        ModernDialog.showMessage(this,
                                "Vehicle updated successfully!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE);
                        refreshTable();
                        // Note: dashboard refresh is handled automatically by SynchronizationService
                    }
                } catch (NumberFormatException e) {
                    ModernDialog.showMessage(this,
                            "Invalid rate value. Please enter a valid number.",
                            "Validation Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void deleteBike() {
        int selectedRow = bikesTable.getSelectedRow();
        if (selectedRow == -1) {
            ModernUIHelper.showModernDialog(this,
                    "Please select a vehicle to delete.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int bikeId = (int) tableModel.getValueAt(selectedRow, 0);
        String bikeModel = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = ModernDialog.showConfirm(this,
                "Are you sure you want to delete:\n" + bikeModel + "?\n\nThis action cannot be undone.",
                "Confirm Delete");

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = syncService.deleteBike(bikeId);
            if (success) {
                ModernDialog.showMessage(this,
                        "Vehicle deleted successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
                // Note: dashboard refresh is handled automatically by SynchronizationService
            } else {
                ModernUIHelper.showModernDialog(this,
                        "Failed to delete bike. It may have active rentals.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void refreshTable() {
        loadBikes();
    }
}
