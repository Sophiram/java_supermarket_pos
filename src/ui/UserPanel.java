package ui;

import db.DBConnection;
import model.User;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class UserPanel extends JPanel {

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

    public UserPanel(User user) {
        this.currentUser = user;
        if (!user.isAdmin()) { add(new JLabel("Access Denied - Admin Only")); return; }
        setLayout(new BorderLayout(10,10));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(14,14,14,14));
        buildUI();
        loadUsers();
    }

    private void buildUI(){
        JPanel top=new JPanel(new BorderLayout(10,0));top.setOpaque(false);
        JLabel title=new JLabel("👥  User Management");
        title.setFont(new Font("SansSerif",Font.BOLD,18));title.setForeground(TEXT_W);
        top.add(title,BorderLayout.WEST);

        JButton btnAdd=gradBtn("+ Add User",INDIGO,PURPLE);
        btnAdd.addActionListener(e->showForm(null));
        JPanel ar=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));ar.setOpaque(false);
        ar.add(btnAdd);top.add(ar,BorderLayout.EAST);
        add(top,BorderLayout.NORTH);

        String[] cols={"ID","Username","Full Name","Role","Status"};
        tableModel=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        table=styledTable(tableModel);
        table.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e){
                if(e.getClickCount()==2) editSelected();
            }
        });

        JPanel tableCard=card();tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        tableCard.add(new JScrollPane(table){{getViewport().setBackground(CARD);setBorder(BorderFactory.createLineBorder(BORDER));}});
        add(tableCard,BorderLayout.CENTER);

        JPanel btns=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));btns.setOpaque(false);
        JButton btnEdit=gradBtn("✏ Edit",INDIGO,PURPLE);
        JButton btnDel=gradBtn("🗑 Delete",RED,new Color(185,28,28));
        btnEdit.addActionListener(e->editSelected());
        btnDel.addActionListener(e->deleteSelected());
        btns.add(btnEdit);btns.add(btnDel);
        add(btns,BorderLayout.SOUTH);
    }

    private void loadUsers(){
        tableModel.setRowCount(0);
        try{
            ResultSet rs=DBConnection.getConnection().createStatement()
                    .executeQuery("SELECT * FROM users ORDER BY role,full_name");
            while(rs.next()){
                tableModel.addRow(new Object[]{
                        rs.getInt("id"),rs.getString("username"),rs.getString("full_name"),
                        rs.getString("role").toUpperCase(),rs.getInt("active")==1?"✅ Active":"❌ Inactive"
                });
            }
        }catch(Exception ex){JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage());}
    }

    private void showForm(Integer userId){
        boolean isEdit=userId!=null;
        JDialog dlg=new JDialog((Frame)SwingUtilities.getWindowAncestor(this),isEdit?"Edit User":"Add User",true);
        dlg.setSize(400,340);dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(CARD);

        JPanel form=new JPanel(new GridBagLayout());
        form.setBackground(CARD);form.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        GridBagConstraints g=new GridBagConstraints();
        g.insets=new Insets(8,8,8,8);g.fill=GridBagConstraints.HORIZONTAL;

        JTextField tfUser=dField(""),tfName=dField(""),tfPass=dField("");
        JComboBox<String> cbRole=new JComboBox<>(new String[]{"cashier","admin"});
        cbRole.setBackground(new Color(15,23,42));cbRole.setForeground(TEXT_W);
        JCheckBox cbActive=new JCheckBox("Active");cbActive.setSelected(true);
        cbActive.setOpaque(false);cbActive.setForeground(TEXT_W);

        if(isEdit){
            try{
                PreparedStatement ps=DBConnection.getConnection().prepareStatement("SELECT * FROM users WHERE id=?");
                ps.setInt(1,userId);ResultSet rs=ps.executeQuery();
                if(rs.next()){
                    tfUser.setText(rs.getString("username"));
                    tfName.setText(rs.getString("full_name"));
                    cbRole.setSelectedItem(rs.getString("role"));
                    cbActive.setSelected(rs.getInt("active")==1);
                }
            }catch(Exception ex){ex.printStackTrace();}
        }

        Object[][] rows={{new JLabel("Username:"){{setForeground(TEXT_M);}},tfUser},
                {new JLabel("Full Name:"){{setForeground(TEXT_M);}},tfName},
                {new JLabel("Password:"){{setForeground(TEXT_M);}},tfPass},
                {new JLabel("Role:"){{setForeground(TEXT_M);}},cbRole},
                {new JLabel(""){{setForeground(TEXT_M);}},cbActive}};

        for(int i=0;i<rows.length;i++){
            g.gridx=0;g.gridy=i;g.weightx=0.35;form.add((JLabel)rows[i][0],g);
            g.gridx=1;g.weightx=0.65;form.add((JComponent)rows[i][1],g);
        }

        JButton btnSave=gradBtn(isEdit?"Update":"Save",GREEN,new Color(22,163,74));
        JButton btnCancel=gradBtn("Cancel",RED,new Color(185,28,28));

        btnCancel.addActionListener(e->dlg.dispose());
        btnSave.addActionListener(e->{
            try{
                String uname=tfUser.getText().trim(),fname=tfName.getText().trim(),pass=tfPass.getText().trim();
                if(uname.isEmpty()||fname.isEmpty()){JOptionPane.showMessageDialog(dlg,"Username and Name required!");return;}
                Connection conn=DBConnection.getConnection();
                if(isEdit){
                    String sql=pass.isEmpty()
                            ?"UPDATE users SET username=?,full_name=?,role=?,active=? WHERE id=?"
                            :"UPDATE users SET username=?,full_name=?,role=?,active=?,password=? WHERE id=?";
                    PreparedStatement ps=conn.prepareStatement(sql);
                    ps.setString(1,uname);ps.setString(2,fname);
                    ps.setString(3,cbRole.getSelectedItem().toString());
                    ps.setInt(4,cbActive.isSelected()?1:0);
                    if(!pass.isEmpty()){ps.setString(5,pass);ps.setInt(6,userId);}
                    else ps.setInt(5,userId);
                    ps.executeUpdate();
                }else{
                    if(pass.isEmpty()){JOptionPane.showMessageDialog(dlg,"Password required!");return;}
                    PreparedStatement ps=conn.prepareStatement(
                            "INSERT INTO users(username,password,full_name,role,active) VALUES(?,?,?,?,1)");
                    ps.setString(1,uname);ps.setString(2,pass);ps.setString(3,fname);
                    ps.setString(4,cbRole.getSelectedItem().toString());ps.executeUpdate();
                }
                dlg.dispose();loadUsers();
                JOptionPane.showMessageDialog(this,"Saved successfully!");
            }catch(Exception ex){JOptionPane.showMessageDialog(dlg,"Error: "+ex.getMessage());}
        });

        JPanel btns=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,8));btns.setOpaque(false);
        btns.add(btnCancel);btns.add(btnSave);
        dlg.setLayout(new BorderLayout());
        dlg.add(form,BorderLayout.CENTER);dlg.add(btns,BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void editSelected(){
        int row=table.getSelectedRow();
        if(row<0){JOptionPane.showMessageDialog(this,"Select a user!");return;}
        showForm((Integer)tableModel.getValueAt(row,0));
    }

    private void deleteSelected(){
        int row=table.getSelectedRow();
        if(row<0){JOptionPane.showMessageDialog(this,"Select a user!");return;}
        int id=(Integer)tableModel.getValueAt(row,0);
        if(id==currentUser.getId()){JOptionPane.showMessageDialog(this,"Cannot delete yourself!");return;}
        int ok=JOptionPane.showConfirmDialog(this,"Delete this user?","Confirm",JOptionPane.YES_NO_OPTION);
        if(ok!=JOptionPane.YES_OPTION)return;
        try{
            PreparedStatement ps=DBConnection.getConnection().prepareStatement("UPDATE users SET active=0 WHERE id=?");
            ps.setInt(1,id);ps.executeUpdate();loadUsers();
        }catch(Exception ex){JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage());}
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

    private JTable styledTable(DefaultTableModel m){
        JTable t=new JTable(m);
        t.setBackground(CARD);t.setForeground(TEXT_W);
        t.setFont(new Font("SansSerif",Font.PLAIN,13));t.setRowHeight(36);t.setGridColor(BORDER);
        t.setSelectionBackground(new Color(99,102,241,60));t.setSelectionForeground(TEXT_W);
        JTableHeader h=t.getTableHeader();
        h.setBackground(new Color(20,30,65));h.setForeground(TEXT_W);
        h.setFont(new Font("SansSerif",Font.BOLD,13));
        return t;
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