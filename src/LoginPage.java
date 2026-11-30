import java.sql.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginPage extends JFrame {

    private final Color NAVY = new Color(8, 25, 50), BLUE = new Color(55, 95, 225);
    private HintTextField usernameField, fullNameField, regUsernameField;
    private HintPasswordField passwordField, regPasswordField, confirmPasswordField;
    private CardLayout cardLayout = new CardLayout();
    private JPanel cardPanel = new JPanel(cardLayout), loginLine, registerLine;
    private JLabel loginTab, registerTab;

    public LoginPage() {
        setTitle("LIBRARY MANAGEMENT SYSTEM");
        setSize(1200, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(null);
        root.setBackground(new Color(230, 235, 242));
        setContentPane(root);

        // ========= الجانب الأيسر =========
        JPanel left = new JPanel(null);
        left.setBackground(NAVY);
        left.setBounds(0, 0, 405, 760);
        root.add(left);

        JLabel logo = new JLabel("📚", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
        logo.setBounds(10, 150, 385, 80);
        left.add(logo);

        JLabel title = new JLabel("<html><center>LIBRARY<br>MANAGEMENT SYSTEM</center></html>", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setBounds(10, 240, 385, 60);
        left.add(title);

        JLabel welcome = new JLabel("✨ Welcome Back! ✨", SwingConstants.CENTER);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcome.setForeground(new Color(115, 135, 255));
        welcome.setBounds(0, 320, 405, 35);
        left.add(welcome);

        // ========= الجانب الأيمن =========
        JPanel right = new JPanel(null);
        right.setBackground(new Color(240, 243, 248));
        right.setBounds(405, 0, 795, 760);
        root.add(right);

        JPanel box = new JPanel(null);
        box.setBackground(Color.WHITE);
        box.setBounds(115, 50, 580, 610);
        right.add(box);

        loginTab = makeTab(" Login", BLUE, Font.BOLD, 0, box);
        registerTab = makeTab(" Register", Color.GRAY, Font.PLAIN, 290, box);

        new JSeparator() {{ setBounds(0, 88, 580, 1); box.add(this); }};
        loginLine = makeLine(45, true, box);
        registerLine = makeLine(335, false, box);

        cardPanel.setOpaque(false);
        cardPanel.setBounds(45, 125, 490, 450);
        box.add(cardPanel);
        cardPanel.add(loginPanel(), "login");
        cardPanel.add(registerPanel(), "register");

        loginTab.addMouseListener(click(() -> showLogin()));
        registerTab.addMouseListener(click(() -> showRegister()));
    }

    // ========= لوحة تسجيل الدخول =========
    private JPanel loginPanel() {
        JPanel p = new JPanel(null);
        p.setOpaque(false);
        usernameField = (HintTextField) inputField("  Username", "Enter your username", false, 0, p);
        passwordField = (HintPasswordField) inputField("  Password", "Enter your password", true, 100, p);

        JButton loginBtn = btn("  Login", BLUE, Color.WHITE, 0, 260, 490, 55);
        p.add(loginBtn);

        loginBtn.addActionListener(e -> {
            try (Connection con = DBConnection.getConnection();
                    PreparedStatement ps = con.prepareStatement(
                            "SELECT * FROM Users WHERE Username=? AND Password=?")) {
                ps.setString(1, usernameField.getText());
                ps.setString(2, String.valueOf(passwordField.getPassword()));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(null, "Login Success");
                        new HomePage(usernameField.getText()).setVisible(true);
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(null, "Invalid Username or Password");
                    }
                }
            } catch (Exception ex) { JOptionPane.showMessageDialog(null, ex.getMessage()); }
        });

        JLabel or = new JLabel("── OR ──", SwingConstants.CENTER);
        or.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        or.setForeground(Color.GRAY);
        or.setBounds(0, 330, 490, 25);
        p.add(or);

        JButton createBtn = btn(" Create New Account", Color.WHITE, new Color(38, 75, 170), 0, 370, 490, 55);
        createBtn.setBorder(BorderFactory.createLineBorder(new Color(38, 75, 170), 2));
        p.add(createBtn);
        createBtn.addActionListener(e -> showRegister());

        return p;
    }

    // ========= لوحة التسجيل =========
    private JPanel registerPanel() {
        JPanel p = new JPanel(null);
        p.setOpaque(false);
        fullNameField = (HintTextField) inputField("  Full Name", "Enter your full name", false, 0, p);
        regUsernameField = (HintTextField) inputField(" Username", "Enter your username", false, 88, p);
        regPasswordField = (HintPasswordField) inputField("  Password", "Enter your password", true, 176, p);
        confirmPasswordField = (HintPasswordField) inputField(" Confirm", "Confirm your password", true, 264, p);

        JButton regBtn = btn("✅  Register", BLUE, Color.WHITE, 0, 360, 490, 55);
        p.add(regBtn);

        regBtn.addActionListener(e -> {
            try {
                String fullName = fullNameField.getText(), username = regUsernameField.getText();
                String password = new String(regPasswordField.getPassword()).trim();
                String confirm = new String(confirmPasswordField.getPassword()).trim();
                if (password.isEmpty() || confirm.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please fill all fields!"); return;
                }
                if (!password.equals(confirm)) {
                    JOptionPane.showMessageDialog(null, "Passwords do not match!"); return;
                }
                try (Connection con = DBConnection.getConnection();
                        PreparedStatement ps = con.prepareStatement(
                                "INSERT INTO Users (FullName, Username, Password) VALUES (?, ?, ?)")) {
                    ps.setString(1, fullName);
                    ps.setString(2, username);
                    ps.setString(3, password);
                    ps.executeUpdate();
                }
                JOptionPane.showMessageDialog(null, "Registered Successfully!");
                showLogin();
            } catch (Exception ex) { JOptionPane.showMessageDialog(null, ex.getMessage()); }
        });

        JLabel back = new JLabel("⬅ Already have an account? Login", SwingConstants.CENTER);
        back.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        back.setForeground(new Color(38, 75, 170));
        back.setCursor(new Cursor(Cursor.HAND_CURSOR));
        back.setBounds(0, 425, 490, 25);
        p.add(back);
        back.addMouseListener(click(() -> showLogin()));

        return p;
    }

    // ========= Helper Methods =========
    private JLabel makeTab(String text, Color c, int style, int x, JPanel parent) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", style, 20));
        l.setForeground(c);
        l.setBounds(x, 25, 290, 55);
        l.setCursor(new Cursor(Cursor.HAND_CURSOR));
        parent.add(l);
        return l;
    }

    private JPanel makeLine(int x, boolean visible, JPanel parent) {
        JPanel p = new JPanel();
        p.setBackground(BLUE);
        p.setBounds(x, 88, 200, 3);
        p.setVisible(visible);
        parent.add(p);
        return p;
    }

    private JButton btn(String text, Color bg, Color fg, int x, int y, int w, int h) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 17));
        b.setBackground(bg); b.setForeground(fg);
        b.setFocusPainted(false); b.setBounds(x, y, w, h);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JComponent inputField(String title, String hint, boolean isPass, int y, JPanel parent) {
        JPanel box = new JPanel(null);
        box.setBackground(Color.WHITE);
        box.setBorder(BorderFactory.createLineBorder(new Color(210, 215, 225)));
        box.setBounds(0, y, 490, 75);

        JLabel t = new JLabel(title);
        t.setFont(new Font("Segoe UI", Font.BOLD, 16));
        t.setBounds(20, 8, 300, 24);
        box.add(t);

        JComponent field;
        if (isPass) { field = new HintPasswordField(hint); field.setBounds(20, 38, 440, 28); }
        else { field = new HintTextField(hint); field.setBounds(20, 38, 440, 28); }
        field.setBorder(null);
        box.add(field);
        parent.add(box);
        return field;
    }

    private MouseAdapter click(Runnable r) {
        return new MouseAdapter() { public void mouseClicked(MouseEvent e) { r.run(); } };
    }

    private void showLogin() {
        cardLayout.show(cardPanel, "login");
        loginTab.setForeground(BLUE); loginTab.setFont(new Font("Segoe UI", Font.BOLD, 20));
        registerTab.setForeground(Color.GRAY); registerTab.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        loginLine.setVisible(true); registerLine.setVisible(false);
    }

    private void showRegister() {
        cardLayout.show(cardPanel, "register");
        registerTab.setForeground(BLUE); registerTab.setFont(new Font("Segoe UI", Font.BOLD, 20));
        loginTab.setForeground(Color.GRAY); loginTab.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        loginLine.setVisible(false); registerLine.setVisible(true);
    }

    // ========= Hint Text Fields =========
    static class HintTextField extends JTextField {
        private final String hint;
        HintTextField(String hint) {
            this.hint = hint;
            setForeground(Color.GRAY); setFont(new Font("Segoe UI", Font.PLAIN, 15)); setOpaque(false);
            addFocusListener(new FocusAdapter() {
                public void focusGained(FocusEvent e) { if (getText().equals(hint)) { setText(""); setForeground(Color.BLACK); } }
                public void focusLost(FocusEvent e) { if (getText().isEmpty()) { setText(hint); setForeground(Color.GRAY); } }
            });
        }
    }

    static class HintPasswordField extends JPasswordField {
        private final String hint;
        HintPasswordField(String hint) {
            this.hint = hint; setText(hint); setEchoChar((char) 0);
            setForeground(Color.GRAY); setFont(new Font("Segoe UI", Font.PLAIN, 15)); setOpaque(false);
            addFocusListener(new FocusAdapter() {
                public void focusGained(FocusEvent e) { if (String.valueOf(getPassword()).equals(hint)) { setText(""); setEchoChar('●'); setForeground(Color.BLACK); } }
                public void focusLost(FocusEvent e) { if (String.valueOf(getPassword()).isEmpty()) { setText(hint); setEchoChar((char) 0); setForeground(Color.GRAY); } }
            });
        }
    }

    public static void main(String[] args) { SwingUtilities.invokeLater(() -> new LoginPage().setVisible(true)); }
}