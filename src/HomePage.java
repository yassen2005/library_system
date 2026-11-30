
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class HomePage extends JFrame {

    private final Color SIDEBAR_BG = new Color(23, 42, 70);
    private final Color SIDEBAR_HOVER = new Color(35, 60, 95);
    private final Color SIDEBAR_ACTIVE = new Color(52, 98, 184);
    private final Color MAIN_BG = new Color(248, 249, 252);

    private JPanel activeNavPanel;
    private JPanel contentPanel;
    private String username;

    public HomePage(String username) {
        this.username = username;
        setTitle("Library Management System");
        setSize(1100, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(createSidebar(), BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);
    }

    // ──────────────────────────────────────────────
    //  SIDEBAR
    // ──────────────────────────────────────────────
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(220, getHeight()));

        // ── Logo ──
        JPanel logoPanel = new JPanel();
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));
        logoPanel.setBackground(SIDEBAR_BG);
        logoPanel.setBorder(new EmptyBorder(30, 0, 25, 0));

        JLabel icon = new JLabel("📚");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title1 = new JLabel("LIBRARY");
        title1.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title1.setForeground(Color.WHITE);
        title1.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title2 = new JLabel("MANAGEMENT SYSTEM");
        title2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        title2.setForeground(new Color(180, 195, 220));
        title2.setAlignmentX(Component.CENTER_ALIGNMENT);

        logoPanel.add(icon);
        logoPanel.add(Box.createVerticalStrut(8));
        logoPanel.add(title1);
        logoPanel.add(Box.createVerticalStrut(3));
        logoPanel.add(title2);

        sidebar.add(logoPanel, BorderLayout.NORTH);

        // ── Nav items ──
        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(SIDEBAR_BG);

        String[][] items = {
            {"🏠", "Home"},
            {"➕", "Add Book"},
            {"📋", "View Books"},
            {"🔍", "Search Books"},
            {"📤", "Borrow Book"},
            {"📥", "Return Book"},
            {"📊", "Statistics"},
            {"✏️", "Update Book"},
            
        };

        for (int i = 0; i < items.length; i++) {
            nav.add(createNavItem(items[i][0], items[i][1], i == 0));
        }

        sidebar.add(nav, BorderLayout.CENTER);

        // ── Admin footer ──
        JPanel adminPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        adminPanel.setBackground(new Color(15, 30, 55));

        JLabel adminIcon = new JLabel("👤");
        adminIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));

        JPanel adminText = new JPanel();
        adminText.setLayout(new BoxLayout(adminText, BoxLayout.Y_AXIS));
        adminText.setOpaque(false);

        JLabel adminName = new JLabel("Welcome, " + username);
        adminName.setForeground(Color.WHITE);
        adminName.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JLabel adminRole = new JLabel("Administrator");
        adminRole.setForeground(new Color(180, 195, 220));
        adminRole.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        adminText.add(adminName);
        adminText.add(adminRole);
        adminPanel.add(adminIcon);
        adminPanel.add(adminText);

        sidebar.add(adminPanel, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel createNavItem(String emoji, String text, boolean isActive) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 12));
        panel.setBackground(isActive ? SIDEBAR_ACTIVE : SIDEBAR_BG);
        panel.setMaximumSize(new Dimension(220, 48));
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        if (isActive) {
            activeNavPanel = panel;
        }

        JLabel emojiLbl = new JLabel(emoji);
        emojiLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));

        JLabel textLbl = new JLabel(text);
        textLbl.setForeground(Color.WHITE);
        textLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        panel.add(emojiLbl);
        panel.add(textLbl);

        panel.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (panel != activeNavPanel) {
                    panel.setBackground(SIDEBAR_HOVER);
                }
            }

            public void mouseExited(MouseEvent e) {
                if (panel != activeNavPanel) {
                    panel.setBackground(SIDEBAR_BG);
                }
            }

            public void mouseClicked(MouseEvent e) {
                if (activeNavPanel != null) {
                    activeNavPanel.setBackground(SIDEBAR_BG);
                }
                panel.setBackground(SIDEBAR_ACTIVE);
                activeNavPanel = panel;
                handleNav(text);
            }
        });
        return panel;
    }

    // ──────────────────────────────────────────────
    //  NAV ROUTING
    // ──────────────────────────────────────────────
    private void handleNav(String text) {
        switch (text) {
            case "Home":
                contentPanel.removeAll();
                contentPanel.add(createCards(), BorderLayout.CENTER);
                contentPanel.revalidate();
                contentPanel.repaint();
                break;
            case "View Books":
                showBooksTable();
                break;
            case "Add Book":
                openAddBook();
                break;
            case "Search Books":
                openSearchBook();
                break;
            case "Borrow Book":
                openBorrowBook();
                break;
            case "Return Book":
                openReturnBook();
                break;
            case "Statistics":
                showStatistics();
                break;    
            case "Update Book":
                openUpdateBook();
                break;
        }
    }

    // ──────────────────────────────────────────────
    //  MAIN CONTENT
    // ──────────────────────────────────────────────
    private JPanel createMainContent() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(MAIN_BG);

        // Header
        JLabel header = new JLabel("HOME");
        header.setFont(new Font("Segoe UI", Font.BOLD, 48));
        header.setForeground(new Color(25, 45, 75));
        header.setHorizontalAlignment(SwingConstants.CENTER);
        header.setBorder(new EmptyBorder(35, 0, 25, 0));
        mainPanel.add(header, BorderLayout.NORTH);

        // Cards
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(MAIN_BG);
        contentPanel.add(createCards(), BorderLayout.CENTER);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)),
                new EmptyBorder(12, 25, 12, 25)));

        JLabel projectLbl = new JLabel("Advanced Software Project");
        projectLbl.setForeground(new Color(150, 160, 170));
        projectLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));

        SimpleDateFormat timeFmt = new SimpleDateFormat("hh:mm:ss a");
        SimpleDateFormat dateFmt = new SimpleDateFormat("dd/MM/yyyy");
        JLabel timeLbl = new JLabel("🕒 " + timeFmt.format(new Date()) + "    📅 " + dateFmt.format(new Date()));
        timeLbl.setForeground(new Color(150, 160, 170));
        timeLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        new Timer(1000, e -> timeLbl.setText("🕒 " + timeFmt.format(new Date()) + "    📅 " + dateFmt.format(new Date()))).start();

        footer.add(projectLbl, BorderLayout.WEST);
        footer.add(timeLbl, BorderLayout.EAST);
        mainPanel.add(footer, BorderLayout.SOUTH);

        return mainPanel;
    }

    private JPanel createCards() {
        String[][] cards = {
            {"➕", "ADD BOOK"},
            {"📋", "VIEW BOOKS"},
            {"🔍", "SEARCH BOOKS"},
            {"📤", "BORROW BOOK"},
            {"📥", "RETURN BOOK"}
        };
        Color[] colors = {
            new Color(54, 104, 201),
            new Color(76, 175, 80),
            new Color(229, 57, 53),
            new Color(142, 68, 173),
            new Color(26, 188, 156)
        };

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 15));
        row1.setBackground(MAIN_BG);
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 15));
        row2.setBackground(MAIN_BG);

        for (int i = 0; i < 3; i++) {
            row1.add(new DashboardCard(cards[i][0], cards[i][1], colors[i]));
        }
        for (int i = 3; i < 5; i++) {
            row2.add(new DashboardCard(cards[i][0], cards[i][1], colors[i]));
        }

        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBackground(MAIN_BG);
        container.add(row1);
        container.add(row2);
        return container;
    }

    // ──────────────────────────────────────────────
    //  DASHBOARD CARD
    // ──────────────────────────────────────────────
    class DashboardCard extends JPanel {

        private final String emoji, title;
        private final Color accent;
        private boolean hover = false;

        DashboardCard(String emoji, String title, Color accent) {
            this.emoji = emoji;
            this.title = title;
            this.accent = accent;
            setPreferredSize(new Dimension(200, 140));
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                public void mouseClicked(MouseEvent e) {
                    switch (title.trim().toUpperCase()) {
                        case "VIEW BOOKS":
                            showBooksTable();
                            break;
                        case "ADD BOOK":
                            openAddBook();
                            break;
                        case "SEARCH BOOKS":
                            openSearchBook();
                            break;
                        case "BORROW BOOK":
                            openBorrowBook();
                            break;
                        case "RETURN BOOK":
                            openReturnBook();
                            break;
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();

            // Card background
            g2.setColor(hover ? new Color(248, 251, 255) : Color.WHITE);
            g2.fillRoundRect(2, 2, w - 4, h - 4, 12, 12);

            // Border
            g2.setColor(hover ? accent.brighter() : new Color(220, 225, 235));
            g2.setStroke(new BasicStroke(hover ? 2f : 1.5f));
            g2.drawRoundRect(2, 2, w - 4, h - 4, 12, 12);

            // Bottom accent bar
            g2.setColor(accent);
            g2.fillRoundRect(2, h - 7, w - 4, 5, 4, 4);
            g2.fillRect(2, h - 9, w - 4, 4);

            // Emoji
            g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
            FontMetrics fmE = g2.getFontMetrics();
            g2.drawString(emoji, (w - fmE.stringWidth(emoji)) / 2, 65);

            // Title
            g2.setColor(new Color(30, 40, 60));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            FontMetrics fmT = g2.getFontMetrics();
            g2.drawString(title, (w - fmT.stringWidth(title)) / 2, h - 22);
        }
    }

    // ──────────────────────────────────────────────
    //  DB HELPERS  (logic unchanged)
    // ──────────────────────────────────────────────
    private Connection getConnection() throws SQLException {
        return DBConnection.getConnection();
    }

    private void openAddBook() {
        JDialog dialog = new JDialog(this, "Add Book", true);
        dialog.setSize(400, 260);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel p = new JPanel(null);
        p.setBackground(Color.WHITE);

        JLabel l1 = new JLabel("Title:");
        l1.setBounds(30, 30, 80, 25);
        JTextField title = new JTextField();
        title.setBounds(120, 30, 220, 28);

        JLabel l2 = new JLabel("Author:");
        l2.setBounds(30, 75, 80, 25);
        JTextField author = new JTextField();
        author.setBounds(120, 75, 220, 28);

        JLabel l3 = new JLabel("Price:");
        l3.setBounds(30, 120, 80, 25);
        JTextField price = new JTextField();
        price.setBounds(120, 120, 220, 28);

        JButton save = new JButton("Save");
        save.setBounds(120, 175, 110, 32);

        p.add(l1);
        p.add(title);
        p.add(l2);
        p.add(author);
        p.add(l3);
        p.add(price);
        p.add(save);

        save.addActionListener(e -> {
            try (Connection con = getConnection();
                    PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO Books (Title, Author, Price, IsBorrowed) VALUES (?, ?, ?, 0)")) {
                ps.setString(1, title.getText());
                ps.setString(2, author.getText());
                ps.setDouble(3, Double.parseDouble(price.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(dialog, "Added Successfully!");
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage());
            }
        });

        dialog.add(p);
        dialog.setVisible(true);
    }

    private void showBooksTable() {
        String[] cols = {"ID", "Title", "Author", "Price"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        try (Connection con = getConnection();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery("SELECT * FROM Books")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("BookID"), rs.getString("Title"),
                    rs.getString("Author"), rs.getDouble("Price")});
            }
            JTable table = new JTable(model);
            JScrollPane sp = new JScrollPane(table);
            contentPanel.removeAll();
            contentPanel.add(sp, BorderLayout.CENTER);
            contentPanel.revalidate();
            contentPanel.repaint();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void openSearchBook() {
        JDialog dialog = new JDialog(this, "Search Books", true);
        dialog.setSize(450, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel p = new JPanel(null);
        p.setBackground(Color.WHITE);

        JLabel lbl = new JLabel("Title:");
        lbl.setBounds(30, 30, 80, 25);
        JTextField searchField = new JTextField();
        searchField.setBounds(120, 30, 220, 28);
        JButton searchBtn = new JButton("Search");
        searchBtn.setBounds(120, 70, 110, 30);

        JTable table = new JTable();
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(30, 115, 370, 150);

        p.add(lbl);
        p.add(searchField);
        p.add(searchBtn);
        p.add(scroll);

        searchBtn.addActionListener(e -> {
            try (Connection con = getConnection();
                    PreparedStatement ps = con.prepareStatement(
                            "SELECT * FROM Books WHERE Title LIKE ?")) {
                ps.setString(1, "%" + searchField.getText() + "%");
                ResultSet rs = ps.executeQuery();
                DefaultTableModel model = new DefaultTableModel(
                        new String[]{"ID", "Title", "Author", "Price"}, 0);
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("BookID"), rs.getString("Title"),
                        rs.getString("Author"), rs.getDouble("Price")});
                }
                table.setModel(model);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage());
            }
        });

        dialog.add(p);
        dialog.setVisible(true);
    }

    private void openBorrowBook() {
        JDialog dialog = new JDialog(this, "Borrow Book", true);
        dialog.setSize(380, 175);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel p = new JPanel(null);
        p.setBackground(Color.WHITE);

        JLabel lbl = new JLabel("Book Title:");
        lbl.setBounds(30, 30, 120, 25);
        JTextField tf = new JTextField();
        tf.setBounds(155, 30, 180, 28);
        JButton btn = new JButton("Borrow");
        btn.setBounds(130, 80, 110, 30);

        p.add(lbl);
        p.add(tf);
        p.add(btn);

        btn.addActionListener(e -> {
            try (Connection con = getConnection();
                    PreparedStatement ps = con.prepareStatement(
                            "UPDATE Books SET IsBorrowed = 1 WHERE Title = ?")) {
                ps.setString(1, tf.getText());
                int rows = ps.executeUpdate();
                JOptionPane.showMessageDialog(dialog,
                        rows > 0 ? "Borrowed Successfully!" : "Book Not Found!");
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage());
            }
        });

        dialog.add(p);
        dialog.setVisible(true);
    }

    private void openReturnBook() {
        JDialog dialog = new JDialog(this, "Return Book", true);
        dialog.setSize(380, 175);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel p = new JPanel(null);
        p.setBackground(Color.WHITE);

        JLabel lbl = new JLabel("Book Title:");
        lbl.setBounds(30, 30, 120, 25);
        JTextField tf = new JTextField();
        tf.setBounds(155, 30, 180, 28);
        JButton btn = new JButton("Return");
        btn.setBounds(130, 80, 110, 30);

        p.add(lbl);
        p.add(tf);
        p.add(btn);

        btn.addActionListener(e -> {
            try (Connection con = getConnection();
                    PreparedStatement ps = con.prepareStatement(
                            "UPDATE Books SET IsBorrowed = 0 WHERE Title = ?")) {
                ps.setString(1, tf.getText());
                int rows = ps.executeUpdate();
                JOptionPane.showMessageDialog(dialog,
                        rows > 0 ? "Returned Successfully!" : "Book Not Found!");
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage());
            }
        });

        dialog.add(p);
        dialog.setVisible(true);
    }

    
private void showStatistics() {

    JDialog dialog = new JDialog(this, "Statistics", true);
    dialog.setSize(420, 320);
    dialog.setLocationRelativeTo(this);
    dialog.setResizable(false);

    JPanel panel = new JPanel();
    panel.setLayout(null);
    panel.setBackground(Color.WHITE);

    JLabel title = new JLabel("BOOK STATISTICS");
    title.setFont(new Font("Segoe UI", Font.BOLD, 20));
    title.setForeground(new Color(25, 45, 75));
    title.setBounds(90, 25, 250, 30);

    JLabel maxLbl = new JLabel();
    maxLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
    maxLbl.setBounds(60, 90, 300, 30);

    JLabel minLbl = new JLabel();
    minLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
    minLbl.setBounds(60, 140, 300, 30);

    JLabel countLbl = new JLabel();
    countLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
    countLbl.setBounds(60, 190, 300, 30);

    try (Connection con = getConnection();
         Statement st = con.createStatement()) {

        ResultSet rs1 = st.executeQuery(
            "SELECT MAX(Price) AS MaxPrice FROM Books");
        rs1.next();
        double maxPrice = rs1.getDouble("MaxPrice");

        ResultSet rs2 = st.executeQuery(
            "SELECT MIN(Price) AS MinPrice FROM Books");
        rs2.next();
        double minPrice = rs2.getDouble("MinPrice");

        ResultSet rs3 = st.executeQuery(
            "SELECT COUNT(*) AS TotalBooks FROM Books");
        rs3.next();
        int totalBooks = rs3.getInt("TotalBooks");

        maxLbl.setText("Maximum Price : " + maxPrice);
        minLbl.setText("Minimum Price : " + minPrice);
        countLbl.setText("Total Books : " + totalBooks);

    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage());
    }

    panel.add(title);
    panel.add(maxLbl);
    panel.add(minLbl);
    panel.add(countLbl);

    dialog.add(panel);
    dialog.setVisible(true);
}
    private void openUpdateBook() {
        JDialog dialog = new JDialog(this, "Update Book", true);
        dialog.setSize(440, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel p = new JPanel(null);
        p.setBackground(Color.WHITE);

        JLabel l1 = new JLabel("Book ID:");
        l1.setBounds(30, 30, 100, 25);
        JTextField idField = new JTextField();
        idField.setBounds(140, 30, 240, 28);

        JLabel l2 = new JLabel("New Title:");
        l2.setBounds(30, 75, 100, 25);
        JTextField titleField = new JTextField();
        titleField.setBounds(140, 75, 240, 28);

        JLabel l3 = new JLabel("New Author:");
        l3.setBounds(30, 120, 100, 25);
        JTextField authorField = new JTextField();
        authorField.setBounds(140, 120, 240, 28);

        JLabel l4 = new JLabel("New Price:");
        l4.setBounds(30, 165, 100, 25);
        JTextField priceField = new JTextField();
        priceField.setBounds(140, 165, 240, 28);

        JButton updateBtn = new JButton("Update");
        updateBtn.setBounds(140, 225, 100, 32);
        JButton deleteBtn = new JButton("Delete");
        deleteBtn.setBounds(255, 225, 100, 32);

        p.add(l1);
        p.add(idField);
        p.add(l2);
        p.add(titleField);
        p.add(l3);
        p.add(authorField);
        p.add(l4);
        p.add(priceField);
        p.add(updateBtn);
        p.add(deleteBtn);

        updateBtn.addActionListener(e -> {
            try (Connection con = getConnection();
                    PreparedStatement ps = con.prepareStatement(
                            "UPDATE Books SET Title=?, Author=?, Price=? WHERE BookID=?")) {
                ps.setString(1, titleField.getText());
                ps.setString(2, authorField.getText());
                ps.setDouble(3, Double.parseDouble(priceField.getText()));
                ps.setInt(4, Integer.parseInt(idField.getText()));
                int rows = ps.executeUpdate();
                JOptionPane.showMessageDialog(dialog,
                        rows > 0 ? "Book Updated Successfully!" : "Book ID Not Found!");
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage());
            }
        });

        deleteBtn.addActionListener(e -> {
            try (Connection con = getConnection();
                    PreparedStatement ps = con.prepareStatement(
                            "DELETE FROM Books WHERE BookID=?")) {
                ps.setInt(1, Integer.parseInt(idField.getText()));
                int rows = ps.executeUpdate();
                JOptionPane.showMessageDialog(dialog,
                        rows > 0 ? "Book Deleted Successfully!" : "Book Not Found!");
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage());
            }
        });

        dialog.add(p);
        dialog.setVisible(true);
    }

    // ──────────────────────────────────────────────
    //  MAIN
    // ──────────────────────────────────────────────
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new HomePage("Admin").setVisible(true));
    }
}
