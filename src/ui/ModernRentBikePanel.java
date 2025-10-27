package ui;

import backend.models.Bike;
import backend.models.Rental;
import backend.models.User;
import backend.services.BikeService;
import backend.services.SynchronizationService;
import utils.ModernUIHelper;
import utils.ModernDialog;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import javax.swing.Timer;

public class ModernRentBikePanel extends JPanel {

    private JComboBox<Bike> bikeComboBox;
    private JSpinner hoursSpinner;
    private JLabel totalCostLabel;
    private JLabel bikeImageLabel;
    private JLabel estimatedReturnLabel;
    private JProgressBar costProgressBar;
    private BikeService bikeService;
    private User currentUser;
    private SynchronizationService syncService;

    public ModernRentBikePanel(User user, ModernDashboard dashboard) {
        this.currentUser = user;
        this.bikeService = new BikeService();
        this.syncService = SynchronizationService.getInstance();
        initComponents();
        loadAvailableBikes();
    }

    private void initComponents() {
        setLayout(new BorderLayout(20, 20));
        setBackground(ModernUIHelper.BACKGROUND_LIGHT);

        add(ModernUIHelper.createTitlePanel("🎫", "Rent a Bike"), BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        mainPanel.setOpaque(false);

        // Left panel - Bike preview
        mainPanel.add(createBikePreviewPanel());

        // Right panel - Rental form
        mainPanel.add(createRentalFormPanel());

        add(mainPanel, BorderLayout.CENTER);

        // Bottom info panel
        add(createInfoPanel(), BorderLayout.SOUTH);
    }

    private JPanel createBikePreviewPanel() {
        JPanel panel = ModernUIHelper.createModernCard(400, 500);
        panel.setLayout(new BorderLayout(15, 15));

        // Bike image/icon area
        JPanel imagePanel = new JPanel(new GridBagLayout());
        imagePanel.setOpaque(false);

        bikeImageLabel = new JLabel("🚲");
        bikeImageLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 120));
        bikeImageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imagePanel.add(bikeImageLabel);

        panel.add(imagePanel, BorderLayout.CENTER);

        // Bike details
        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
        detailsPanel.setOpaque(false);

        JLabel selectedBikeLabel = new JLabel("Select a bike to see details");
        selectedBikeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        selectedBikeLabel.setForeground(ModernUIHelper.DARK_TEXT);
        selectedBikeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel rateLabel = new JLabel("Rate: -");
        rateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        rateLabel.setForeground(ModernUIHelper.LIGHT_TEXT);
        rateLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        detailsPanel.add(selectedBikeLabel);
        detailsPanel.add(Box.createVerticalStrut(5));
        detailsPanel.add(rateLabel);

        panel.add(detailsPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createRentalFormPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(new Color(0, 0, 0, 8));
                g2d.fillRoundRect(4, 4, getWidth() - 4, getHeight() - 4, 25, 25);

                GradientPaint gp = new GradientPaint(0, 0, Color.WHITE, 0, getHeight(), new Color(245, 250, 255));
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth() - 8, getHeight() - 8, 25, 25);
            }
        };

        panel.setLayout(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Title
        JLabel formTitle = new JLabel("Rental Details");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        formTitle.setForeground(ModernUIHelper.PRIMARY_COLOR);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(formTitle, gbc);

        // Bike selection
        gbc.gridy++;
        gbc.gridwidth = 1;
        JLabel bikeLabel = createStyledLabel("🚲 Choose Your Bike");
        panel.add(bikeLabel, gbc);

        gbc.gridy++;
        bikeComboBox = createStyledComboBox();
        bikeComboBox.addActionListener(_ -> {
            calculateCost();
            updateBikePreview();
        });
        panel.add(bikeComboBox, gbc);

        // Hours
        gbc.gridy++;
        JLabel hoursLabel = createStyledLabel("⏰ Rental Duration (Hours)");
        panel.add(hoursLabel, gbc);

        gbc.gridy++;
        hoursSpinner = createStyledSpinner();
        hoursSpinner.addChangeListener(_ -> {
            calculateCost();
            updateEstimatedReturn();
        });
        panel.add(hoursSpinner, gbc);

        // Progress bar for cost
        gbc.gridy++;
        costProgressBar = new JProgressBar(0, 1000);
        costProgressBar.setPreferredSize(new Dimension(400, 8));
        costProgressBar.setStringPainted(false);
        costProgressBar.setForeground(ModernUIHelper.PRIMARY_COLOR);
        costProgressBar.setBackground(new Color(230, 230, 230));
        panel.add(costProgressBar, gbc);

        // Total cost
        gbc.gridy++;
        JLabel costLabel = createStyledLabel("💰 Total Cost");
        panel.add(costLabel, gbc);

        gbc.gridy++;
        totalCostLabel = new JLabel("₹0.00");
        totalCostLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        totalCostLabel.setForeground(ModernUIHelper.PRIMARY_COLOR);
        panel.add(totalCostLabel, gbc);

        // Estimated return
        gbc.gridy++;
        estimatedReturnLabel = new JLabel("⏱️ Est. Return: --:--");
        estimatedReturnLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        estimatedReturnLabel.setForeground(ModernUIHelper.LIGHT_TEXT);
        panel.add(estimatedReturnLabel, gbc);

        // Buttons
        gbc.gridy++;
        gbc.insets = new Insets(25, 10, 10, 10);
        JPanel buttonPanel = createButtonPanel();
        panel.add(buttonPanel, gbc);

        return panel;
    }

    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 15, 0));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 0, 10, 0));

        panel.add(createInfoCard("🏆", "Best Rates", "Starting from ₹10/hr"));
        panel.add(createInfoCard("🔒", "Secure Payment", "Safe & Protected"));
        panel.add(createInfoCard("⚡", "Instant Booking", "Rent in seconds"));

        return panel;
    }

    private JPanel createInfoCard(String icon, String title, String desc) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(new Color(0, 0, 0, 5));
                g2d.fillRoundRect(2, 2, getWidth() - 2, getHeight() - 2, 15, 15);

                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 15, 15);
            }
        };

        card.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(200, 80));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLabel.setForeground(ModernUIHelper.DARK_TEXT);

        JLabel descLabel = new JLabel(desc);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        descLabel.setForeground(ModernUIHelper.LIGHT_TEXT);

        textPanel.add(titleLabel);
        textPanel.add(descLabel);

        card.add(iconLabel);
        card.add(textPanel);

        return card;
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(ModernUIHelper.DARK_TEXT);
        return label;
    }

    private JComboBox<Bike> createStyledComboBox() {
        JComboBox<Bike> combo = new JComboBox<>();
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        combo.setPreferredSize(new Dimension(400, 45));
        combo.setBackground(Color.WHITE);
        return combo;
    }

    private JSpinner createStyledSpinner() {
        SpinnerNumberModel model = new SpinnerNumberModel(1, 1, 24, 1);
        JSpinner spinner = new JSpinner(model);
        spinner.setFont(new Font("Segoe UI", Font.BOLD, 16));
        spinner.setPreferredSize(new Dimension(400, 45));
        ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().setEditable(false);
        return spinner;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        panel.setOpaque(false);

        JButton confirmButton = createAnimatedButton("🚴 Confirm Rental", ModernUIHelper.PRIMARY_COLOR);
        confirmButton.setPreferredSize(new Dimension(200, 50));
        confirmButton.addActionListener(_ -> rentBike());

        JButton cancelButton = createAnimatedButton("✖ Clear", ModernUIHelper.SECONDARY_COLOR);
        cancelButton.setPreferredSize(new Dimension(120, 50));
        cancelButton.addActionListener(_ -> resetForm());

        panel.add(confirmButton);
        panel.add(cancelButton);

        return panel;
    }

    private JButton createAnimatedButton(String text, Color color) {
        JButton button = new JButton(text) {
            private boolean isHovered = false;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color bgColor = color;
                if (getModel().isPressed()) {
                    bgColor = color.darker().darker();
                } else if (isHovered) {
                    bgColor = color.brighter();
                }

                // Shadow
                g2d.setColor(new Color(0, 0, 0, 30));
                g2d.fillRoundRect(2, 4, getWidth() - 2, getHeight() - 2, 12, 12);

                // Button background
                GradientPaint gp = new GradientPaint(0, 0, bgColor, 0, getHeight(), bgColor.darker());
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 6, 12, 12);

                // Text
                g2d.setColor(Color.WHITE);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent() - 2;
                g2d.drawString(getText(), x, y);
            }
        };

        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                try {
                    button.getClass().getDeclaredField("isHovered").setBoolean(button, true);
                    button.repaint();
                } catch (Exception e) {
                    // Ignore
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                try {
                    button.getClass().getDeclaredField("isHovered").setBoolean(button, false);
                    button.repaint();
                } catch (Exception e) {
                    // Ignore
                }
            }
        });

        return button;
    }

    private void updateBikePreview() {
        Bike selectedBike = (Bike) bikeComboBox.getSelectedItem();
        if (selectedBike != null) {
            // Bike preview will be updated visually
            repaint();
        }
    }

    private void updateEstimatedReturn() {
        int hours = (int) hoursSpinner.getValue();
        java.time.LocalTime currentTime = java.time.LocalTime.now();
        java.time.LocalTime returnTime = currentTime.plusHours(hours);
        estimatedReturnLabel.setText(String.format("⏱️ Est. Return: %s",
                returnTime.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))));
    }

    private void loadAvailableBikes() {
        bikeComboBox.removeAllItems();
        List<Bike> bikes = bikeService.getAvailableBikes();

        for (Bike bike : bikes) {
            bikeComboBox.addItem(bike);
        }

        if (bikes.isEmpty()) {
            totalCostLabel.setText("No bikes available");
        } else {
            calculateCost();
            updateEstimatedReturn();
        }
    }

    private void calculateCost() {
        Bike selectedBike = (Bike) bikeComboBox.getSelectedItem();
        if (selectedBike != null) {
            int hours = (int) hoursSpinner.getValue();
            double cost = selectedBike.getRatePerHour() * hours;
            totalCostLabel.setText(String.format("₹%.2f", cost));

            // Animate progress bar
            int progressValue = (int) Math.min(cost * 10, 1000);
            animateProgressBar(progressValue);
        }
    }

    private void animateProgressBar(int targetValue) {
        Timer timer = new Timer(10, null);
        timer.addActionListener(_ -> {
            int current = costProgressBar.getValue();
            if (current < targetValue) {
                costProgressBar.setValue(Math.min(current + 10, targetValue));
            } else if (current > targetValue) {
                costProgressBar.setValue(Math.max(current - 10, targetValue));
            } else {
                timer.stop();
            }
        });
        timer.start();
    }

    private void rentBike() {
        Bike selectedBike = (Bike) bikeComboBox.getSelectedItem();
        if (selectedBike == null) {
            showAnimatedDialog("Please select a bike to rent.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int hours = (int) hoursSpinner.getValue();
        double totalCost = selectedBike.getRatePerHour() * hours;

        int confirm = ModernDialog.showConfirm(this,
                String.format("Confirm rental of %s for %d hour(s)?\n\nTotal cost: ₹%.2f",
                        selectedBike.getModel(), hours, totalCost),
                "Confirm Rental");

        if (confirm == JOptionPane.YES_OPTION) {
            Rental rental = new Rental(currentUser.getId(), selectedBike.getId(), hours, totalCost, "active");
            boolean success = syncService.createRental(rental);

            if (success) {
                showSuccessAnimation();
                ModernDialog.showMessage(this,
                        String.format(
                                "Vehicle rented successfully!\n\nVehicle: %s\nDuration: %d hour(s)\nTotal Cost: ₹%.2f\n\nEnjoy your ride!",
                                selectedBike.getModel(), hours, totalCost),
                        "Rental Successful",
                        JOptionPane.INFORMATION_MESSAGE);
                loadAvailableBikes();
                // Note: dashboard refresh is handled automatically by SynchronizationService
                resetForm();
            } else {
                showAnimatedDialog("Failed to create rental. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showSuccessAnimation() {
        JWindow splash = new JWindow();
        splash.setSize(300, 150);
        splash.setLocationRelativeTo(this);

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(0, 0, ModernUIHelper.PRIMARY_COLOR, getWidth(), getHeight(),
                        ModernUIHelper.PRIMARY_COLOR.brighter());
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            }
        };

        panel.setLayout(new GridBagLayout());
        JLabel label = new JLabel("✓ Rental Confirmed!");
        label.setFont(new Font("Segoe UI", Font.BOLD, 24));
        label.setForeground(Color.WHITE);
        panel.add(label);

        splash.setContentPane(panel);
        splash.setVisible(true);

        Timer timer = new Timer(1500, _ -> splash.dispose());
        timer.setRepeats(false);
        timer.start();
    }

    private void showAnimatedDialog(String message, String title, int type) {
        ModernUIHelper.showModernDialog(this, message, title, type);
    }

    private void resetForm() {
        hoursSpinner.setValue(1);
        if (bikeComboBox.getItemCount() > 0) {
            bikeComboBox.setSelectedIndex(0);
        }
        costProgressBar.setValue(0);
        updateEstimatedReturn();
    }
}
