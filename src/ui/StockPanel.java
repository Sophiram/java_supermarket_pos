package ui;

import db.DBConnection;
import model.User;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.sql.*;

// ══════════════════════════════════════════════════════════════
//  StockPanel
// ══════════════════════════════════════════════════════════════
public class StockPanel extends JPanel {

    private static final Color BG     = new Color(8,  12, 28);
    private static final Color CARD   = new Color(16, 24, 52);
    private static final Color INDIGO = new Color(99, 102, 241);
    private static final Color PURPLE = new Color(168, 85, 247);
    private static final Color GREEN  = new Color(34, 197, 94);
    private static final Color AMBER  = new Color(251,191, 36);
    private static final Color RED    = new Color(239, 68, 68);
    private static final Color TEXT_W = new Color(241, 245, 249);
    private static final Color TEXT_M = new Color(100, 116, 139);
    private static final Color BORDER = new Color(30, 41, 59);

    private final User currentUser;
    private DefaultTableModel stockModel, logModel;
    private JTable  tblStock, tblLog;

    public StockPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout(10,10));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(14,14,14,14));
        buildUI();
        loadStock();
        loadLogs();
    }

    private void buildUI() {
        JLabel title = new JLabel("📊  Stock Management");
        title.setFont(new Font("SansSerif",Font.BOLD,18));
        title.setForeground(TEXT_W);
        title.setBorder(BorderFactory.createEmptyBorder(0,0,10,0));
        add(title, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split.setDividerLocation(340);
        split.setBackground(BG);
        split.setBorder(null);

        // ── Stock Table ──────────────────────────────────────
        String[] sc = {"ID","Barcode","Product","Category","Unit","Stock Qty","Min Stock","Status","Adjust"};
        stockModel = new DefaultTableModel(sc,0){ public boolean isCellEditable(int r,int c){return false;} };
        tblStock = styledTable(stockModel);
        tblStock.getColumnModel().getColumn(2).setPreferredWidth(200);

        JPanel topCard = card();
        topCard.setLayout(new BorderLayout(0,8));
        topCard.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        topBar.setOpaque(false);
        JButton btnAdj = gradBtn("+ Adjust Stock", INDIGO, PURPLE);
        btnAdj.addActionListener(e -> adjustStock());
        topBar.add(new JLabel("⚠ Low Stock items highlighted in orange") {{
            setFont(new Font("SansSerif",Font.PLAIN,12));
            setForeground(AMBER);
        }});
        topBar.add(btnAdj);

        topCard.add(topBar, BorderLayout.NORTH);
        topCard.add(new JScrollPane(tblStock){{
            getViewport().setBackground(CARD);
            setBorder(BorderFactory.createLineBorder(BORDER));
        }}, BorderLayout.CENTER);

        // ── Log Table ───────────────────────────────────────
        String[] lc = {"Date","Product","Type","Qty","Note","By"};
        logModel = new DefaultTableModel(lc,0){ public boolean isCellEditable(int r,int c){return false;} };
        tblLog = styledTable(logModel);

        JPanel botCard = card();
        botCard.setLayout(new BorderLayout(0,8));
        botCard.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        JLabel logTitle = new JLabel("  Stock Movement Log");
        logTitle.setFont(new Font("SansSerif",Font.BOLD,14));
        logTitle.setForeground(TEXT_W);
        botCard.add(logTitle, BorderLayout.NORTH);
        botCard.add(new JScrollPane(tblLog){{
            getViewport().setBackground(CARD);
            setBorder(BorderFactory.createLineBorder(BORDER));
        }}, BorderLayout.CENTER);

        split.setTopComponent(topCard);
        split.setBottomComponent(botCard);
        add(split, BorderLayout.CENTER);
    }

    private void loadStock() {
        stockModel.setRowCount(0);
        try {
            ResultSet rs = DBConnection.getConnection().createStatement().executeQuery(
                    "SELECT p.*,c.name cat FROM products p LEFT JOIN categories c ON c.id=p.category_id WHERE p.active=1 ORDER BY p.name");
            while(rs.next()){
                int qty=rs.getInt("stock_qty"), min=rs.getInt("min_stock");
                String status = qty==0?"❌ Out":qty<=min?"⚠ Low":"✅ OK";
                stockModel.addRow(new Object[]{
                        rs.getInt("id"),rs.getString("barcode"),rs.getString("name"),
                        rs.getString("cat"),rs.getString("unit"),qty,min,status,"Adjust"
                });
            }
            // Highlight low stock rows
            tblStock.setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){
                public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int r,int c){
                    Component comp=super.getTableCellRendererComponent(t,v,sel,foc,r,c);
                    String st=stockModel.getValueAt(r,7).toString();
                    setBackground(sel?new Color(99,102,241,60):
                            st.contains("Out")?new Color(239,68,68,30):
                                    st.contains("Low")?new Color(251,191,36,25):CARD);
                    setForeground(TEXT_W);
                    setBorder(BorderFactory.createEmptyBorder(0,8,0,8));
                    return comp;
                }
            });
        } catch(Exception ex){JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage());}
    }

    private void loadLogs(){
        logModel.setRowCount(0);
        try{
            ResultSet rs=DBConnection.getConnection().createStatement().executeQuery(
                    "SELECT l.*,p.name pname,u.full_name uname FROM stock_logs l " +
                            "LEFT JOIN products p ON p.id=l.product_id LEFT JOIN users u ON u.id=l.user_id " +
                            "ORDER BY l.log_date DESC LIMIT 100");
            while(rs.next()){
                logModel.addRow(new Object[]{
                        rs.getTimestamp("log_date").toLocalDateTime().toString().replace("T"," ").substring(0,16),
                        rs.getString("pname"),rs.getString("type").toUpperCase(),
                        rs.getInt("qty"),rs.getString("note"),rs.getString("uname")
                });
            }
        }catch(Exception ex){ex.printStackTrace();}
    }

    private void adjustStock(){
        int row=tblStock.getSelectedRow();
        if(row<0){JOptionPane.showMessageDialog(this,"Select a product first!"); return;}
        int id=(Integer)stockModel.getValueAt(row,0);
        String name=stockModel.getValueAt(row,2).toString();
        int cur=(Integer)stockModel.getValueAt(row,5);

        JDialog dlg=new JDialog((Frame)SwingUtilities.getWindowAncestor(this),"Adjust Stock: "+name,true);
        dlg.setSize(380,260); dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(CARD);

        JPanel p=new JPanel(new GridBagLayout());
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        GridBagConstraints g=new GridBagConstraints();
        g.insets=new Insets(8,8,8,8); g.fill=GridBagConstraints.HORIZONTAL;

        JComboBox<String> cbType=new JComboBox<>(new String[]{"in","out","adjust"});
        cbType.setBackground(new Color(15,23,42)); cbType.setForeground(TEXT_W);

        JTextField tfQty=dField("0");
        JTextField tfNote=dField("");

        addFormRow(p,g,0,"Current Stock:", new JLabel(String.valueOf(cur)){{setForeground(TEXT_W);}});
        addFormRow(p,g,1,"Type:", cbType);
        addFormRow(p,g,2,"Quantity:", tfQty);
        addFormRow(p,g,3,"Note:", tfNote);

        JButton btnSave=gradBtn("Save",GREEN,new Color(22,163,74));
        btnSave.addActionListener(e->{
            try{
                int qty=Integer.parseInt(tfQty.getText().trim());
                String type=cbType.getSelectedItem().toString();
                String note=tfNote.getText();
                int newQty=type.equals("in")?cur+qty:type.equals("out")?Math.max(0,cur-qty):qty;

                Connection conn=DBConnection.getConnection();
                PreparedStatement ps=conn.prepareStatement("UPDATE products SET stock_qty=? WHERE id=?");
                ps.setInt(1,newQty); ps.setInt(2,id); ps.executeUpdate();

                PreparedStatement pl=conn.prepareStatement(
                        "INSERT INTO stock_logs(product_id,type,qty,note,user_id) VALUES(?,?,?,?,?)");
                pl.setInt(1,id); pl.setString(2,type); pl.setInt(3,qty);
                pl.setString(4,note.isEmpty()?"Manual adjust":note); pl.setInt(5,currentUser.getId());
                pl.executeUpdate();

                dlg.dispose(); loadStock(); loadLogs();
                JOptionPane.showMessageDialog(this,"Stock updated: "+name+" → "+newQty);
            }catch(Exception ex){JOptionPane.showMessageDialog(dlg,"Error: "+ex.getMessage());}
        });

        JPanel btns=new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btns.setOpaque(false);
        JButton btnCancel=gradBtn("Cancel",RED,new Color(185,28,28));
        btnCancel.addActionListener(e->dlg.dispose());
        btns.add(btnCancel); btns.add(btnSave);

        dlg.setLayout(new BorderLayout());
        dlg.add(p,BorderLayout.CENTER); dlg.add(btns,BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void addFormRow(JPanel p,GridBagConstraints g,int row,String lbl,JComponent c){
        g.gridx=0;g.gridy=row;g.weightx=0.35;
        JLabel l=new JLabel(lbl);l.setForeground(TEXT_M);p.add(l,g);
        g.gridx=1;g.weightx=0.65;p.add(c,g);
    }

    private JTable styledTable(DefaultTableModel m){
        JTable t=new JTable(m);
        t.setBackground(CARD);t.setForeground(TEXT_W);
        t.setFont(new Font("SansSerif",Font.PLAIN,13));t.setRowHeight(34);t.setGridColor(BORDER);
        t.setSelectionBackground(new Color(99,102,241,60));t.setSelectionForeground(TEXT_W);
        JTableHeader h=t.getTableHeader();
        h.setBackground(new Color(20,30,65));h.setForeground(TEXT_W);
        h.setFont(new Font("SansSerif",Font.BOLD,13));
        return t;
    }

    private JTextField dField(String v){
        JTextField tf=new JTextField(v);
        tf.setBackground(new Color(15,23,42));tf.setForeground(TEXT_W);tf.setCaretColor(INDIGO);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER,1,true),BorderFactory.createEmptyBorder(6,8,6,8)));
        return tf;
    }

    private JButton gradBtn(String t,Color c1,Color c2){
        JButton b=new JButton(t){
            boolean h=false;
            {addMouseListener(new MouseAdapter(){public void mouseEntered(MouseEvent e){h=true;repaint();}public void mouseExited(MouseEvent e){h=false;repaint();}});}
            protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0,0,h?c1.darker():c1,getWidth(),0,h?c2.darker():c2));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);g2.dispose();super.paintComponent(g);
            }
        };
        b.setOpaque(false);b.setContentAreaFilled(false);b.setBorderPainted(false);b.setFocusPainted(false);
        b.setForeground(Color.WHITE);b.setFont(new Font("SansSerif",Font.BOLD,13));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));return b;
    }

    private JPanel card(){
        JPanel p=new JPanel(){
            protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD);g2.fillRoundRect(0,0,getWidth(),getHeight(),14,14);
                g2.setColor(new Color(99,102,241,40));g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);g2.dispose();
            }
        };
        p.setOpaque(false);return p;
    }
}