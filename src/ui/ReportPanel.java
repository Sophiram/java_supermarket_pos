package ui;

import db.DBConnection;
import model.User;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.sql.*;

public class ReportPanel extends JPanel {

    private static final Color BG     = new Color(8,  12, 28);
    private static final Color CARD   = new Color(16, 24, 52);
    private static final Color INDIGO = new Color(99, 102, 241);
    private static final Color PURPLE = new Color(168, 85, 247);
    private static final Color GREEN  = new Color(34, 197, 94);
    private static final Color AMBER  = new Color(251,191, 36);
    private static final Color TEXT_W = new Color(241, 245, 249);
    private static final Color TEXT_M = new Color(100, 116, 139);
    private static final Color BORDER = new Color(30, 41, 59);

    private final User currentUser;
    private DefaultTableModel saleModel, itemModel;
    private JLabel lblRevToday, lblRevMonth, lblTxToday, lblTxMonth;
    private JComboBox<String> cbRange;

    public ReportPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout(10,10));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(14,14,14,14));
        buildUI();
        loadSummary();
        loadSales("TODAY");
    }

    private void buildUI(){
        // ── Title + filter ─────────────────────────────────
        JPanel top = new JPanel(new BorderLayout(10,0));
        top.setOpaque(false);
        JLabel title=new JLabel("📈  Sales Reports");
        title.setFont(new Font("SansSerif",Font.BOLD,18));title.setForeground(TEXT_W);
        top.add(title,BorderLayout.WEST);

        JPanel fr=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));fr.setOpaque(false);
        cbRange=new JComboBox<>(new String[]{"TODAY","THIS WEEK","THIS MONTH","ALL TIME"});
        cbRange.setBackground(new Color(15,23,42));cbRange.setForeground(TEXT_W);
        cbRange.addActionListener(e->loadSales(cbRange.getSelectedItem().toString()));
        JButton btnRef=gradBtn("🔄 Refresh",INDIGO,PURPLE);
        btnRef.addActionListener(e->{loadSummary();loadSales(cbRange.getSelectedItem().toString());});
        fr.add(new JLabel("Period:"){{setForeground(TEXT_M);}});
        fr.add(cbRange);fr.add(btnRef);
        top.add(fr,BorderLayout.EAST);
        add(top,BorderLayout.NORTH);

        // ── Summary cards ───────────────────────────────────
        JPanel cards=new JPanel(new GridLayout(1,4,12,0));
        cards.setOpaque(false);cards.setBorder(BorderFactory.createEmptyBorder(10,0,10,0));

        lblRevToday = new JLabel("$0.00");
        lblRevMonth = new JLabel("$0.00");
        lblTxToday  = new JLabel("0");
        lblTxMonth  = new JLabel("0");

        cards.add(summaryCard("Today Revenue",    lblRevToday, GREEN,  "💰"));
        cards.add(summaryCard("Month Revenue",    lblRevMonth, INDIGO, "📅"));
        cards.add(summaryCard("Today Tx",         lblTxToday,  AMBER,  "🧾"));
        cards.add(summaryCard("Month Tx",         lblTxMonth,  PURPLE, "📊"));
        add(cards,BorderLayout.BEFORE_FIRST_LINE);

        // ── Sales table ─────────────────────────────────────
        JSplitPane split=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(560);split.setBackground(BG);split.setBorder(null);

        String[] sc={"Invoice","Cashier","Total","Discount","Grand","Paid","Change","Payment","Date"};
        saleModel=new DefaultTableModel(sc,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable tblSale=styledTable(saleModel);
        tblSale.getColumnModel().getColumn(0).setPreferredWidth(140);
        tblSale.getColumnModel().getColumn(8).setPreferredWidth(130);
        tblSale.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e){
                if(e.getClickCount()==2){
                    int row=tblSale.getSelectedRow();
                    if(row>=0) loadSaleItems(saleModel.getValueAt(row,0).toString());
                }
            }
        });

        JPanel leftCard=card();leftCard.setLayout(new BorderLayout(0,6));
        leftCard.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        JLabel lt=new JLabel("  Sale Transactions (double-click for detail)");
        lt.setFont(new Font("SansSerif",Font.BOLD,13));lt.setForeground(TEXT_W);
        leftCard.add(lt,BorderLayout.NORTH);
        leftCard.add(new JScrollPane(tblSale){{getViewport().setBackground(CARD);setBorder(BorderFactory.createLineBorder(BORDER));}},BorderLayout.CENTER);

        // Items detail
        String[] ic={"Product","Qty","Unit Price","Subtotal"};
        itemModel=new DefaultTableModel(ic,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable tblItem=styledTable(itemModel);

        JPanel rightCard=card();rightCard.setLayout(new BorderLayout(0,6));
        rightCard.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        JLabel rt=new JLabel("  Sale Items");
        rt.setFont(new Font("SansSerif",Font.BOLD,13));rt.setForeground(TEXT_W);
        rightCard.add(rt,BorderLayout.NORTH);
        rightCard.add(new JScrollPane(tblItem){{getViewport().setBackground(CARD);setBorder(BorderFactory.createLineBorder(BORDER));}},BorderLayout.CENTER);

        split.setLeftComponent(leftCard);
        split.setRightComponent(rightCard);

        JPanel center=new JPanel(new BorderLayout(0,10));
        center.setOpaque(false);
        center.add(cards,BorderLayout.NORTH);
        center.add(split,BorderLayout.CENTER);
        add(center,BorderLayout.CENTER);
    }

    private void loadSummary(){
        try{
            Connection conn=DBConnection.getConnection();
            ResultSet r1=conn.createStatement().executeQuery(
                    "SELECT COALESCE(SUM(grand_total),0) rev, COUNT(*) tx FROM sales WHERE DATE(sale_date)=CURDATE()");
            if(r1.next()){lblRevToday.setText("$"+fmt(r1.getBigDecimal(1)));lblTxToday.setText(String.valueOf(r1.getInt(2)));}

            ResultSet r2=conn.createStatement().executeQuery(
                    "SELECT COALESCE(SUM(grand_total),0) rev, COUNT(*) tx FROM sales WHERE MONTH(sale_date)=MONTH(NOW()) AND YEAR(sale_date)=YEAR(NOW())");
            if(r2.next()){lblRevMonth.setText("$"+fmt(r2.getBigDecimal(1)));lblTxMonth.setText(String.valueOf(r2.getInt(2)));}
        }catch(Exception ex){ex.printStackTrace();}
    }

    private void loadSales(String range){
        saleModel.setRowCount(0);
        String where=switch(range){
            case "TODAY"      -> "DATE(s.sale_date)=CURDATE()";
            case "THIS WEEK"  -> "YEARWEEK(s.sale_date)=YEARWEEK(NOW())";
            case "THIS MONTH" -> "MONTH(s.sale_date)=MONTH(NOW()) AND YEAR(s.sale_date)=YEAR(NOW())";
            default           -> "1=1";
        };
        try{
            ResultSet rs=DBConnection.getConnection().createStatement().executeQuery(
                    "SELECT s.*,u.full_name cashier FROM sales s LEFT JOIN users u ON u.id=s.user_id WHERE "+where+" ORDER BY s.sale_date DESC");
            while(rs.next()){
                saleModel.addRow(new Object[]{
                        rs.getString("invoice_no"),rs.getString("cashier"),
                        "$"+fmt(rs.getBigDecimal("total_amount")),
                        "$"+fmt(rs.getBigDecimal("discount")),
                        "$"+fmt(rs.getBigDecimal("grand_total")),
                        "$"+fmt(rs.getBigDecimal("paid_amount")),
                        "$"+fmt(rs.getBigDecimal("change_amt")),
                        rs.getString("payment_type").toUpperCase(),
                        rs.getTimestamp("sale_date").toLocalDateTime().toString().replace("T"," ").substring(0,16)
                });
            }
        }catch(Exception ex){JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage());}
    }

    private void loadSaleItems(String invoiceNo){
        itemModel.setRowCount(0);
        try{
            PreparedStatement ps=DBConnection.getConnection().prepareStatement(
                    "SELECT si.*,p.name pname FROM sale_items si JOIN sales s ON s.id=si.sale_id JOIN products p ON p.id=si.product_id WHERE s.invoice_no=?");
            ps.setString(1,invoiceNo);
            ResultSet rs=ps.executeQuery();
            while(rs.next()){
                itemModel.addRow(new Object[]{
                        rs.getString("pname"),rs.getInt("qty"),
                        "$"+fmt(rs.getBigDecimal("unit_price")),
                        "$"+fmt(rs.getBigDecimal("subtotal"))
                });
            }
        }catch(Exception ex){ex.printStackTrace();}
    }

    private JPanel summaryCard(String label, JLabel value, Color color, String icon){
        JPanel p=new JPanel(null){
            protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD);g2.fillRoundRect(0,0,getWidth(),getHeight(),14,14);
                g2.setColor(new Color(color.getRed(),color.getGreen(),color.getBlue(),40));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),14,14);
                g2.setColor(new Color(color.getRed(),color.getGreen(),color.getBlue(),80));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                g2.dispose();
            }
        };
        p.setOpaque(false);p.setPreferredSize(new Dimension(0,90));

        JLabel ico=new JLabel(icon);ico.setFont(new Font("SansSerif",Font.PLAIN,26));
        ico.setBounds(14,14,40,40);p.add(ico);

        JLabel lbl=new JLabel(label);lbl.setFont(new Font("SansSerif",Font.PLAIN,11));
        lbl.setForeground(TEXT_M);lbl.setBounds(58,14,180,20);p.add(lbl);

        value.setFont(new Font("SansSerif",Font.BOLD,22));value.setForeground(color);
        value.setBounds(58,36,180,34);p.add(value);

        return p;
    }

    private String fmt(BigDecimal v){return v!=null?String.format("%.2f",v):"0.00";}

    private JTable styledTable(DefaultTableModel m){
        JTable t=new JTable(m);
        t.setBackground(CARD);t.setForeground(TEXT_W);
        t.setFont(new Font("SansSerif",Font.PLAIN,12));t.setRowHeight(32);t.setGridColor(BORDER);
        t.setSelectionBackground(new Color(99,102,241,60));t.setSelectionForeground(TEXT_W);
        JTableHeader h=t.getTableHeader();
        h.setBackground(new Color(20,30,65));h.setForeground(TEXT_W);
        h.setFont(new Font("SansSerif",Font.BOLD,12));
        return t;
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