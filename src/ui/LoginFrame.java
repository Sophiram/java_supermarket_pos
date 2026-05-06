package ui;

import db.DBConnection;
import model.User;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.*;

public class LoginFrame extends JFrame {

    private static final Color BG       = new Color(8,  12, 28);
    private static final Color CARD     = new Color(16, 24, 52);
    private static final Color INDIGO   = new Color(99, 102, 241);
    private static final Color PURPLE   = new Color(168, 85, 247);
    private static final Color GREEN    = new Color(34, 197, 94);
    private static final Color TEXT_W   = new Color(241, 245, 249);
    private static final Color TEXT_MUT = new Color(100, 116, 139);
    private static final Color BORDER   = new Color(51,  65,  85);

    private JTextField     tfUser;
    private JPasswordField tfPass;
    private JLabel         lblErr;

    public LoginFrame() {
        setTitle("Supermarket POS - Login");
        setSize(420, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setUndecorated(true);
        setBackground(new Color(0,0,0,0));

        JPanel root = buildUI();
        setContentPane(root);

        final Point[] drag = {null};
        root.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { drag[0] = e.getPoint(); }
        });
        root.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                Point l = getLocation();
                setLocation(l.x + e.getX() - drag[0].x, l.y + e.getY() - drag[0].y);
            }
        });
        setVisible(true);
    }

    private JPanel buildUI() {
        JPanel root = new JPanel(null) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                g2.setColor(new Color(99,102,241,25));
                g2.fillOval(-60, -80, 280, 280);
                g2.setColor(new Color(168,85,247,18));
                g2.fillOval(getWidth()-140, getHeight()-160, 240, 240);
                g2.setColor(new Color(99,102,241,55));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(1,1,getWidth()-2,getHeight()-2,24,24);
                g2.dispose();
            }
        };

        int W = 420;

        // Close
        JButton close = glowBtn("✕", new Color(239,68,68,90));
        close.setBounds(378, 14, 28, 28);
        close.addActionListener(e -> System.exit(0));
        root.add(close);

        // Logo
        JPanel logo = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int cx=getWidth()/2, cy=getHeight()/2, r=34;
                GradientPaint gp = new GradientPaint(cx-r,cy-r,INDIGO,cx+r,cy+r,PURPLE);
                g2.setPaint(gp); g2.fillOval(cx-r,cy-r,r*2,r*2);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif",Font.BOLD,28));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("🛒", cx - fm.stringWidth("🛒")/2 - 2, cy + fm.getAscent()/2 - 2);
                g2.dispose();
            }
        };
        logo.setOpaque(false);
        logo.setBounds(W/2-38, 48, 76, 76);
        root.add(logo);

        // Title
        JLabel title = new JLabel("SuperMarket POS", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 26));
        title.setForeground(TEXT_W);
        title.setBounds(0, 138, W, 34);
        root.add(title);

        JLabel sub = new JLabel("Sign in to your account", SwingConstants.CENTER);
        sub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sub.setForeground(TEXT_MUT);
        sub.setBounds(0, 174, W, 22);
        root.add(sub);

        // Card
        JPanel card = roundCard(CARD);
        card.setLayout(null);
        card.setBounds(36, 208, 348, 282);
        root.add(card);

        // Username
        label(card, "USERNAME", 18, 18);
        tfUser = roundField("admin");
        tfUser.setBounds(18, 36, 312, 42);
        card.add(tfUser);

        // Password
        label(card, "PASSWORD", 18, 96);
        tfPass = roundPassField("admin123");
        tfPass.setBounds(18, 114, 312, 42);
        card.add(tfPass);

        // Error
        lblErr = new JLabel("", SwingConstants.CENTER);
        lblErr.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblErr.setForeground(new Color(248,113,113));
        lblErr.setBounds(0, 170, 348, 22);
        card.add(lblErr);

        // Login btn
        GradBtn btnLogin = new GradBtn("Login  →");
        btnLogin.setBounds(18, 196, 312, 48);
        btnLogin.addActionListener(e -> doLogin());
        card.add(btnLogin);

        // Hint
        JLabel hint = new JLabel("admin / admin123   |   cashier1 / cashier123", SwingConstants.CENTER);
        hint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        hint.setForeground(new Color(55,65,85));
        hint.setBounds(0, 252, 348, 20);
        card.add(hint);

        // Footer
        JLabel footer = new JLabel("Supermarket POS v1.0  •  Drag to move", SwingConstants.CENTER);
        footer.setFont(new Font("SansSerif", Font.PLAIN, 11));
        footer.setForeground(new Color(40,52,70));
        footer.setBounds(0, 494, W, 18);
        root.add(footer);

        // Enter key
        tfPass.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) { if (e.getKeyCode()==KeyEvent.VK_ENTER) doLogin(); }
        });

        return root;
    }

    private void doLogin() {
        String u = tfUser.getText().trim();
        String p = new String(tfPass.getPassword()).trim();
        if (u.isEmpty() || p.isEmpty()) { lblErr.setText("Please enter username and password."); return; }

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM users WHERE username=? AND password=? AND active=1");
            ps.setString(1, u); ps.setString(2, p);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setFullName(rs.getString("full_name"));
                user.setRole(rs.getString("role"));
                dispose();
                new MainDashboard(user);
            } else {
                lblErr.setText("Invalid username or password.");
                tfPass.setText("");
            }
        } catch (Exception ex) {
            lblErr.setText("DB Error: " + ex.getMessage());
        }
    }

    // ── helpers ──────────────────────────────
    private JButton glowBtn(String txt, Color hov) {
        JButton b = new JButton(txt) {
            protected void paintComponent(Graphics g) {
                if (getModel().isRollover()) {
                    Graphics2D g2=(Graphics2D)g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(hov); g2.fillOval(0,0,getWidth(),getHeight()); g2.dispose();
                }
                super.paintComponent(g);
            }
        };
        b.setOpaque(false); b.setContentAreaFilled(false); b.setBorderPainted(false);
        b.setFocusPainted(false); b.setForeground(TEXT_MUT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JPanel roundCard(Color bg) {
        return new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg); g2.fillRoundRect(0,0,getWidth(),getHeight(),16,16);
                g2.setColor(new Color(99,102,241,55));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,16,16);
                g2.dispose();
            }
        };
    }

    private void label(JPanel parent, String txt, int x, int y) {
        JLabel l = new JLabel(txt);
        l.setFont(new Font("SansSerif",Font.PLAIN,11));
        l.setForeground(TEXT_MUT); l.setBounds(x,y,300,18);
        parent.add(l);
    }

    private JTextField roundField(String val) {
        JTextField tf = new JTextField(val) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(15,23,42));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                g2.setColor(isFocusOwner()?INDIGO:BORDER);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                g2.dispose(); super.paintComponent(g);
            }
        };
        tf.setOpaque(false); tf.setBorder(BorderFactory.createEmptyBorder(8,12,8,12));
        tf.setFont(new Font("SansSerif",Font.PLAIN,14));
        tf.setForeground(TEXT_W); tf.setCaretColor(INDIGO);
        return tf;
    }

    private JPasswordField roundPassField(String val) {
        JPasswordField pf = new JPasswordField(val) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(15,23,42));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                g2.setColor(isFocusOwner()?INDIGO:BORDER);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                g2.dispose(); super.paintComponent(g);
            }
        };
        pf.setOpaque(false); pf.setBorder(BorderFactory.createEmptyBorder(8,12,8,12));
        pf.setFont(new Font("SansSerif",Font.PLAIN,14));
        pf.setForeground(TEXT_W); pf.setCaretColor(INDIGO);
        return pf;
    }
}

class GradBtn extends JButton {
    private boolean hov=false;
    GradBtn(String t) {
        super(t);
        setOpaque(false); setContentAreaFilled(false); setBorderPainted(false);
        setFocusPainted(false);
        setFont(new Font("SansSerif",Font.BOLD,15));
        setForeground(Color.WHITE);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){hov=true;repaint();}
            public void mouseExited(MouseEvent e){hov=false;repaint();}
        });
    }
    protected void paintComponent(Graphics g) {
        Graphics2D g2=(Graphics2D)g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        Color c1=hov?new Color(79,70,229):new Color(99,102,241);
        Color c2=hov?new Color(126,34,206):new Color(168,85,247);
        g2.setPaint(new GradientPaint(0,0,c1,getWidth(),0,c2));
        g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12);
        g2.dispose(); super.paintComponent(g);
    }
}