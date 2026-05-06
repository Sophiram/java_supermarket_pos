package ui;

import db.DBConnection;
import model.Product;
import model.User;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.List;

public class ProductPanel extends JPanel {

    private static final Color BG     = new Color(8,  12, 28);
    private static final Color CARD   = new Color(16, 24, 52);
    private static final Color INDIGO = new Color(99, 102, 241);
    private static final Color PURPLE = new Color(168, 85, 247);
    private static final Color GREEN  = new Color(34, 197, 94);
    private static final Color RED    = new Color(239, 68, 68);
    private static final Color TEXT_W = new Color(241, 245, 249);
    private static final Color TEXT_M = new Color(100, 116, 139);
    private static final Color BORDER = new Color(30, 41, 59);

    private final User currentUser;
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField tfSearch;
    private List<Map<String,Object>> categories = new ArrayList<>();

    public ProductPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout(10,10));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(14,14,14,14));
        buildUI();
        loadCategories();
        loadProducts("");
    }

    private void buildUI() {
        // ── Top bar ───────────────────────────────────────────
        JPanel top = new JPanel(new BorderLayout(10,0));
        top.setOpaque(false);

        JLabel title = new JLabel("📦  Product Management");
        title.setFont(new Font("SansSerif",Font.BOLD,18));
        title.setForeground(TEXT_W);
        top.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        actions.setOpaque(false);

        tfSearch = darkField("Search product...");
        tfSearch.setPreferredSize(new Dimension(220,38));
        tfSearch.addKeyListener(new KeyAdapter(){
            public void keyReleased(KeyEvent e){ loadProducts(tfSearch.getText()); }
        });

        JButton btnAdd = gradBtn("+ Add Product", INDIGO, PURPLE);
        btnAdd.setPreferredSize(new Dimension(140,38));
        btnAdd.addActionListener(e -> showForm(null));

        actions.add(tfSearch);
        actions.add(btnAdd);
        top.add(actions, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // ── Table ─────────────────────────────────────────────
        String[] cols = {"ID","Barcode","Name","Category","Unit","Cost $","Sell $","Stock","Min","Status","Actions"};
        tableModel = new DefaultTableModel(cols,0){ public boolean isCellEditable(int r,int c){return false;} };
        table = new JTable(tableModel);
        styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.getColumnModel().getColumn(10).setPreferredWidth(120);

        // Double-click to edit
        table.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e){
                if(e.getClickCount()==2){ editSelected(); }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(CARD);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));

        JPanel tableCard = card();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(scroll);
        add(tableCard, BorderLayout.CENTER);

        // ── Bottom actions ────────────────────────────────────
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        bottom.setOpaque(false);

        JButton btnEdit   = gradBtn("✏ Edit",   INDIGO, PURPLE);
        JButton btnDelete = gradBtn("🗑 Delete", RED,    new Color(185,28,28));
        JButton btnRefresh= gradBtn("🔄 Refresh",new Color(20,184,166),new Color(13,148,136));

        btnEdit.addActionListener(e -> editSelected());
        btnDelete.addActionListener(e -> deleteSelected());
        btnRefresh.addActionListener(e -> loadProducts(tfSearch.getText()));

        bottom.add(btnRefresh);
        bottom.add(btnEdit);
        bottom.add(btnDelete);
        add(bottom, BorderLayout.SOUTH);
    }

    private void loadCategories() {
        categories.clear();
        try {
            ResultSet rs = DBConnection.getConnection().createStatement()
                    .executeQuery("SELECT id,name FROM categories ORDER BY name");
            while(rs.next()){
                Map<String,Object> m = new LinkedHashMap<>();
                m.put("id", rs.getInt("id"));
                m.put("name", rs.getString("name"));
                categories.add(m);
            }
        } catch(Exception ex){ ex.printStackTrace(); }
    }

    private void loadProducts(String q) {
        tableModel.setRowCount(0);
        try {
            String sql = "SELECT p.*,c.name cat FROM products p LEFT JOIN categories c ON c.id=p.category_id " +
                    "WHERE p.name LIKE ? OR p.barcode LIKE ? ORDER BY p.name";
            PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql);
            ps.setString(1,"%"+q+"%"); ps.setString(2,"%"+q+"%");
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                String status = rs.getInt("stock_qty") <= rs.getInt("min_stock") ? "⚠ Low" :
                        rs.getInt("active")==1 ? "Active" : "Inactive";
                tableModel.addRow(new Object[]{
                        rs.getInt("id"), rs.getString("barcode"), rs.getString("name"),
                        rs.getString("cat"), rs.getString("unit"),
                        "$"+fmt(rs.getBigDecimal("cost_price")),
                        "$"+fmt(rs.getBigDecimal("sell_price")),
                        rs.getInt("stock_qty"), rs.getInt("min_stock"),
                        status, "Edit | Delete"
                });
            }
        } catch(Exception ex){ JOptionPane.showMessageDialog(this,"Load error: "+ex.getMessage()); }
    }

    private void showForm(Integer productId) {
        boolean isEdit = productId != null;
        Product p = new Product();

        if(isEdit){
            try {
                PreparedStatement ps = DBConnection.getConnection().prepareStatement("SELECT * FROM products WHERE id=?");
                ps.setInt(1,productId);
                ResultSet rs=ps.executeQuery();
                if(rs.next()){
                    p.setId(rs.getInt("id")); p.setBarcode(rs.getString("barcode"));
                    p.setName(rs.getString("name")); p.setCategoryId(rs.getInt("category_id"));
                    p.setUnit(rs.getString("unit"));
                    p.setCostPrice(rs.getBigDecimal("cost_price"));
                    p.setSellPrice(rs.getBigDecimal("sell_price"));
                    p.setStockQty(rs.getInt("stock_qty")); p.setMinStock(rs.getInt("min_stock"));
                    p.setActive(rs.getInt("active")==1);
                }
            } catch(Exception ex){ ex.printStackTrace(); return; }
        }

        JDialog dlg = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), isEdit?"Edit Product":"Add Product", true);
        dlg.setSize(480,480);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(new Color(16,24,52));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(16,24,52));
        form.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets=new Insets(6,6,6,6); gbc.fill=GridBagConstraints.HORIZONTAL;

        JTextField tfBarcode = dField(p.getBarcode()!=null?p.getBarcode():"");
        JTextField tfName    = dField(p.getName()!=null?p.getName():"");
        JTextField tfUnit    = dField(p.getUnit()!=null?p.getUnit():"pcs");
        JTextField tfCost    = dField(p.getCostPrice()!=null?fmt(p.getCostPrice()):"0.00");
        JTextField tfSell    = dField(p.getSellPrice()!=null?fmt(p.getSellPrice()):"0.00");
        JTextField tfStock   = dField(String.valueOf(p.getStockQty()));
        JTextField tfMin     = dField(String.valueOf(p.getMinStock()));

        // Category combo
        String[] catNames = categories.stream().map(m->m.get("name").toString()).toArray(String[]::new);
        JComboBox<String> cbCat = new JComboBox<>(catNames);
        cbCat.setBackground(new Color(15,23,42)); cbCat.setForeground(TEXT_W);
        if(isEdit){
            for(int i=0;i<categories.size();i++){
                if(((Number)categories.get(i).get("id")).intValue()==p.getCategoryId()){ cbCat.setSelectedIndex(i); break; }
            }
        }

        JCheckBox cbActive = new JCheckBox("Active"); cbActive.setSelected(!isEdit||p.isActive());
        cbActive.setOpaque(false); cbActive.setForeground(TEXT_W);

        String[][] fields = {{"Barcode*",""},{"Name*",""},{"Category",""},{"Unit",""},
                {"Cost Price",""},{"Sell Price",""},{"Stock Qty",""},{"Min Stock",""},{"",""}};
        JComponent[] comps = {tfBarcode,tfName,cbCat,tfUnit,tfCost,tfSell,tfStock,tfMin,cbActive};

        for(int i=0;i<fields.length;i++){
            gbc.gridx=0; gbc.gridy=i; gbc.weightx=0.3;
            JLabel l=new JLabel(fields[i][0]); l.setForeground(TEXT_M);
            form.add(l,gbc);
            gbc.gridx=1; gbc.weightx=0.7;
            form.add(comps[i],gbc);
        }

        JButton btnSave = gradBtn(isEdit?"Update":"Save", GREEN, new Color(22,163,74));
        JButton btnCancel = gradBtn("Cancel", RED, new Color(185,28,28));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        btns.setOpaque(false);
        btns.add(btnCancel); btns.add(btnSave);

        btnCancel.addActionListener(e->dlg.dispose());
        btnSave.addActionListener(e->{
            try{
                String barcode=tfBarcode.getText().trim(), name=tfName.getText().trim();
                if(barcode.isEmpty()||name.isEmpty()){JOptionPane.showMessageDialog(dlg,"Barcode and Name required!"); return;}
                int catId=(int)categories.get(cbCat.getSelectedIndex()).get("id");
                Connection conn=DBConnection.getConnection();
                if(isEdit){
                    PreparedStatement ps=conn.prepareStatement(
                            "UPDATE products SET barcode=?,name=?,category_id=?,unit=?,cost_price=?,sell_price=?,stock_qty=?,min_stock=?,active=? WHERE id=?");
                    ps.setString(1,barcode);ps.setString(2,name);ps.setInt(3,catId);
                    ps.setString(4,tfUnit.getText());ps.setBigDecimal(5,new BigDecimal(tfCost.getText()));
                    ps.setBigDecimal(6,new BigDecimal(tfSell.getText()));ps.setInt(7,Integer.parseInt(tfStock.getText()));
                    ps.setInt(8,Integer.parseInt(tfMin.getText()));ps.setInt(9,cbActive.isSelected()?1:0);
                    ps.setInt(10,productId); ps.executeUpdate();
                } else {
                    PreparedStatement ps=conn.prepareStatement(
                            "INSERT INTO products(barcode,name,category_id,unit,cost_price,sell_price,stock_qty,min_stock,active) VALUES(?,?,?,?,?,?,?,?,1)");
                    ps.setString(1,barcode);ps.setString(2,name);ps.setInt(3,catId);
                    ps.setString(4,tfUnit.getText());ps.setBigDecimal(5,new BigDecimal(tfCost.getText()));
                    ps.setBigDecimal(6,new BigDecimal(tfSell.getText()));ps.setInt(7,Integer.parseInt(tfStock.getText()));
                    ps.setInt(8,Integer.parseInt(tfMin.getText())); ps.executeUpdate();
                }
                dlg.dispose(); loadProducts(tfSearch.getText());
                JOptionPane.showMessageDialog(this,"Saved successfully!");
            }catch(Exception ex){JOptionPane.showMessageDialog(dlg,"Error: "+ex.getMessage());}
        });

        dlg.setLayout(new BorderLayout());
        dlg.add(form,BorderLayout.CENTER);
        dlg.add(btns,BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void editSelected(){
        int row=table.getSelectedRow(); if(row<0){JOptionPane.showMessageDialog(this,"Select a product first!"); return;}
        showForm((Integer)tableModel.getValueAt(row,0));
    }

    private void deleteSelected(){
        int row=table.getSelectedRow(); if(row<0){JOptionPane.showMessageDialog(this,"Select a product first!"); return;}
        int id=(Integer)tableModel.getValueAt(row,0);
        String name=tableModel.getValueAt(row,2).toString();
        int ok=JOptionPane.showConfirmDialog(this,"Delete '"+name+"'?","Confirm",JOptionPane.YES_NO_OPTION);
        if(ok!=JOptionPane.YES_OPTION) return;
        try{
            PreparedStatement ps=DBConnection.getConnection().prepareStatement("UPDATE products SET active=0 WHERE id=?");
            ps.setInt(1,id); ps.executeUpdate();
            loadProducts(tfSearch.getText());
        }catch(Exception ex){JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage());}
    }

    // ── helpers ───────────────────────────────────────────────
    private String fmt(BigDecimal v){return v!=null?String.format("%.2f",v):"0.00";}

    private JTextField dField(String val){
        JTextField tf=new JTextField(val);
        tf.setBackground(new Color(15,23,42)); tf.setForeground(TEXT_W);
        tf.setCaretColor(INDIGO);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER,1,true),
                BorderFactory.createEmptyBorder(6,8,6,8)));
        return tf;
    }

    private JTextField darkField(String ph){
        JTextField tf=new JTextField(){
            protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(15,23,42)); g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                g2.setColor(isFocusOwner()?INDIGO:BORDER);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                g2.dispose(); super.paintComponent(g);
            }
        };
        tf.setOpaque(false); tf.setBorder(BorderFactory.createEmptyBorder(8,10,8,10));
        tf.setFont(new Font("SansSerif",Font.PLAIN,13)); tf.setForeground(TEXT_W); tf.setCaretColor(INDIGO);
        return tf;
    }

    private JButton gradBtn(String text,Color c1,Color c2){
        JButton b=new JButton(text){
            boolean hov=false;
            {addMouseListener(new MouseAdapter(){public void mouseEntered(MouseEvent e){hov=true;repaint();}public void mouseExited(MouseEvent e){hov=false;repaint();}});}
            protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0,0,hov?c1.darker():c1,getWidth(),0,hov?c2.darker():c2));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10); g2.dispose(); super.paintComponent(g);
            }
        };
        b.setOpaque(false);b.setContentAreaFilled(false);b.setBorderPainted(false);b.setFocusPainted(false);
        b.setForeground(Color.WHITE);b.setFont(new Font("SansSerif",Font.BOLD,13));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JPanel card(){
        JPanel p=new JPanel(){
            protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD); g2.fillRoundRect(0,0,getWidth(),getHeight(),14,14);
                g2.setColor(new Color(99,102,241,45));g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,14,14); g2.dispose();
            }
        };
        p.setOpaque(false); return p;
    }

    private void styleTable(JTable t){
        t.setBackground(CARD); t.setForeground(TEXT_W);
        t.setFont(new Font("SansSerif",Font.PLAIN,13)); t.setRowHeight(34);
        t.setGridColor(BORDER);
        t.setSelectionBackground(new Color(99,102,241,60)); t.setSelectionForeground(TEXT_W);
        JTableHeader h=t.getTableHeader();
        h.setBackground(new Color(20,30,65)); h.setForeground(TEXT_W);
        h.setFont(new Font("SansSerif",Font.BOLD,13));
        h.setBorder(BorderFactory.createMatteBorder(0,0,1,0,BORDER));
    }
}