package ui;

import backend.models.User;
import backend.services.UserService;
import utils.ModernToast;
import utils.ModernDialog;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.prefs.Preferences;

public class ModernLoginFrame extends JFrame {
    private static final Color C1 = new Color(26, 35, 126), C2 = new Color(74, 20, 140),
            C3 = new Color(120, 120, 120), C4 = new Color(220, 220, 220),
            C5 = new Color(245, 245, 245), C6 = new Color(50, 50, 50);
    private static final Font F1 = new Font("Segoe UI", Font.BOLD, 36),
            F2 = new Font("Segoe UI", Font.PLAIN, 15),
            F3 = new Font("Segoe UI", Font.BOLD, 15),
            F4 = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Dimension D1 = new Dimension(400, 50), D2 = new Dimension(400, 600);

    private final JTextField uf;
    private final JPasswordField pf;
    private final JCheckBox cb;
    private final UserService us;
    private final Preferences p;

    public ModernLoginFrame() {
        us = new UserService();
        p = Preferences.userNodeForPackage(getClass());
        uf = createTF("Username");
        pf = createPF("Password");
        cb = createCB();
        init();
        load();
    }

    private void init() {
        setTitle("RENTAMOTO - Login");
        setSize(480, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(true);
        setShape(new RoundRectangle2D.Double(0, 0, 480, 720, 30, 30));
        add(createMP());
    }

    private JPanel createMP() {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, C1, getWidth(), getHeight(), C2));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
            }
        };
        p.setLayout(new GridBagLayout());
        p.add(createLC());
        return p;
    }

    private JPanel createLC() {
        JPanel c = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 25));
                g2.fillRoundRect(8, 8, getWidth() - 8, getHeight() - 8, 30, 30);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 16, getHeight() - 16, 30, 30);
            }
        };
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setOpaque(false);
        c.setPreferredSize(D2);
        c.setBorder(new EmptyBorder(40, 45, 40, 45));
        c.add(createHP());
        c.add(createIP());
        c.add(createTP());
        c.add(createFP());
        c.add(createFTP());
        return c;
    }

    private JPanel createHP() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        p.setOpaque(false);
        p.add(createCloseB());
        p.setMaximumSize(new Dimension(400, 30));
        return p;
    }

    private JPanel createIP() {
        JLabel l = new JLabel("🚴");
        l.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 90));
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.add(l);
        return p;
    }

    private JPanel createTP() {
        JLabel t = new JLabel("RENTAMOTO"), s = new JLabel("Bike Rental Management");
        t.setFont(F1);
        t.setForeground(C1);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);
        s.setFont(F2);
        s.setForeground(C3);
        s.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(t);
        p.add(Box.createVerticalStrut(5));
        p.add(s);
        return p;
    }

    private JPanel createFP() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(Box.createVerticalStrut(40));
        p.add(uf);
        p.add(Box.createVerticalStrut(20));
        p.add(pf);
        p.add(Box.createVerticalStrut(15));
        JPanel cp = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        cp.setOpaque(false);
        cp.add(cb);
        cp.setMaximumSize(new Dimension(400, 30));
        p.add(cp);
        p.add(Box.createVerticalStrut(15));
        JButton lb = createB("Login", C1);
        lb.addActionListener(_ -> login());
        JButton rb = createB("Create Account", C2);
        rb.addActionListener(_ -> showRegistrationDialog());
        p.add(lb);
        p.add(Box.createVerticalStrut(15));
        p.add(rb);
        return p;
    }

    private JPanel createFTP() {
        JLabel l = new JLabel("Powered by RENTAMOTO © 2025");
        l.setFont(F4);
        l.setForeground(new Color(150, 150, 150));
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.add(l);
        return p;
    }

    private JTextField createTF(String ph) {
        JTextField f = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                super.paintComponent(g);
            }
        };
        setupF(f, ph);
        return f;
    }

    private JPasswordField createPF(String ph) {
        JPasswordField f = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                super.paintComponent(g);
            }
        };
        setupPF(f, ph);
        return f;
    }

    private void setupF(JTextField f, String ph) {
        f.setFont(F2);
        f.setForeground(Color.GRAY);
        f.setBackground(C5);
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(C4, 1, true),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)));
        f.setMaximumSize(D1);
        f.setOpaque(false);
        f.setText(ph);
        f.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (f.getText().equals(ph)) {
                    f.setText("");
                    f.setForeground(C6);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (f.getText().isEmpty()) {
                    f.setText(ph);
                    f.setForeground(Color.GRAY);
                }
            }
        });
    }

    private void setupPF(JPasswordField f, String ph) {
        setupF(f, ph);
        f.setEchoChar((char) 0);
        f.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (new String(f.getPassword()).equals(ph)) {
                    f.setText("");
                    f.setForeground(C6);
                    f.setEchoChar('●');
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (f.getPassword().length == 0) {
                    f.setEchoChar((char) 0);
                    f.setText(ph);
                    f.setForeground(Color.GRAY);
                }
            }
        });
        f.addActionListener(_ -> login());
    }

    private JButton createB(String t, Color c) {
        JButton b = new JButton(t) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color col = getModel().isPressed() ? c.darker() : getModel().isRollover() ? c.brighter() : c;
                g2.setColor(col);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2.setColor(getForeground());
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(getText(), x, y);
            }
        };
        b.setFont(F3);
        b.setForeground(Color.WHITE);
        b.setMaximumSize(D1);
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton createCloseB() {
        JButton b = new JButton("×");
        b.setFont(new Font("Arial", Font.BOLD, 24));
        b.setForeground(new Color(150, 150, 150));
        b.setBackground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(35, 35));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setForeground(new Color(231, 76, 60));
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setForeground(new Color(150, 150, 150));
            }
        });
        b.addActionListener(_ -> System.exit(0));
        return b;
    }

    private void login() {
        String u = uf.getText().trim(), pw = new String(pf.getPassword());
        if (u.isEmpty() || u.equals("Username") || pw.isEmpty() || pw.equals("Password")) {
            ModernToast.showToast(this, "Please enter both username and password", ModernToast.ToastType.WARNING);
            return;
        }
        User user = us.login(u, pw);
        if (user != null) {
            save(u);
            ModernToast.showToast(this, "Welcome back, " + user.getName() + "! 🎉", ModernToast.ToastType.SUCCESS);
            Timer t = new Timer(800, _ -> {
                new ModernDashboard(user).setVisible(true);
                dispose();
            });
            t.setRepeats(false);
            t.start();
        } else {
            ModernToast.showToast(this, "Invalid credentials. Please try again!", ModernToast.ToastType.ERROR);
            pf.setText("");
        }
    }

    private void save(String u) {
        if (cb.isSelected()) {
            p.put("rememberedUsername", u);
            p.putBoolean("rememberMe", true);
        } else {
            p.remove("rememberedUsername");
            p.putBoolean("rememberMe", false);
        }
    }

    private void load() {
        if (p.getBoolean("rememberMe", false)) {
            String u = p.get("rememberedUsername", "");
            if (!u.isEmpty()) {
                uf.setText(u);
                uf.setForeground(C6);
            }
        }
    }

    private JCheckBox createCB() {
        JCheckBox c = new JCheckBox("Remember Me");
        c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        c.setForeground(new Color(80, 80, 80));
        c.setOpaque(false);
        c.setFocusPainted(false);
        c.setCursor(new Cursor(Cursor.HAND_CURSOR));
        c.setSelected(p.getBoolean("rememberMe", false));
        return c;
    }

    private void showRegistrationDialog() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 15, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLabel.setForeground(new Color(50, 50, 50));

        JTextField nameField = new JTextField();
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                new EmptyBorder(8, 10, 8, 10)));

        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        usernameLabel.setForeground(new Color(50, 50, 50));

        JTextField usernameField = new JTextField();
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                new EmptyBorder(8, 10, 8, 10)));

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        passwordLabel.setForeground(new Color(50, 50, 50));

        JPasswordField passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                new EmptyBorder(8, 10, 8, 10)));

        JLabel confirmLabel = new JLabel("Confirm Password:");
        confirmLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        confirmLabel.setForeground(new Color(50, 50, 50));

        JPasswordField confirmField = new JPasswordField();
        confirmField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        confirmField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                new EmptyBorder(8, 10, 8, 10)));

        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(usernameLabel);
        panel.add(usernameField);
        panel.add(passwordLabel);
        panel.add(passwordField);
        panel.add(confirmLabel);
        panel.add(confirmField);

        int result = ModernDialog.showInputDialog(this, panel, "Create New Account");

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String confirm = new String(confirmField.getPassword());

            // Validation
            if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
                ModernDialog.showMessage(this,
                        "All fields are required!",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (username.length() < 3) {
                ModernDialog.showMessage(this,
                        "Username must be at least 3 characters long!",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (password.length() < 6) {
                ModernDialog.showMessage(this,
                        "Password must be at least 6 characters long!",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!password.equals(confirm)) {
                ModernDialog.showMessage(this,
                        "Passwords do not match!",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check if username already exists
            if (us.usernameExists(username)) {
                ModernDialog.showMessage(this,
                        "Username already exists! Please choose a different username.",
                        "Registration Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Create new user
            User newUser = new User(0, username, password, name, "user");
            boolean success = us.registerUser(newUser);

            if (success) {
                ModernDialog.showMessage(this,
                        "Account created successfully!\n\nYou can now login with your credentials.",
                        "Registration Successful",
                        JOptionPane.INFORMATION_MESSAGE);

                // Auto-fill username field
                uf.setText(username);
                pf.setText("");
                uf.requestFocus();
            } else {
                ModernDialog.showMessage(this,
                        "Failed to create account. Please try again.",
                        "Registration Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
