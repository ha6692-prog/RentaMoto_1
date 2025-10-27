package ui;

import backend.models.User;
import utils.ModernUIHelper;
import utils.ModernDialog;
import backend.services.BikeService;
import backend.services.RentalService;
import backend.services.SynchronizationService;
import backend.events.EventManager;
import backend.events.EventListener;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ModernDashboard extends JFrame implements EventListener {
    private static final Color C1 = ModernUIHelper.GRADIENT_START, C2 = ModernUIHelper.GRADIENT_END;
    private static final Color C3 = new Color(44, 62, 80), C4 = new Color(52, 73, 94);
    private static final Font F1 = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font F2 = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font F3 = new Font("Segoe UI", Font.BOLD, 14);

    private final User currentUser;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private final BikeService bs;
    private final RentalService rs;

    // Panel references for real-time updates
    private ModernBikeListPanel bikeListPanel;
    private ModernRentBikePanel rentBikePanel;
    private ModernReturnBikePanel returnBikePanel;
    private ModernBikeManagementPanel bikeManagementPanel;
    private ModernReportsPanel reportsPanel;

    public ModernDashboard(User user) {
        currentUser = user;
        bs = new BikeService();
        rs = new RentalService();

        // Register as event listener for real-time updates
        EventManager.getInstance().addListener(EventManager.EventType.BIKE_ADDED, this);
        EventManager.getInstance().addListener(EventManager.EventType.BIKE_UPDATED, this);
        EventManager.getInstance().addListener(EventManager.EventType.BIKE_DELETED, this);
        EventManager.getInstance().addListener(EventManager.EventType.BIKE_AVAILABILITY_CHANGED, this);
        EventManager.getInstance().addListener(EventManager.EventType.RENTAL_CREATED, this);
        EventManager.getInstance().addListener(EventManager.EventType.RENTAL_COMPLETED, this);

        init();
    }

    private void init() {
        setTitle("RENTAMOTO - Dashboard");
        setSize(1400, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(ModernUIHelper.BACKGROUND_LIGHT);
        main.add(createTopBar(), BorderLayout.NORTH);
        main.add(createSidebar(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(ModernUIHelper.BACKGROUND_LIGHT);
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        contentPanel.add(createHome(), "HOME");
        bikeListPanel = new ModernBikeListPanel(currentUser, this);
        contentPanel.add(bikeListPanel, "BIKES");
        rentBikePanel = new ModernRentBikePanel(currentUser, this);
        contentPanel.add(rentBikePanel, "RENT");
        returnBikePanel = new ModernReturnBikePanel(currentUser, this);
        contentPanel.add(returnBikePanel, "RETURN");

        if (currentUser.isAdmin()) {
            bikeManagementPanel = new ModernBikeManagementPanel(this);
            contentPanel.add(bikeManagementPanel, "MANAGE");
            reportsPanel = new ModernReportsPanel(this);
            contentPanel.add(reportsPanel, "REPORTS");
        }

        main.add(contentPanel, BorderLayout.CENTER);
        add(main);
    }

    private JPanel createTopBar() {
        JPanel bar = ModernUIHelper.createGradientPanel(C1, C2);
        bar.setLayout(new BorderLayout());
        bar.setPreferredSize(new Dimension(0, 70));
        bar.setBorder(new EmptyBorder(15, 25, 15, 25));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        left.setOpaque(false);
        JLabel icon = new JLabel("");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        JLabel logo = new JLabel("RENTAMOTO");
        logo.setFont(F1);
        logo.setForeground(Color.WHITE);
        left.add(icon);
        left.add(logo);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        right.setOpaque(false);
        JLabel welcome = new JLabel("Welcome, " + currentUser.getName());
        welcome.setFont(F2);
        welcome.setForeground(Color.WHITE);
        JLabel role = new JLabel("[" + currentUser.getRole().toUpperCase() + "]");
        role.setFont(new Font("Segoe UI", Font.BOLD, 12));
        role.setForeground(new Color(255, 215, 0));
        right.add(welcome);
        right.add(role);
        right.add(Box.createHorizontalStrut(10));
        right.add(createLogoutBtn());

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JButton createLogoutBtn() {
        JButton btn = new JButton("Logout") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = ModernUIHelper.ACCENT_COLOR;
                if (getModel().isPressed())
                    c = c.darker();
                else if (getModel().isRollover())
                    c = c.brighter();
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(getForeground());
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                        ((getHeight() - fm.getHeight()) / 2) + fm.getAscent());
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(90, 35));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(_ -> logout());
        return btn;
    }

    private JPanel createSidebar() {
        JPanel sb = new JPanel();
        sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));
        sb.setBackground(C3);
        sb.setPreferredSize(new Dimension(260, 0));
        sb.setBorder(new EmptyBorder(20, 15, 20, 15));
        sb.add(Box.createVerticalStrut(10));

        addMenuBtn(sb, "", "Home", "HOME");
        addMenuBtn(sb, "", "View Bikes", "BIKES");
        addMenuBtn(sb, "", "Rent a Bike", "RENT");
        addMenuBtn(sb, "", "Return Bike", "RETURN");

        if (currentUser.isAdmin()) {
            sb.add(Box.createVerticalStrut(20));
            JLabel lbl = new JLabel("ADMIN");
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setForeground(new Color(150, 150, 150));
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            lbl.setBorder(new EmptyBorder(0, 15, 10, 0));
            sb.add(lbl);
            addMenuBtn(sb, "", "Manage Bikes", "MANAGE");
            addMenuBtn(sb, "", "Reports", "REPORTS");
        }

        sb.add(Box.createVerticalGlue());
        return sb;
    }

    private void addMenuBtn(JPanel sb, String icon, String text, String name) {
        JButton btn = new JButton() {
            boolean sel = false;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(sel ? ModernUIHelper.PRIMARY_COLOR : getModel().isRollover() ? C4 : C3);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
                g2.drawString(icon, 15, 32);
                g2.setFont(F3);
                g2.drawString(text, 50, 32);
            }

            public void setSelected(boolean s) {
                sel = s;
                repaint();
            }
        };

        btn.setPreferredSize(new Dimension(230, 50));
        btn.setMinimumSize(new Dimension(230, 50));
        btn.setMaximumSize(new Dimension(230, 50));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(_ -> {
            cardLayout.show(contentPanel, name);
            updateSel(sb, btn);
        });

        sb.add(btn);
        sb.add(Box.createVerticalStrut(8));
        if (name.equals("HOME"))
            btn.putClientProperty("selected", true);
    }

    private void updateSel(JPanel sb, JButton sel) {
        for (Component c : sb.getComponents()) {
            if (c instanceof JButton btn) {
                try {
                    btn.getClass().getMethod("setSelected", boolean.class).invoke(btn, btn == sel);
                } catch (Exception e) {
                }
            }
        }
    }

    private JPanel createHome() {
        JPanel p = new JPanel(new BorderLayout(15, 15));
        p.setBackground(ModernUIHelper.BACKGROUND_LIGHT);

        // Enhanced welcome banner
        JPanel welcome = ModernUIHelper.createGradientPanel(C1, C2);
        welcome.setLayout(new BorderLayout());
        welcome.setBorder(new EmptyBorder(35, 40, 35, 40));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Welcome back, " + currentUser.getName() + "! 👋");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Your personal vehicle rental dashboard");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        sub.setForeground(new Color(255, 255, 255, 200));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(8));
        titlePanel.add(sub);
        welcome.add(titlePanel, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        btns.setOpaque(false);
        JButton rentBtn = ModernUIHelper.createModernButton("� Rent Now", new Color(76, 175, 80));
        rentBtn.setPreferredSize(new Dimension(140, 45));
        rentBtn.addActionListener(_ -> cardLayout.show(contentPanel, "RENT"));
        JButton browseBtn = ModernUIHelper.createModernButton("🔍 Browse All", new Color(33, 150, 243));
        browseBtn.setPreferredSize(new Dimension(140, 45));
        browseBtn.addActionListener(_ -> cardLayout.show(contentPanel, "BIKES"));
        btns.add(rentBtn);
        btns.add(browseBtn);
        welcome.add(btns, BorderLayout.EAST);

        p.add(welcome, BorderLayout.NORTH);

        // Main content area
        JPanel mainContent = new JPanel(new BorderLayout(15, 15));
        mainContent.setOpaque(false);

        // Stats row
        JPanel statsRow = createStatsRow();
        mainContent.add(statsRow, BorderLayout.NORTH);

        // Bottom section with featured bikes and quick actions
        JPanel bottomSection = new JPanel(new GridLayout(1, 2, 20, 0));
        bottomSection.setOpaque(false);
        bottomSection.add(createFeaturedBikes());
        bottomSection.add(createQuickActions());
        mainContent.add(bottomSection, BorderLayout.CENTER);

        p.add(mainContent, BorderLayout.CENTER);
        return p;
    }

    private JPanel createStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 15, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        int total = bs.getAllBikes().size();
        int avail = bs.getAvailableBikes().size();
        int rented = total - avail;
        int userRentals = rs.getActiveRentalsByUser(currentUser.getId()).size();

        row.add(createStatCard2("🚲", "Total Vehicles", String.valueOf(total), new Color(33, 150, 243)));
        row.add(createStatCard2("✓", "Available", String.valueOf(avail), new Color(76, 175, 80)));
        row.add(createStatCard2("🎫", "Currently Rented", String.valueOf(rented), new Color(255, 152, 0)));
        row.add(createStatCard2("📋", "Your Rentals", String.valueOf(userRentals), new Color(156, 39, 176)));

        return row;
    }

    private JPanel createStatCard2(String icon, String label, String value, Color color) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                // Color accent bar
                g2.setColor(color);
                g2.fillRoundRect(0, 0, 5, getHeight(), 15, 15);
            }
        };
        card.setLayout(new BorderLayout(15, 10));
        card.setBorder(new EmptyBorder(20, 20, 20, 20));
        card.setOpaque(false);

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        iconLbl.setForeground(color);
        card.add(iconLbl, BorderLayout.WEST);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLbl.setForeground(new Color(50, 50, 50));
        valueLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblText = new JLabel(label);
        lblText.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblText.setForeground(new Color(120, 120, 120));
        lblText.setAlignmentX(Component.LEFT_ALIGNMENT);

        textPanel.add(valueLbl);
        textPanel.add(lblText);
        card.add(textPanel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createFeaturedBikes() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel header = new JLabel("🌟 Featured Vehicles");
        header.setFont(new Font("Segoe UI", Font.BOLD, 18));
        header.setForeground(new Color(50, 50, 50));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setBorder(new EmptyBorder(0, 0, 15, 0));
        panel.add(header);

        JPanel featuredCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            }
        };
        featuredCard.setLayout(new BoxLayout(featuredCard, BoxLayout.Y_AXIS));
        featuredCard.setBorder(new EmptyBorder(20, 20, 20, 20));
        featuredCard.setOpaque(false);
        featuredCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Real Indian market scooters and bicycles
        String[][] bikes = {
                { "🛵 Honda Activa 6G", "110cc, Most popular", "Available", "₹400/day" },
                { "🛵 TVS Jupiter 125", "125cc, Premium comfort", "Available", "₹450/day" },
                { "🛵 Suzuki Access 125", "125cc, Stylish & sporty", "Available", "₹420/day" },
                { "🚲 Hero Ranger DTB", "Mountain bicycle, Geared", "Available", "₹200/day" },
                { "🚲 Firefox Bikes", "Hybrid bicycle, City ride", "Available", "₹180/day" }
        };

        for (String[] bike : bikes) {
            JPanel bikeItem = new JPanel(new BorderLayout(10, 0));
            bikeItem.setOpaque(false);
            bikeItem.setBorder(new EmptyBorder(10, 0, 10, 0));
            bikeItem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

            JLabel icon = new JLabel(bike[0]);
            icon.setFont(new Font("Segoe UI", Font.BOLD, 14));
            icon.setForeground(new Color(50, 50, 50));
            bikeItem.add(icon, BorderLayout.WEST);

            JPanel details = new JPanel();
            details.setOpaque(false);
            details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
            JLabel desc = new JLabel(bike[1]);
            desc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            desc.setForeground(new Color(120, 120, 120));
            JLabel status = new JLabel(bike[2]);
            status.setFont(new Font("Segoe UI", Font.BOLD, 10));
            status.setForeground(new Color(76, 175, 80));
            details.add(desc);
            details.add(status);
            bikeItem.add(details, BorderLayout.CENTER);

            JLabel price = new JLabel(bike[3]);
            price.setFont(new Font("Segoe UI", Font.BOLD, 13));
            price.setForeground(new Color(33, 150, 243));
            bikeItem.add(price, BorderLayout.EAST);

            featuredCard.add(bikeItem);
        }

        JButton viewAllBtn = new JButton("View All Vehicles →");
        viewAllBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        viewAllBtn.setForeground(new Color(33, 150, 243));
        viewAllBtn.setBackground(Color.WHITE);
        viewAllBtn.setBorderPainted(false);
        viewAllBtn.setFocusPainted(false);
        viewAllBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        viewAllBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        viewAllBtn.addActionListener(_ -> cardLayout.show(contentPanel, "BIKES"));
        featuredCard.add(Box.createVerticalStrut(10));
        featuredCard.add(viewAllBtn);

        panel.add(featuredCard);
        return panel;
    }

    private JPanel createQuickActions() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel header = new JLabel("⚡ Quick Actions");
        header.setFont(new Font("Segoe UI", Font.BOLD, 18));
        header.setForeground(new Color(50, 50, 50));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setBorder(new EmptyBorder(0, 0, 15, 0));
        panel.add(header);

        JPanel actionsCard = new JPanel();
        actionsCard.setLayout(new BoxLayout(actionsCard, BoxLayout.Y_AXIS));
        actionsCard.setOpaque(false);
        actionsCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton[] actionBtns = {
                createActionButton("� Rent a Vehicle", "Start a new rental", new Color(76, 175, 80), "RENT"),
                createActionButton("↩️ Return Vehicle", "Complete your rental", new Color(255, 152, 0), "RETURN"),
                createActionButton("🔍 Browse All", "See all available vehicles", new Color(33, 150, 243), "BIKES")
        };

        if (currentUser.isAdmin()) {
            JButton[] adminBtns = {
                    createActionButton("⚙️ Manage Fleet", "Add/edit vehicles", new Color(156, 39, 176), "MANAGE"),
                    createActionButton("📊 View Reports", "Analytics & insights", new Color(233, 30, 99), "REPORTS")
            };
            for (JButton btn : adminBtns) {
                actionsCard.add(btn);
                actionsCard.add(Box.createVerticalStrut(10));
            }
        }

        for (JButton btn : actionBtns) {
            actionsCard.add(btn);
            actionsCard.add(Box.createVerticalStrut(10));
        }

        panel.add(actionsCard);
        return panel;
    }

    private JButton createActionButton(String title, String desc, Color color, String panelName) {
        JButton btn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (getModel().isRollover()) {
                    g2.setColor(color.brighter());
                } else {
                    g2.setColor(color);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
        };

        btn.setLayout(new BorderLayout(10, 5));
        btn.setBorder(new EmptyBorder(15, 20, 15, 20));
        btn.setOpaque(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLbl.setForeground(Color.WHITE);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel descLbl = new JLabel(desc);
        descLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        descLbl.setForeground(new Color(255, 255, 255, 200));
        descLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        textPanel.add(titleLbl);
        textPanel.add(descLbl);

        btn.add(textPanel, BorderLayout.CENTER);
        btn.addActionListener(_ -> cardLayout.show(contentPanel, panelName));

        return btn;
    }

    private void logout() {
        if (ModernDialog.showConfirm(this, "Are you sure you want to logout?",
                "Confirm Logout") == JOptionPane.YES_OPTION) {
            new ModernLoginFrame().setVisible(true);
            dispose();
        }
    }

    public void refreshBikeList() {
        if (bikeListPanel != null) {
            bikeListPanel.refreshBikes();
        }
    }

    public void refreshBikeManagement() {
        if (bikeManagementPanel != null) {
            bikeManagementPanel.refreshTable();
        }
    }

    public void refreshReports() {
        if (reportsPanel != null) {
            reportsPanel.refreshReports();
        }
    }

    @Override
    public void onEvent(EventManager.EventType eventType, Object data) {
        System.out.println("🎯 Dashboard received event: " + eventType);
        SwingUtilities.invokeLater(() -> {
            switch (eventType) {
                case BIKE_ADDED:
                case BIKE_UPDATED:
                case BIKE_DELETED:
                case BIKE_AVAILABILITY_CHANGED:
                    refreshBikeList();
                    refreshBikeManagement();
                    break;
                case RENTAL_CREATED:
                case RENTAL_COMPLETED:
                    refreshBikeList();
                    refreshReports();
                    break;
                case USER_REGISTERED:
                case USER_UPDATED:
                    // Could refresh user-related panels if they exist
                    break;
                case SYSTEM_INITIALIZED:
                    refreshBikeList();
                    refreshBikeManagement();
                    refreshReports();
                    break;
            }
        });
    }
}
