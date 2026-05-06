package ui;

import model.User;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MainDashboard extends JFrame {

    private static final Color BG_DARK   = new Color(8,  12, 28);
    private static final Color SIDEBAR   = new Color(13, 19, 45);
    private static final Color INDIGO    = new Color(99, 102, 241);
    private static final Color PURPLE    = new Color(168, 85, 247);
    private static final Color TEXT_W    = new Color(241, 245, 249);
    private static final Color TEXT_MUT  = new Color(100, 116, 139);
    private static final Color ACTIVE_BG = new Color(99, 102, 241, 40);

    private final User   currentUser;
    private JPanel       contentArea;
    private JLabel       lblClock;
    private JLabel[]     menuItems;
    private int          activeMenu = 0;

    private static final String[] MENUS = {"POS", "Products", "Stock", "Reports", "Users"};
    private static final String[] ICONS = {"🛒", "📦", "📊", "📈", "👥"};

    public MainDashboard(User user) {
        this.currentUser = user;
        setTitle("Supermarket POS - " + user.getFullName());
        setSize(1280, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setUndecorated(true);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_DARK);

        root.add(buildTopBar(),  BorderLayout.NORTH);
        root.add(buildSidebar(), BorderLayout.WEST);

        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(BG_DARK);
        root.add(contentArea, BorderLayout.CENTER);

        setContentPane(root);
        showPanel(0);
        startClock();
        setVisible(true);
    }

    // ── Top Bar ──────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(null) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(99,102,241,30));
                g2.fillRect(0, getHeight()-1, getWidth(), 1);
                g2.dispose();
            }
        };
        bar.setBackground(new Color(10, 16, 38));
        bar.setPreferredSize(new Dimension(0, 54));

        // Logo text
        JLabel logo = new JLabel("  🛒 SuperMarket POS");
        logo.setFont(new Font("Serif", Font.BOLD, 20));
        logo.setForeground(TEXT_W);
        logo.setBounds(10, 10, 260, 34);
        bar.add(logo);

        // Clock
        lblClock = new JLabel("", SwingConstants.RIGHT);
        lblClock.setFont(new Font("Monospaced", Font.PLAIN, 13));
        lblClock.setForeground(TEXT_MUT);
        lblClock.setBounds(550, 10, 320, 34);
        bar.add(lblClock);

        // User info
        JLabel user = new JLabel(currentUser.getFullName() + "  [" + currentUser.getRole().toUpperCase() + "]");
        user.setFont(new Font("SansSerif", Font.PLAIN, 13));
        user.setForeground(new Color(165, 180, 252));
        user.setBounds(890, 10, 280, 34);
        user.setHorizontalAlignment(SwingConstants.RIGHT);
        bar.add(user);

        // Logout
        JButton logout = new JButton("Logout");
        logout.setBounds(1190, 12, 76, 30);
        logout.setFont(new Font("SansSerif", Font.PLAIN, 12));
        logout.setForeground(new Color(248,113,113));
        logout.setBackground(new Color(239,68,68,30));
        logout.setBorder(BorderFactory.createLineBorder(new Color(239,68,68,80), 1, true));
        logout.setFocusPainted(false);
        logout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logout.addActionListener(e -> { dispose(); new LoginFrame(); });
        bar.add(logout);

        // Drag
        final Point[] dp = {null};
        bar.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { dp[0] = e.getPoint(); }
        });
        bar.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                Point l = getLocation();
                setLocation(l.x + e.getX() - dp[0].x, l.y + e.getY() - dp[0].y);
            }
        });

        return bar;
    }

    // ── Sidebar ──────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel side = new JPanel(null);
        side.setBackground(SIDEBAR);
        side.setPreferredSize(new Dimension(190, 0));

        // Border right
        side.setBorder(BorderFactory.createMatteBorder(0,0,0,1,new Color(99,102,241,30)));

        menuItems = new JLabel[MENUS.length];

        for (int i = 0; i < MENUS.length; i++) {
            // Skip Users menu for cashier
            if (MENUS[i].equals("Users") && !currentUser.isAdmin()) continue;

            final int idx = i;
            JLabel item = new JLabel(ICONS[i] + "  " + MENUS[i]);
            item.setBounds(0, 30 + i * 56, 190, 46);
            item.setFont(new Font("SansSerif", Font.PLAIN, 14));
            item.setForeground(TEXT_MUT);
            item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            item.setBorder(BorderFactory.createEmptyBorder(0, 22, 0, 0));
            item.setOpaque(true);
            item.setBackground(new Color(0,0,0,0));

            item.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) { showPanel(idx); }
                public void mouseEntered(MouseEvent e) {
                    if (activeMenu != idx) item.setForeground(TEXT_W);
                }
                public void mouseExited(MouseEvent e) {
                    if (activeMenu != idx) item.setForeground(TEXT_MUT);
                }
            });

            menuItems[i] = item;
            side.add(item);
        }

        // Version
        JLabel ver = new JLabel("v1.0.0", SwingConstants.CENTER);
        ver.setFont(new Font("SansSerif", Font.PLAIN, 11));
        ver.setForeground(new Color(40,52,70));
        ver.setBounds(0, 680, 190, 20);
        side.add(ver);

        return side;
    }

    // ── Panel Switcher ───────────────────────────────────────
    public void showPanel(int idx) {
        activeMenu = idx;
        // Update sidebar highlights
        if (menuItems != null) {
            for (int i = 0; i < menuItems.length; i++) {
                if (menuItems[i] == null) continue;
                if (i == idx) {
                    menuItems[i].setForeground(Color.WHITE);
                    menuItems[i].setBackground(ACTIVE_BG);
                    menuItems[i].setOpaque(true);
                } else {
                    menuItems[i].setForeground(TEXT_MUT);
                    menuItems[i].setBackground(new Color(0,0,0,0));
                    menuItems[i].setOpaque(false);
                }
            }
        }

        contentArea.removeAll();
        JPanel panel;
        switch (idx) {
            case 0:  panel = new POSPanel(currentUser);     break;
            case 1:  panel = new ProductPanel(currentUser); break;
            case 2:  panel = new StockPanel(currentUser);   break;
            case 3:  panel = new ReportPanel(currentUser);  break;
            case 4:  panel = new UserPanel(currentUser);    break;
            default: panel = new POSPanel(currentUser);
        }
        contentArea.add(panel, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }

    // ── Clock ─────────────────────────────────────────────────
    private void startClock() {
        Timer t = new Timer(1000, e -> {
            lblClock.setText(LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy   HH:mm:ss")));
        });
        t.start();
        t.getActionListeners()[0].actionPerformed(null);
    }
}