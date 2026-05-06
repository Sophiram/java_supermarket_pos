package ui;

import db.DBConnection;
import model.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class POSPanel extends JPanel {

    private static final Color BG      = new Color(8,  12, 28);
    private static final Color CARD    = new Color(16, 24, 52);
    private static final Color INDIGO  = new Color(99, 102, 241);
    private static final Color PURPLE  = new Color(168, 85, 247);
    private static final Color GREEN   = new Color(34, 197, 94);
    private static final Color RED     = new Color(239, 68, 68);
    private static final Color TEXT_W  = new Color(241, 245, 249);
    private static final Color TEXT_M  = new Color(100, 116, 139);
    private static final Color BORDER  = new Color(30, 41, 59);

    private final User currentUser;

    // Cart data
    private final List<CartItem> cart = new ArrayList<>();
    private DefaultTableModel    cartModel;

    // UI refs
    private JTextField  tfSearch;
    private JTable      tblCart;
    private JLabel      lblTotal, lblGrand, lblChange;
    private JTextField  tfDiscount, tfPaid;
    private JComboBox<String> cbPayment;
    private JLabel      lblInvoice;

    public POSPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout(10, 10));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        buildUI();
        newInvoice();
    }

    private void buildUI() {
        // ── Left: Search + Cart ──────────────────────────────
        JPanel left = card();
        left.setLayout(new BorderLayout(0, 10));
        left.setPreferredSize(new Dimension(680, 0));

        // Search bar
        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);

        tfSearch = darkField("Scan barcode or search product...");
        tfSearch.setFont(new Font("SansSerif", Font.PLAIN, 14));
        searchRow.add(tfSearch, BorderLayout.CENTER);

        JButton btnSearch = gradBtn("Search", INDIGO, PURPLE);
        btnSearch.setPreferredSize(new Dimension(100, 42));
        btnSearch.addActionListener(e -> searchProduct());
        searchRow.add(btnSearch, BorderLayout.EAST);

        tfSearch.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) searchProduct();
            }
        });

        // Cart table
        String[] cols = {"#", "Product", "Price", "Qty", "Subtotal", "Del"};
        cartModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return c == 3; }
        };
        tblCart = new JTable(cartModel);
        styleTable(tblCart);
        tblCart.getColumnModel().getColumn(0).setPreferredWidth(30);
        tblCart.getColumnModel().getColumn(1).setPreferredWidth(260);
        tblCart.getColumnModel().getColumn(2).setPreferredWidth(80);
        tblCart.getColumnModel().getColumn(3).setPreferredWidth(60);
        tblCart.getColumnModel().getColumn(4).setPreferredWidth(90);
        tblCart.getColumnModel().getColumn(5).setPreferredWidth(40);

        // Qty edit listener
        cartModel.addTableModelListener(e -> {
            if (e.getColumn() == 3 && e.getFirstRow() >= 0) {
                try {
                    int row = e.getFirstRow();
                    int qty = Integer.parseInt(cartModel.getValueAt(row, 3).toString());
                    if (qty <= 0) { removeFromCart(row); return; }
                    cart.get(row).qty = qty;
                    cart.get(row).subtotal = cart.get(row).price.multiply(BigDecimal.valueOf(qty));
                    cartModel.setValueAt("$" + fmt(cart.get(row).subtotal), row, 4);
                    recalc();
                } catch (NumberFormatException ignored) {}
            }
        });

        // Delete button renderer
        tblCart.getColumn("Del").setCellRenderer((t, v, s, f, r, c) -> {
            JButton b = new JButton("✕");
            b.setForeground(RED); b.setOpaque(false);
            b.setBorderPainted(false); b.setFocusPainted(false);
            return b;
        });
        tblCart.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (tblCart.getSelectedColumn() == 5) removeFromCart(tblCart.getSelectedRow());
            }
        });

        JScrollPane scroll = new JScrollPane(tblCart);
        scroll.setBackground(CARD);
        scroll.getViewport().setBackground(CARD);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));

        left.setBorder(BorderFactory.createEmptyBorder(14,14,14,14));
        left.add(searchRow, BorderLayout.NORTH);
        left.add(scroll, BorderLayout.CENTER);

        // ── Right: Invoice + Payment ─────────────────────────
        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setOpaque(false);

        // Invoice card
        JPanel invoiceCard = card();
        invoiceCard.setLayout(new GridLayout(0, 2, 6, 8));
        invoiceCard.setBorder(BorderFactory.createEmptyBorder(14,14,14,14));

        lblInvoice = new JLabel("-");
        lblInvoice.setForeground(new Color(165,180,252));
        lblInvoice.setFont(new Font("Monospaced", Font.BOLD, 13));

        addRow(invoiceCard, "Invoice No:", lblInvoice);
        addRow(invoiceCard, "Cashier:", lit(currentUser.getFullName()));
        addRow(invoiceCard, "Date:", lit(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));

        // Summary card
        JPanel sumCard = card();
        sumCard.setLayout(new GridLayout(0, 2, 6, 10));
        sumCard.setBorder(BorderFactory.createEmptyBorder(14,14,14,14));

        lblTotal = bigLabel("$0.00");
        lblGrand = bigLabel("$0.00");
        lblGrand.setForeground(GREEN);
        lblGrand.setFont(new Font("SansSerif", Font.BOLD, 22));

        addRow(sumCard, "Subtotal:", lblTotal);

        JPanel discRow = new JPanel(new BorderLayout(4,0));
        discRow.setOpaque(false);
        tfDiscount = darkField("0.00");
        tfDiscount.setHorizontalAlignment(JTextField.RIGHT);
        tfDiscount.addActionListener(e -> recalc());
        discRow.add(tfDiscount);
        addRow(sumCard, "Discount $:", discRow);

        addRow(sumCard, "GRAND TOTAL:", lblGrand);

        // Payment card
        JPanel payCard = card();
        payCard.setLayout(new GridLayout(0, 2, 6, 10));
        payCard.setBorder(BorderFactory.createEmptyBorder(14,14,14,14));

        cbPayment = new JComboBox<>(new String[]{"Cash", "Card"});
        cbPayment.setBackground(new Color(15,23,42));
        cbPayment.setForeground(TEXT_W);
        cbPayment.setFont(new Font("SansSerif", Font.PLAIN, 14));

        addRow(payCard, "Payment:", cbPayment);

        tfPaid = darkField("0.00");
        tfPaid.setHorizontalAlignment(JTextField.RIGHT);
        tfPaid.addActionListener(e -> calcChange());
        addRow(payCard, "Paid $:", tfPaid);

        lblChange = bigLabel("$0.00");
        lblChange.setForeground(new Color(251,191,36));
        addRow(payCard, "Change $:", lblChange);

        // Buttons
        JButton btnPay  = gradBtn("💳  CHECKOUT", GREEN,  new Color(22,163,74));
        JButton btnClear = gradBtn("🗑  CLEAR",   RED,    new Color(185,28,28));
        JButton btnNew  = gradBtn("🆕  NEW SALE", INDIGO, PURPLE);

        btnPay.setPreferredSize(new Dimension(0, 50));
        btnPay.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        btnPay.addActionListener(e -> checkout());

        btnClear.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnClear.addActionListener(e -> clearCart());

        btnNew.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnNew.addActionListener(e -> newInvoice());

        right.add(invoiceCard);
        right.add(Box.createVerticalStrut(10));
        right.add(sumCard);
        right.add(Box.createVerticalStrut(10));
        right.add(payCard);
        right.add(Box.createVerticalStrut(10));
        right.add(btnPay);
        right.add(Box.createVerticalStrut(6));
        right.add(btnClear);
        right.add(Box.createVerticalStrut(6));
        right.add(btnNew);
        right.add(Box.createVerticalGlue());

        add(left,  BorderLayout.CENTER);
        add(right, BorderLayout.EAST);
        right.setPreferredSize(new Dimension(310, 0));
    }

    // ── Business Logic ────────────────────────────────────────
    private void searchProduct() {
        String q = tfSearch.getText().trim();
        if (q.isEmpty()) return;
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT p.*, c.name cat FROM products p " +
                            "LEFT JOIN categories c ON c.id=p.category_id " +
                            "WHERE (p.barcode=? OR p.name LIKE ?) AND p.active=1 LIMIT 20");
            ps.setString(1, q);
            ps.setString(2, "%" + q + "%");
            ResultSet rs = ps.executeQuery();

            List<Product> found = new ArrayList<>();
            while (rs.next()) {
                Product pr = new Product();
                pr.setId(rs.getInt("id"));
                pr.setBarcode(rs.getString("barcode"));
                pr.setName(rs.getString("name"));
                pr.setSellPrice(rs.getBigDecimal("sell_price"));
                pr.setStockQty(rs.getInt("stock_qty"));
                pr.setCategoryName(rs.getString("cat"));
                found.add(pr);
            }

            if (found.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Product not found!", "Search", JOptionPane.WARNING_MESSAGE);
            } else if (found.size() == 1) {
                addToCart(found.get(0));
                tfSearch.setText("");
            } else {
                // Show picker
                String[] names = found.stream().map(p -> p.getName() + " - $" + fmt(p.getSellPrice())).toArray(String[]::new);
                int pick = JOptionPane.showOptionDialog(this, new JList<>(names),
                        "Select Product", JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE, null, null, null);
                if (pick >= 0 && pick < found.size()) { addToCart(found.get(pick)); tfSearch.setText(""); }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void addToCart(Product p) {
        if (p.getStockQty() <= 0) {
            JOptionPane.showMessageDialog(this, "Out of stock!", "Stock", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // Check if already in cart
        for (CartItem ci : cart) {
            if (ci.productId == p.getId()) {
                ci.qty++;
                ci.subtotal = ci.price.multiply(BigDecimal.valueOf(ci.qty));
                refreshCartTable();
                recalc();
                return;
            }
        }
        CartItem item = new CartItem();
        item.productId = p.getId();
        item.name      = p.getName();
        item.price     = p.getSellPrice();
        item.qty       = 1;
        item.subtotal  = p.getSellPrice();
        cart.add(item);
        refreshCartTable();
        recalc();
    }

    private void refreshCartTable() {
        cartModel.setRowCount(0);
        for (int i = 0; i < cart.size(); i++) {
            CartItem ci = cart.get(i);
            cartModel.addRow(new Object[]{i+1, ci.name, "$"+fmt(ci.price), ci.qty, "$"+fmt(ci.subtotal), "✕"});
        }
    }

    private void removeFromCart(int row) {
        if (row < 0 || row >= cart.size()) return;
        cart.remove(row);
        refreshCartTable();
        recalc();
    }

    private void clearCart() {
        cart.clear();
        refreshCartTable();
        recalc();
    }

    private void recalc() {
        BigDecimal total = cart.stream().map(c -> c.subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal disc  = parseDec(tfDiscount.getText());
        BigDecimal grand = total.subtract(disc).max(BigDecimal.ZERO);
        lblTotal.setText("$" + fmt(total));
        lblGrand.setText("$" + fmt(grand));
        calcChange();
    }

    private void calcChange() {
        BigDecimal disc  = parseDec(tfDiscount.getText());
        BigDecimal total = cart.stream().map(c->c.subtotal).reduce(BigDecimal.ZERO,BigDecimal::add);
        BigDecimal grand = total.subtract(disc).max(BigDecimal.ZERO);
        BigDecimal paid  = parseDec(tfPaid.getText());
        BigDecimal change = paid.subtract(grand);
        lblChange.setText("$" + fmt(change.max(BigDecimal.ZERO)));
        lblChange.setForeground(change.compareTo(BigDecimal.ZERO) >= 0 ? new Color(251,191,36) : RED);
    }

    private void checkout() {
        if (cart.isEmpty()) { JOptionPane.showMessageDialog(this,"Cart is empty!"); return; }
        BigDecimal disc  = parseDec(tfDiscount.getText());
        BigDecimal total = cart.stream().map(c->c.subtotal).reduce(BigDecimal.ZERO,BigDecimal::add);
        BigDecimal grand = total.subtract(disc).max(BigDecimal.ZERO);
        BigDecimal paid  = parseDec(tfPaid.getText());
        if (paid.compareTo(grand) < 0 && cbPayment.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Insufficient payment!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            Connection conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Insert sale
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO sales(invoice_no,user_id,total_amount,discount,grand_total,paid_amount,change_amt,payment_type) VALUES(?,?,?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, lblInvoice.getText());
            ps.setInt(2, currentUser.getId());
            ps.setBigDecimal(3, total);
            ps.setBigDecimal(4, disc);
            ps.setBigDecimal(5, grand);
            ps.setBigDecimal(6, paid);
            ps.setBigDecimal(7, paid.subtract(grand).max(BigDecimal.ZERO));
            ps.setString(8, cbPayment.getSelectedItem().toString().toLowerCase());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            int saleId = keys.getInt(1);

            // Insert items + update stock
            for (CartItem ci : cart) {
                PreparedStatement pi = conn.prepareStatement(
                        "INSERT INTO sale_items(sale_id,product_id,qty,unit_price,subtotal) VALUES(?,?,?,?,?)");
                pi.setInt(1, saleId); pi.setInt(2, ci.productId);
                pi.setInt(3, ci.qty); pi.setBigDecimal(4, ci.price); pi.setBigDecimal(5, ci.subtotal);
                pi.executeUpdate();

                PreparedStatement pu = conn.prepareStatement(
                        "UPDATE products SET stock_qty=stock_qty-? WHERE id=?");
                pu.setInt(1, ci.qty); pu.setInt(2, ci.productId);
                pu.executeUpdate();

                PreparedStatement pl = conn.prepareStatement(
                        "INSERT INTO stock_logs(product_id,type,qty,note,user_id) VALUES(?,'out',?,?,?)");
                pl.setInt(1, ci.productId); pl.setInt(2, ci.qty);
                pl.setString(3, "Sale " + lblInvoice.getText());
                pl.setInt(4, currentUser.getId());
                pl.executeUpdate();
            }
            conn.commit();
            conn.setAutoCommit(true);

            showReceipt(lblInvoice.getText(), total, disc, grand, paid, paid.subtract(grand).max(BigDecimal.ZERO));
            newInvoice();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Checkout failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showReceipt(String inv, BigDecimal sub, BigDecimal disc, BigDecimal grand, BigDecimal paid, BigDecimal change) {
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════\n");
        sb.append("       SUPERMARKET POS\n");
        sb.append("═══════════════════════════════\n");
        sb.append("Invoice : ").append(inv).append("\n");
        sb.append("Cashier : ").append(currentUser.getFullName()).append("\n");
        sb.append("Date    : ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))).append("\n");
        sb.append("───────────────────────────────\n");
        for (CartItem ci : cart) {
            sb.append(String.format("%-22s %6s\n", ci.name, "$"+fmt(ci.subtotal)));
            sb.append(String.format("  %d x $%s\n", ci.qty, fmt(ci.price)));
        }
        sb.append("───────────────────────────────\n");
        sb.append(String.format("Subtotal : %18s\n", "$"+fmt(sub)));
        sb.append(String.format("Discount : %18s\n", "$"+fmt(disc)));
        sb.append(String.format("TOTAL    : %18s\n", "$"+fmt(grand)));
        sb.append(String.format("Paid     : %18s\n", "$"+fmt(paid)));
        sb.append(String.format("Change   : %18s\n", "$"+fmt(change)));
        sb.append("═══════════════════════════════\n");
        sb.append("       Thank you! Come again!\n");
        sb.append("═══════════════════════════════\n");

        JTextArea ta = new JTextArea(sb.toString());
        ta.setFont(new Font("Monospaced", Font.PLAIN, 13));
        ta.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Receipt - " + inv, JOptionPane.PLAIN_MESSAGE);
    }

    private void newInvoice() {
        clearCart();
        String inv = "INV-" + System.currentTimeMillis();
        lblInvoice.setText(inv);
        tfDiscount.setText("0.00");
        tfPaid.setText("0.00");
        recalc();
        tfSearch.requestFocus();
    }

    // ── Helpers ───────────────────────────────────────────────
    private BigDecimal parseDec(String s) {
        try { return new BigDecimal(s.trim()); } catch (Exception e) { return BigDecimal.ZERO; }
    }

    private String fmt(BigDecimal v) {
        return String.format("%.2f", v);
    }

    private JPanel card() {
        JPanel p = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD); g2.fillRoundRect(0,0,getWidth(),getHeight(),14,14);
                g2.setColor(new Color(99,102,241,45));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        return p;
    }

    private JButton gradBtn(String text, Color c1, Color c2) {
        JButton b = new JButton(text) {
            boolean hov=false;
            { addMouseListener(new MouseAdapter(){
                public void mouseEntered(MouseEvent e){hov=true;repaint();}
                public void mouseExited(MouseEvent e){hov=false;repaint();}
            }); }
            protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                Color a=hov?c1.darker():c1, b2=hov?c2.darker():c2;
                g2.setPaint(new GradientPaint(0,0,a,getWidth(),0,b2));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                g2.dispose(); super.paintComponent(g);
            }
        };
        b.setOpaque(false); b.setContentAreaFilled(false); b.setBorderPainted(false);
        b.setFocusPainted(false); b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif",Font.BOLD,14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JTextField darkField(String ph) {
        JTextField tf = new JTextField() {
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
        tf.setOpaque(false); tf.setBorder(BorderFactory.createEmptyBorder(8,10,8,10));
        tf.setFont(new Font("SansSerif",Font.PLAIN,14));
        tf.setForeground(TEXT_W); tf.setCaretColor(INDIGO);
        return tf;
    }

    private void styleTable(JTable t) {
        t.setBackground(CARD); t.setForeground(TEXT_W);
        t.setFont(new Font("SansSerif",Font.PLAIN,13));
        t.setRowHeight(34); t.setGridColor(BORDER);
        t.setSelectionBackground(new Color(99,102,241,60));
        t.setSelectionForeground(TEXT_W);
        JTableHeader h = t.getTableHeader();
        h.setBackground(new Color(20,30,65)); h.setForeground(TEXT_W);
        h.setFont(new Font("SansSerif",Font.BOLD,13));
        h.setBorder(BorderFactory.createMatteBorder(0,0,1,0,BORDER));
    }

    private JLabel bigLabel(String txt) {
        JLabel l = new JLabel(txt, SwingConstants.RIGHT);
        l.setFont(new Font("SansSerif",Font.BOLD,16));
        l.setForeground(TEXT_W);
        return l;
    }

    private JLabel lit(String txt) {
        JLabel l = new JLabel(txt);
        l.setFont(new Font("SansSerif",Font.PLAIN,13));
        l.setForeground(TEXT_W);
        return l;
    }

    private void addRow(JPanel p, String label, JComponent comp) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("SansSerif",Font.PLAIN,12));
        l.setForeground(new Color(100,116,139));
        p.add(l); p.add(comp);
    }

    private void addRow(JPanel p, String label, JLabel comp) { addRow(p, label, (JComponent) comp); }

    // ── Cart Item ─────────────────────────────────────────────
    static class CartItem {
        int        productId;
        String     name;
        BigDecimal price;
        int        qty;
        BigDecimal subtotal;
    }
}