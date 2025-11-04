

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;

class RoundedBorder implements Border {
    private int radius;
    private Color color;
    public RoundedBorder(int radius, Color color) { this.radius = radius; this.color = color; }
    public Insets getBorderInsets(Component c) { return new Insets(this.radius+1, this.radius+1, this.radius+2, this.radius+1); }
    public boolean isBorderOpaque() { return false; }
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(color);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(x+1, y+1, width-3, height-3, radius, radius);
    }
}

class FlatButton extends JButton {
    public FlatButton(String text, Color bg, Color fg) {
        super(text);
        setFocusPainted(false);
        setBackground(bg);
        setForeground(fg);
        setUI(new BasicButtonUI());
        setBorder(new RoundedBorder(10, bg.darker()));
        setOpaque(false);
        setContentAreaFilled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(110, 32));
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { setForeground(Color.white); }
            public void mouseExited(MouseEvent e) { setForeground(fg); }
            public void mousePressed(MouseEvent e) { setForeground(Color.white); }
            public void mouseReleased(MouseEvent e) { setForeground(fg); }
        });
    }

    public void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // gradient background
        Color c1 = getBackground();
        Color c2 = c1.darker();
        GradientPaint gp = new GradientPaint(0,0,c1,0,getHeight(),c2);
        g2.setPaint(gp);
        g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12);

        super.paintComponent(g);
        g2.dispose();
    }
}

/* ---------- Main Enhanced GUI ---------- */
public class GreenhouseAppEnhanced extends JFrame {
    private JTabbedPane tabs;
    private JLabel status;

    private DefaultTableModel greenhouseModel;
    private JTable greenhouseTable;

    private DefaultTableModel cropModel;
    private JTable cropTable;

    private DefaultTableModel ghCropModel;
    private JTable ghCropTable;

    private DefaultTableModel employeeModel;
    private JTable employeeTable;

    private DefaultTableModel monitoringModel;
    private JTable monitoringTable;

    private DefaultTableModel diseaseModel;
    private JTable diseaseTable;

    // Theme colors
    private final Color BASE_GREEN = new Color(34,139,34);   // forest green
    private final Color ACCENT = new Color(46,204,113);      // fresh green
    private final Color PANEL_BG = new Color(245, 252, 246); // near white with green tint

    public GreenhouseAppEnhanced() {
        setTitle("Smart Greenhouse - Dashboard");
        setSize(1100, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // header
        JPanel header = createHeader();
        add(header, BorderLayout.NORTH);

        // tabs
        tabs = new JTabbedPane();
        tabs.setBorder(new EmptyBorder(10,10,10,10));
        tabs.addTab("Greenhouses", createGreenhousePanel());
        tabs.addTab("Crops", createCropPanel());
        tabs.addTab("GH - Crops", createGreenhouseCropPanel());
        tabs.addTab("Employees", createEmployeePanel());
        tabs.addTab("Monitoring", createMonitoringPanel());
        tabs.addTab("Crop Diseases", createDiseasePanel());

        // customize tab font/color
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        add(tabs, BorderLayout.CENTER);

        // status bar
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(new MatteBorder(1,0,0,0, new Color(220,220,220)));
        status = new JLabel("Ready");
        status.setBorder(new EmptyBorder(6,10,6,10));
        statusBar.add(status, BorderLayout.WEST);
        add(statusBar, BorderLayout.SOUTH);

        // initial load
        SwingUtilities.invokeLater(this::refreshAll);
    }

    private JPanel createHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(BASE_GREEN);
        h.setPreferredSize(new Dimension(1000,72));
        h.setBorder(new EmptyBorder(8,12,8,12));

        JLabel title = new JLabel("<html><span style='color:white; font-size:18pt; font-weight:700;'>🌿 Smart Greenhouse</span><br/><span style='color:#e8f8f0; font-size:10pt;'>Crop & Environment Management</span></html>");
        title.setBorder(new EmptyBorder(6,6,6,6));
        h.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        right.setOpaque(false);

        FlatButton refresh = new FlatButton("Refresh", ACCENT, Color.white);
        refresh.addActionListener(e -> refreshAll());
        FlatButton export = new FlatButton("Export CSV", new Color(60,179,113), Color.white);
        export.addActionListener(e -> JOptionPane.showMessageDialog(this, "Export feature coming soon!"));
        right.add(refresh);
        right.add(export);
        h.add(right, BorderLayout.EAST);

        return h;
    }

    /* -------------------------
       Panels for each tab
       ------------------------- */

    private JPanel createGreenhousePanel() {
        JPanel p = basePanel();
        p.setLayout(new BorderLayout(8,8));

        // form at top
        JPanel form = formPanel("Add / Update Greenhouse");
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.anchor = GridBagConstraints.WEST;

        JLabel lblId = new JLabel("ID:");
        JTextField txtId = new JTextField(6);
        JLabel lblLoc = new JLabel("Location:");
        JTextField txtLoc = new JTextField(12);
        JLabel lblSize = new JLabel("Size (m²):");
        JTextField txtSize = new JTextField(8);
        JLabel lblTemp = new JLabel("Temp Range:");
        JTextField txtTemp = new JTextField(12);
        JLabel lblHum = new JLabel("Humidity:");
        JTextField txtHum = new JTextField(12);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        c.gridx=0;c.gridy=0; grid.add(lblId,c);
        c.gridx=1; grid.add(txtId,c);
        c.gridx=2; grid.add(lblLoc,c);
        c.gridx=3; grid.add(txtLoc,c);

        c.gridx=0;c.gridy=1; grid.add(lblSize,c);
        c.gridx=1; grid.add(txtSize,c);
        c.gridx=2; grid.add(lblTemp,c);
        c.gridx=3; grid.add(txtTemp,c);

        c.gridx=0;c.gridy=2; grid.add(lblHum,c);
        c.gridx=1; grid.add(txtHum,c);

        form.add(grid);

        FlatButton add = new FlatButton("Add", ACCENT, Color.white);
        FlatButton update = new FlatButton("Update", new Color(34,139,34), Color.white);
        FlatButton del = new FlatButton("Delete (by Location)", new Color(220,80,80), Color.white);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT,8,6));
        btns.setOpaque(false); btns.add(add); btns.add(update); btns.add(del);
        form.add(btns);

        p.add(form, BorderLayout.NORTH);

        // table center
        greenhouseModel = new DefaultTableModel(new String[]{"Greenhouse ID","Location","Size","Temperature Range","Humidity Range"},0) {
            public boolean isCellEditable(int r,int c){return false;}
        };
        greenhouseTable = new JTable(greenhouseModel);
        styleTable(greenhouseTable);
        p.add(new JScrollPane(greenhouseTable), BorderLayout.CENTER);

        // actions
        add.addActionListener(e -> {
            try {
                int id = Integer.parseInt(txtId.getText().trim());
                String loc = txtLoc.getText().trim();
                double size = Double.parseDouble(txtSize.getText().trim());
                String temp = txtTemp.getText().trim();
                String hum = txtHum.getText().trim();
                String sql = "INSERT INTO Greenhouse (greenhouse_id, location, size, temperature_range, humidity_range) VALUES (?, ?, ?, ?, ?)";
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1,id); ps.setString(2,loc); ps.setDouble(3,size); ps.setString(4,temp); ps.setString(5,hum);
                    ps.executeUpdate();
                }
                setStatus("Greenhouse added.");
                refreshGreenhouse();
            } catch (Exception ex) { showError("Add greenhouse failed.", ex); }
        });

        update.addActionListener(e -> {
            try {
                int id = Integer.parseInt(txtId.getText().trim());
                String loc = txtLoc.getText().trim();
                double size = Double.parseDouble(txtSize.getText().trim());
                String temp = txtTemp.getText().trim();
                String hum = txtHum.getText().trim();
                String sql = "UPDATE Greenhouse SET location=?, size=?, temperature_range=?, humidity_range=? WHERE greenhouse_id=?";
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1,loc); ps.setDouble(2,size); ps.setString(3,temp); ps.setString(4,hum); ps.setInt(5,id);
                    int updated = ps.executeUpdate();
                    if (updated==0) JOptionPane.showMessageDialog(this,"No greenhouse with that ID.");
                }
                setStatus("Greenhouse updated.");
                refreshGreenhouse();
            } catch (Exception ex) { showError("Update greenhouse failed.", ex); }
        });

        del.addActionListener(e -> {
            try {
                String loc = txtLoc.getText().trim();
                if (loc.isEmpty()) { JOptionPane.showMessageDialog(this,"Enter location to delete."); return; }
                int conf = JOptionPane.showConfirmDialog(this,"Delete greenhouse where location='"+loc+"'?","Confirm",JOptionPane.YES_NO_OPTION);
                if (conf != JOptionPane.YES_OPTION) return;
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement("DELETE FROM Greenhouse WHERE location = ?")) {
                    ps.setString(1, loc);
                    int d = ps.executeUpdate();
                    setStatus("Deleted "+d+" greenhouse(s).");
                    refreshAll();
                }
            } catch (SQLException ex) { showError("Delete greenhouse failed.", ex); }
        });

        greenhouseTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int r = greenhouseTable.getSelectedRow();
                if (r>=0) {
                    txtId.setText(greenhouseModel.getValueAt(r,0).toString());
                    txtLoc.setText((String)greenhouseModel.getValueAt(r,1));
                    txtSize.setText(greenhouseModel.getValueAt(r,2).toString());
                    txtTemp.setText((String)greenhouseModel.getValueAt(r,3));
                    txtHum.setText((String)greenhouseModel.getValueAt(r,4));
                }
            }
        });

        return p;
    }

    private JPanel createCropPanel() {
        JPanel p = basePanel();
        p.setLayout(new BorderLayout(8,8));
        JPanel form = formPanel("Crops - Add / Update");
        JPanel g = new JPanel(new GridBagLayout()); g.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints(); c.insets=new Insets(6,6,6,6);
        JLabel l1=new JLabel("Crop ID:"); JTextField t1=new JTextField(6);
        JLabel l2=new JLabel("Name:"); JTextField t2=new JTextField(12);
        JLabel l3=new JLabel("Type:"); JTextField t3=new JTextField(10);
        JLabel l4=new JLabel("Season:"); JTextField t4=new JTextField(10);
        JLabel l5=new JLabel("Harvest:"); JTextField t5=new JTextField(10);
        c.gridx=0;c.gridy=0; g.add(l1,c); c.gridx=1; g.add(t1,c); c.gridx=2; g.add(l2,c); c.gridx=3; g.add(t2,c);
        c.gridx=0;c.gridy=1; g.add(l3,c); c.gridx=1; g.add(t3,c); c.gridx=2; g.add(l4,c); c.gridx=3; g.add(t4,c);
        c.gridx=0;c.gridy=2; g.add(l5,c); c.gridx=1; g.add(t5,c);
        form.add(g);
        FlatButton add=new FlatButton("Add", ACCENT, Color.white), update=new FlatButton("Update", BASE_GREEN, Color.white), del=new FlatButton("Delete (by Name)", new Color(200,60,60), Color.white);
        JPanel bs=new JPanel(new FlowLayout(FlowLayout.LEFT,8,6)); bs.setOpaque(false); bs.add(add); bs.add(update); bs.add(del);
        form.add(bs);
        p.add(form, BorderLayout.NORTH);

        cropModel = new DefaultTableModel(new String[]{"CropID","Name","Type","Season","Harvest"},0){public boolean isCellEditable(int r,int c){return false;}};
        cropTable = new JTable(cropModel); styleTable(cropTable); p.add(new JScrollPane(cropTable), BorderLayout.CENTER);

        add.addActionListener(e->{
            try {
                int id=Integer.parseInt(t1.getText().trim());
                String name=t2.getText().trim(), type=t3.getText().trim(), season=t4.getText().trim(), harvest=t5.getText().trim();
                String sql="INSERT INTO Crop (crop_id, crop_name, crop_type, planting_season, harvesting_time) VALUES (?,?,?,?,?)";
                try (Connection conn=DBConnection.getConnection(); PreparedStatement ps=conn.prepareStatement(sql)) {
                    ps.setInt(1,id); ps.setString(2,name); ps.setString(3,type); ps.setString(4,season); ps.setString(5,harvest); ps.executeUpdate();
                }
                setStatus("Crop added."); refreshCrop();
            } catch(Exception ex){ showError("Add crop failed.", ex); }
        });

        update.addActionListener(e->{
            try {
                int id=Integer.parseInt(t1.getText().trim());
                String name=t2.getText().trim(), type=t3.getText().trim(), season=t4.getText().trim(), harvest=t5.getText().trim();
                String sql="UPDATE Crop SET crop_name=?, crop_type=?, planting_season=?, harvesting_time=? WHERE crop_id=?";
                try (Connection conn=DBConnection.getConnection(); PreparedStatement ps=conn.prepareStatement(sql)) {
                    ps.setString(1,name); ps.setString(2,type); ps.setString(3,season); ps.setString(4,harvest); ps.setInt(5,id); ps.executeUpdate();
                }
                setStatus("Crop updated."); refreshCrop();
            } catch(Exception ex){ showError("Update crop failed.", ex); }
        });

        del.addActionListener(e->{
            try {
                String name = t2.getText().trim();
                if (name.isEmpty()) { JOptionPane.showMessageDialog(this,"Enter crop name to delete"); return; }
                int conf = JOptionPane.showConfirmDialog(this,"Delete crop '"+name+"'?","Confirm",JOptionPane.YES_NO_OPTION);
                if (conf!=JOptionPane.YES_OPTION) return;
                try (Connection conn=DBConnection.getConnection(); PreparedStatement ps=conn.prepareStatement("DELETE FROM Crop WHERE crop_name = ?")) {
                    ps.setString(1,name); int d=ps.executeUpdate(); setStatus("Deleted "+d+" crop(s)."); refreshAll();
                }
            } catch(SQLException ex){ showError("Delete crop failed.", ex); }
        });

        cropTable.addMouseListener(new MouseAdapter(){ public void mouseClicked(MouseEvent e){
            int r=cropTable.getSelectedRow(); if (r>=0) {
                t1.setText(cropModel.getValueAt(r,0).toString());
                t2.setText((String)cropModel.getValueAt(r,1));
                t3.setText((String)cropModel.getValueAt(r,2));
                t4.setText((String)cropModel.getValueAt(r,3));
                t5.setText((String)cropModel.getValueAt(r,4));
            }
        }});

        return p;
    }

    private JPanel createGreenhouseCropPanel() {
        JPanel p = basePanel();
        p.setLayout(new BorderLayout(8,8));
        JPanel form = formPanel("Assign Crop to Greenhouse (GH-Crop)");
        GridBagConstraints c = new GridBagConstraints(); c.insets=new Insets(6,6,6,6);
        JLabel l1=new JLabel("GC ID:"); JTextField t1=new JTextField(6);
        JLabel l2=new JLabel("Greenhouse ID:"); JTextField t2=new JTextField(6);
        JLabel l3=new JLabel("Crop ID:"); JTextField t3=new JTextField(6);
        JLabel l4=new JLabel("Planting (YYYY-MM-DD):"); JTextField t4=new JTextField(10);
        JLabel l5=new JLabel("Expected Harvest (YYYY-MM-DD):"); JTextField t5=new JTextField(10);
        JPanel g=new JPanel(new GridBagLayout()); g.setOpaque(false);
        c.gridx=0;c.gridy=0; g.add(l1,c); c.gridx=1; g.add(t1,c); c.gridx=2; g.add(l2,c); c.gridx=3; g.add(t2,c);
        c.gridx=0;c.gridy=1; g.add(l3,c); c.gridx=1; g.add(t3,c); c.gridx=2; g.add(l4,c); c.gridx=3; g.add(t4,c);
        c.gridx=0;c.gridy=2; g.add(l5,c); c.gridx=1; g.add(t5,c);
        form.add(g);
        FlatButton add=new FlatButton("Add", ACCENT, Color.white), upd=new FlatButton("Update", BASE_GREEN, Color.white), del=new FlatButton("Delete", new Color(200,60,60), Color.white);
        JPanel bs=new JPanel(new FlowLayout(FlowLayout.LEFT,8,6)); bs.setOpaque(false); bs.add(add); bs.add(upd); bs.add(del); form.add(bs);
        p.add(form, BorderLayout.NORTH);

        ghCropModel = new DefaultTableModel(new String[]{"GC_ID","Greenhouse_ID","Crop_ID","Planting_Date","Expected_Harvest"},0){public boolean isCellEditable(int r,int c){return false;}};
        ghCropTable = new JTable(ghCropModel); styleTable(ghCropTable); p.add(new JScrollPane(ghCropTable), BorderLayout.CENTER);

        add.addActionListener(e->{
            try {
                int id=Integer.parseInt(t1.getText().trim()), gh=Integer.parseInt(t2.getText().trim()), crop=Integer.parseInt(t3.getText().trim());
                Date plant=Date.valueOf(t4.getText().trim()), harvest=Date.valueOf(t5.getText().trim());
                String sql="INSERT INTO Greenhouse_Crop (gc_id, greenhouse_id, crop_id, planting_date, expected_harvest_date) VALUES (?,?,?,?,?)";
                try (Connection conn=DBConnection.getConnection(); PreparedStatement ps=conn.prepareStatement(sql)) {
                    ps.setInt(1,id); ps.setInt(2,gh); ps.setInt(3,crop); ps.setDate(4,plant); ps.setDate(5,harvest); ps.executeUpdate();
                }
                setStatus("Assignment added."); refreshGhCrop();
            } catch(Exception ex){ showError("Add GH-Crop failed.", ex); }
        });

        upd.addActionListener(e->{
            try {
                int id=Integer.parseInt(t1.getText().trim()), gh=Integer.parseInt(t2.getText().trim()), crop=Integer.parseInt(t3.getText().trim());
                Date plant=Date.valueOf(t4.getText().trim()), harvest=Date.valueOf(t5.getText().trim());
                String sql="UPDATE Greenhouse_Crop SET greenhouse_id=?, crop_id=?, planting_date=?, expected_harvest_date=? WHERE gc_id=?";
                try (Connection conn=DBConnection.getConnection(); PreparedStatement ps=conn.prepareStatement(sql)) {
                    ps.setInt(1,gh); ps.setInt(2,crop); ps.setDate(3,plant); ps.setDate(4,harvest); ps.setInt(5,id); ps.executeUpdate();
                }
                setStatus("Assignment updated."); refreshGhCrop();
            } catch(Exception ex){ showError("Update GH-Crop failed.", ex); }
        });

        del.addActionListener(e->{
            try { int id=Integer.parseInt(t1.getText().trim());
                int conf=JOptionPane.showConfirmDialog(this,"Delete GC_ID="+id+"?","Confirm",JOptionPane.YES_NO_OPTION); if (conf!=JOptionPane.YES_OPTION) return;
                try (Connection conn=DBConnection.getConnection(); PreparedStatement ps=conn.prepareStatement("DELETE FROM Greenhouse_Crop WHERE gc_id=?")) { ps.setInt(1,id); int d=ps.executeUpdate(); setStatus("Deleted "+d); refreshGhCrop(); }
            } catch(Exception ex){ showError("Delete GH-Crop failed.", ex); }
        });

        ghCropTable.addMouseListener(new MouseAdapter(){ public void mouseClicked(MouseEvent e){ int r=ghCropTable.getSelectedRow(); if (r>=0) { t1.setText(ghCropModel.getValueAt(r,0).toString()); t2.setText(ghCropModel.getValueAt(r,1).toString()); t3.setText(ghCropModel.getValueAt(r,2).toString()); t4.setText(ghCropModel.getValueAt(r,3).toString()); t5.setText(ghCropModel.getValueAt(r,4).toString()); } } });

        return p;
    }

    private JPanel createEmployeePanel() {
        JPanel p = basePanel();
        p.setLayout(new BorderLayout(8,8));
        JPanel form = formPanel("Employees - Add / Update");
        GridBagConstraints c = new GridBagConstraints(); c.insets=new Insets(6,6,6,6);
        JLabel l1=new JLabel("Emp ID:"); JTextField t1=new JTextField(6);
        JLabel l2=new JLabel("Name:"); JTextField t2=new JTextField(12);
        JLabel l3=new JLabel("Role:"); JTextField t3=new JTextField(10);
        JLabel l4=new JLabel("Contact:"); JTextField t4=new JTextField(10);
        JLabel l5=new JLabel("Greenhouse ID:"); JTextField t5=new JTextField(6);
        JPanel g=new JPanel(new GridBagLayout()); g.setOpaque(false);
        c.gridx=0;c.gridy=0; g.add(l1,c); c.gridx=1; g.add(t1,c); c.gridx=2; g.add(l2,c); c.gridx=3; g.add(t2,c);
        c.gridx=0;c.gridy=1; g.add(l3,c); c.gridx=1; g.add(t3,c); c.gridx=2; g.add(l4,c); c.gridx=3; g.add(t4,c);
        c.gridx=0;c.gridy=2; g.add(l5,c); c.gridx=1; g.add(t5,c);
        form.add(g);
        FlatButton add=new FlatButton("Add", ACCENT, Color.white), upd=new FlatButton("Update", BASE_GREEN, Color.white), del=new FlatButton("Delete (by Role)", new Color(200,60,60), Color.white);
        JPanel bs=new JPanel(new FlowLayout(FlowLayout.LEFT,8,6)); bs.setOpaque(false); bs.add(add); bs.add(upd); bs.add(del); form.add(bs);
        p.add(form, BorderLayout.NORTH);

        employeeModel = new DefaultTableModel(new String[]{"EmpID","Name","Role","Contact","GreenhouseID"},0){public boolean isCellEditable(int r,int c){return false;}};
        employeeTable = new JTable(employeeModel); styleTable(employeeTable); p.add(new JScrollPane(employeeTable), BorderLayout.CENTER);

        add.addActionListener(e->{
            try {
                int id=Integer.parseInt(t1.getText().trim()); String name=t2.getText().trim(), role=t3.getText().trim(), contact=t4.getText().trim(); int gh=Integer.parseInt(t5.getText().trim());
                String sql="INSERT INTO Employee (emp_id, emp_name, role, contact, greenhouse_id) VALUES (?,?,?,?,?)";
                try (Connection conn=DBConnection.getConnection(); PreparedStatement ps=conn.prepareStatement(sql)) { ps.setInt(1,id); ps.setString(2,name); ps.setString(3,role); ps.setString(4,contact); ps.setInt(5,gh); ps.executeUpdate(); }
                setStatus("Employee added."); refreshEmployee();
            } catch(Exception ex){ showError("Add employee failed.", ex); }
        });

        upd.addActionListener(e->{
            try {
                int id=Integer.parseInt(t1.getText().trim()); String name=t2.getText().trim(), role=t3.getText().trim(), contact=t4.getText().trim(); int gh=Integer.parseInt(t5.getText().trim());
                String sql="UPDATE Employee SET emp_name=?, role=?, contact=?, greenhouse_id=? WHERE emp_id=?";
                try (Connection conn=DBConnection.getConnection(); PreparedStatement ps=conn.prepareStatement(sql)) { ps.setString(1,name); ps.setString(2,role); ps.setString(3,contact); ps.setInt(4,gh); ps.setInt(5,id); ps.executeUpdate(); }
                setStatus("Employee updated."); refreshEmployee();
            } catch(Exception ex){ showError("Update employee failed.", ex); }
        });

        del.addActionListener(e->{
            try { String role = t3.getText().trim(); if (role.isEmpty()) { JOptionPane.showMessageDialog(this,"Enter role to delete"); return; }
                int conf=JOptionPane.showConfirmDialog(this,"Delete employees with role='"+role+"'?","Confirm",JOptionPane.YES_NO_OPTION); if (conf!=JOptionPane.YES_OPTION) return;
                try (Connection conn=DBConnection.getConnection(); PreparedStatement ps=conn.prepareStatement("DELETE FROM Employee WHERE role=?")) { ps.setString(1,role); int d=ps.executeUpdate(); setStatus("Deleted "+d+" employee(s)"); refreshEmployee(); }
            } catch(Exception ex){ showError("Delete employee failed.", ex); }
        });

        employeeTable.addMouseListener(new MouseAdapter(){ public void mouseClicked(MouseEvent e){ int r=employeeTable.getSelectedRow(); if (r>=0) { t1.setText(employeeModel.getValueAt(r,0).toString()); t2.setText((String)employeeModel.getValueAt(r,1)); t3.setText((String)employeeModel.getValueAt(r,2)); t4.setText((String)employeeModel.getValueAt(r,3)); t5.setText(employeeModel.getValueAt(r,4).toString()); } } });

        return p;
    }

    private JPanel createMonitoringPanel() {
        JPanel p = basePanel();
        p.setLayout(new BorderLayout(8,8));
        JPanel form=formPanel("Monitoring - Add / Update");
        GridBagConstraints c=new GridBagConstraints(); c.insets=new Insets(6,6,6,6);
        JLabel l1=new JLabel("Monitor ID:"); JTextField t1=new JTextField(6);
        JLabel l2=new JLabel("Greenhouse ID:"); JTextField t2=new JTextField(6);
        JLabel l3=new JLabel("Date (YYYY-MM-DD):"); JTextField t3=new JTextField(10);
        JLabel l4=new JLabel("Temperature:"); JTextField t4=new JTextField(8);
        JLabel l5=new JLabel("Humidity:"); JTextField t5=new JTextField(8);
        JLabel l6=new JLabel("Water Level:"); JTextField t6=new JTextField(8);
        JPanel g=new JPanel(new GridBagLayout()); g.setOpaque(false);
        c.gridx=0;c.gridy=0; g.add(l1,c); c.gridx=1; g.add(t1,c); c.gridx=2; g.add(l2,c); c.gridx=3; g.add(t2,c);
        c.gridx=0;c.gridy=1; g.add(l3,c); c.gridx=1; g.add(t3,c); c.gridx=2; g.add(l4,c); c.gridx=3; g.add(t4,c);
        c.gridx=0;c.gridy=2; g.add(l5,c); c.gridx=1; g.add(t5,c); c.gridx=2; g.add(l6,c); c.gridx=3; g.add(t6,c);
        form.add(g);
        FlatButton add=new FlatButton("Add", ACCENT, Color.white), upd=new FlatButton("Update", BASE_GREEN, Color.white), del=new FlatButton("Delete older than", new Color(200,60,60), Color.white);
        JPanel bs=new JPanel(new FlowLayout(FlowLayout.LEFT,8,6)); bs.setOpaque(false); bs.add(add); bs.add(upd); bs.add(del); form.add(bs);
        p.add(form, BorderLayout.NORTH);

        monitoringModel = new DefaultTableModel(new String[]{"MonitorID","GreenhouseID","Date","Temperature","Humidity","Water"},0){public boolean isCellEditable(int r,int c){return false;}};
        monitoringTable = new JTable(monitoringModel); styleTable(monitoringTable); p.add(new JScrollPane(monitoringTable), BorderLayout.CENTER);

        add.addActionListener(e->{
            try {
                int id=Integer.parseInt(t1.getText().trim()); int gh=Integer.parseInt(t2.getText().trim()); Date dt=Date.valueOf(t3.getText().trim()); double temp=Double.parseDouble(t4.getText().trim()); double hum=Double.parseDouble(t5.getText().trim()); double water=Double.parseDouble(t6.getText().trim());
                String sql="INSERT INTO Monitoring (monitor_id, greenhouse_id, date, temperature, humidity, water_level) VALUES (?,?,?,?,?,?)";
                try (Connection conn=DBConnection.getConnection(); PreparedStatement ps=conn.prepareStatement(sql)) { ps.setInt(1,id); ps.setInt(2,gh); ps.setDate(3,dt); ps.setDouble(4,temp); ps.setDouble(5,hum); ps.setDouble(6,water); ps.executeUpdate(); }
                setStatus("Monitoring added."); refreshMonitoring();
            } catch(Exception ex){ showError("Add monitoring failed.", ex); }
        });

        upd.addActionListener(e->{
            try {
                int id=Integer.parseInt(t1.getText().trim()); int gh=Integer.parseInt(t2.getText().trim()); Date dt=Date.valueOf(t3.getText().trim()); double temp=Double.parseDouble(t4.getText().trim()); double hum=Double.parseDouble(t5.getText().trim()); double water=Double.parseDouble(t6.getText().trim());
                String sql="UPDATE Monitoring SET greenhouse_id=?, date=?, temperature=?, humidity=?, water_level=? WHERE monitor_id=?";
                try (Connection conn=DBConnection.getConnection(); PreparedStatement ps=conn.prepareStatement(sql)) { ps.setInt(1,gh); ps.setDate(2,dt); ps.setDouble(3,temp); ps.setDouble(4,hum); ps.setDouble(5,water); ps.setInt(6,id); ps.executeUpdate(); }
                setStatus("Monitoring updated."); refreshMonitoring();
            } catch(Exception ex){ showError("Update monitoring failed.", ex); }
        });

        del.addActionListener(e->{
            try {
                Date cutoff = Date.valueOf(t3.getText().trim());
                int conf=JOptionPane.showConfirmDialog(this,"Delete monitoring older than "+cutoff+"?","Confirm",JOptionPane.YES_NO_OPTION); if (conf!=JOptionPane.YES_OPTION) return;
                try (Connection conn=DBConnection.getConnection(); PreparedStatement ps=conn.prepareStatement("DELETE FROM Monitoring WHERE date < ?")) { ps.setDate(1,cutoff); int d=ps.executeUpdate(); setStatus("Deleted "+d+" records."); refreshMonitoring(); }
            } catch(Exception ex){ showError("Delete monitoring failed.", ex); }
        });

        monitoringTable.addMouseListener(new MouseAdapter(){ public void mouseClicked(MouseEvent e){ int r=monitoringTable.getSelectedRow(); if (r>=0) { t1.setText(monitoringModel.getValueAt(r,0).toString()); t2.setText(monitoringModel.getValueAt(r,1).toString()); t3.setText(monitoringModel.getValueAt(r,2).toString()); t4.setText(monitoringModel.getValueAt(r,3).toString()); t5.setText(monitoringModel.getValueAt(r,4).toString()); t6.setText(monitoringModel.getValueAt(r,5).toString()); } } });

        return p;
    }

    private JPanel createDiseasePanel() {
        JPanel p = basePanel();
        p.setLayout(new BorderLayout(8,8));
        JPanel form = formPanel("Crop Diseases - Add / Update");
        GridBagConstraints c=new GridBagConstraints(); c.insets=new Insets(6,6,6,6);
        JLabel l1=new JLabel("Disease ID:"); JTextField t1=new JTextField(6);
        JLabel l2=new JLabel("Crop ID:"); JTextField t2=new JTextField(6);
        JLabel l3=new JLabel("Disease Name:"); JTextField t3=new JTextField(14);
        JLabel l4=new JLabel("Symptoms:"); JTextField t4=new JTextField(18);
        JLabel l5=new JLabel("Treatment:"); JTextField t5=new JTextField(18);
        JPanel g=new JPanel(new GridBagLayout()); g.setOpaque(false);
        c.gridx=0;c.gridy=0; g.add(l1,c); c.gridx=1; g.add(t1,c); c.gridx=2; g.add(l2,c); c.gridx=3; g.add(t2,c);
        c.gridx=0;c.gridy=1; g.add(l3,c); c.gridx=1; c.gridwidth=3; g.add(t3,c); c.gridwidth=1;
        c.gridx=0;c.gridy=2; g.add(l4,c); c.gridx=1; c.gridwidth=3; g.add(t4,c); c.gridwidth=1;
        c.gridx=0;c.gridy=3; g.add(l5,c); c.gridx=1; c.gridwidth=3; g.add(t5,c); c.gridwidth=1;
        form.add(g);
        FlatButton add=new FlatButton("Add", ACCENT, Color.white), upd=new FlatButton("Update", BASE_GREEN, Color.white), del=new FlatButton("Delete (by Name)", new Color(200,60,60), Color.white);
        JPanel bs=new JPanel(new FlowLayout(FlowLayout.LEFT,8,6)); bs.setOpaque(false); bs.add(add); bs.add(upd); bs.add(del); form.add(bs);
        p.add(form, BorderLayout.NORTH);

        diseaseModel = new DefaultTableModel(new String[]{"DiseaseID","CropID","DiseaseName","Symptoms","Treatment"},0){public boolean isCellEditable(int r,int c){return false;}};
        diseaseTable = new JTable(diseaseModel); styleTable(diseaseTable); p.add(new JScrollPane(diseaseTable), BorderLayout.CENTER);

        add.addActionListener(e->{
            try {
                int id=Integer.parseInt(t1.getText().trim()); int crop=Integer.parseInt(t2.getText().trim()); String name=t3.getText().trim(), sym=t4.getText().trim(), treat=t5.getText().trim();
                String sql="INSERT INTO Crop_Disease (disease_id, crop_id, disease_name, symptoms, treatment) VALUES (?,?,?,?,?)";
                try (Connection conn=DBConnection.getConnection(); PreparedStatement ps=conn.prepareStatement(sql)) { ps.setInt(1,id); ps.setInt(2,crop); ps.setString(3,name); ps.setString(4,sym); ps.setString(5,treat); ps.executeUpdate(); }
                setStatus("Disease added."); refreshDisease();
            } catch(Exception ex){ showError("Add disease failed.", ex); }
        });

        upd.addActionListener(e->{
            try {
                int id=Integer.parseInt(t1.getText().trim()); int crop=Integer.parseInt(t2.getText().trim()); String name=t3.getText().trim(), sym=t4.getText().trim(), treat=t5.getText().trim();
                String sql="UPDATE Crop_Disease SET crop_id=?, disease_name=?, symptoms=?, treatment=? WHERE disease_id=?";
                try (Connection conn=DBConnection.getConnection(); PreparedStatement ps=conn.prepareStatement(sql)) { ps.setInt(1,crop); ps.setString(2,name); ps.setString(3,sym); ps.setString(4,treat); ps.setInt(5,id); ps.executeUpdate(); }
                setStatus("Disease updated."); refreshDisease();
            } catch(Exception ex){ showError("Update disease failed.", ex); }
        });

        del.addActionListener(e->{
            try { String name=t3.getText().trim(); if (name.isEmpty()) { JOptionPane.showMessageDialog(this,"Enter disease name to delete"); return; } int conf=JOptionPane.showConfirmDialog(this,"Delete disease '"+name+"'?","Confirm",JOptionPane.YES_NO_OPTION); if (conf!=JOptionPane.YES_OPTION) return;
                try (Connection conn=DBConnection.getConnection(); PreparedStatement ps=conn.prepareStatement("DELETE FROM Crop_Disease WHERE disease_name = ?")) { ps.setString(1,name); int d=ps.executeUpdate(); setStatus("Deleted "+d+" disease record(s)."); refreshDisease(); }
            } catch(Exception ex){ showError("Delete disease failed.", ex); }
        });

        diseaseTable.addMouseListener(new MouseAdapter(){ public void mouseClicked(MouseEvent e){ int r=diseaseTable.getSelectedRow(); if (r>=0) { t1.setText(diseaseModel.getValueAt(r,0).toString()); t2.setText(diseaseModel.getValueAt(r,1).toString()); t3.setText((String)diseaseModel.getValueAt(r,2)); t4.setText((String)diseaseModel.getValueAt(r,3)); t5.setText((String)diseaseModel.getValueAt(r,4)); } } });

        return p;
    }

    /* ---------- Helper UI factories ---------- */
    private JPanel basePanel() {
        JPanel p = new JPanel(new BorderLayout(6,6));
        p.setBackground(PANEL_BG);
        p.setBorder(new EmptyBorder(10,10,10,10));
        return p;
    }
    private JPanel formPanel(String title) {
        JPanel f = new JPanel();
        f.setLayout(new BoxLayout(f, BoxLayout.Y_AXIS));
        f.setOpaque(false);
        JLabel t = new JLabel(title); t.setFont(new Font("SansSerif", Font.BOLD, 14));
        t.setBorder(new EmptyBorder(6,6,6,6));
        f.add(t);
        f.add(Box.createVerticalStrut(4));
        return f;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(26);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.setSelectionBackground(new Color(46,160,90));
        table.setSelectionForeground(Color.white);

        // alternate row colors
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private final Color even = new Color(252,255,252);
            private final Color odd = Color.white;
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                if (!isSelected) setBackground((row % 2 == 0) ? even : odd);
                setBorder(noFocusBorder);
                return this;
            }
        });
    }

    /* ---------- Database refresh methods ---------- */
    private void refreshAll() { refreshGreenhouse(); refreshCrop(); refreshGhCrop(); refreshEmployee(); refreshMonitoring(); refreshDisease(); }

    private void refreshGreenhouse() {
        SwingUtilities.invokeLater(() -> {
            setStatus("Loading greenhouses...");
            greenhouseModel.setRowCount(0);
            try (Connection conn = DBConnection.getConnection();
                 Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM Greenhouse")) {
                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getInt("greenhouse_id"));
                    row.add(rs.getString("location"));
                    row.add(rs.getDouble("size"));
                    row.add(rs.getString("temperature_range"));
                    row.add(rs.getString("humidity_range"));
                    greenhouseModel.addRow(row);
                }
                setStatus("Greenhouses loaded.");
            } catch (SQLException ex) { showError("Load greenhouses failed.", ex); }
        });
    }

    private void refreshCrop() {
        SwingUtilities.invokeLater(() -> {
            setStatus("Loading crops...");
            cropModel.setRowCount(0);
            try (Connection conn = DBConnection.getConnection();
                 Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM Crop")) {
                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getInt("crop_id"));
                    row.add(rs.getString("crop_name"));
                    row.add(rs.getString("crop_type"));
                    row.add(rs.getString("planting_season"));
                    row.add(rs.getString("harvesting_time"));
                    cropModel.addRow(row);
                }
                setStatus("Crops loaded.");
            } catch (SQLException ex) { showError("Load crops failed.", ex); }
        });
    }

    private void refreshGhCrop() {
        SwingUtilities.invokeLater(() -> {
            setStatus("Loading greenhouse-crop assignments...");
            ghCropModel.setRowCount(0);
            try (Connection conn = DBConnection.getConnection();
                 Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM Greenhouse_Crop")) {
                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getInt("gc_id"));
                    row.add(rs.getInt("greenhouse_id"));
                    row.add(rs.getInt("crop_id"));
                    row.add(rs.getDate("planting_date").toString());
                    row.add(rs.getDate("expected_harvest_date").toString());
                    ghCropModel.addRow(row);
                }
                setStatus("GH-Crop assignments loaded.");
            } catch (SQLException ex) { showError("Load GH-Crop failed.", ex); }
        });
    }

    private void refreshEmployee() {
        SwingUtilities.invokeLater(() -> {
            setStatus("Loading employees...");
            employeeModel.setRowCount(0);
            try (Connection conn = DBConnection.getConnection();
                 Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM Employee")) {
                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getInt("emp_id"));
                    row.add(rs.getString("emp_name"));
                    row.add(rs.getString("role"));
                    row.add(rs.getString("contact"));
                    row.add(rs.getInt("greenhouse_id"));
                    employeeModel.addRow(row);
                }
                setStatus("Employees loaded.");
            } catch (SQLException ex) { showError("Load employees failed.", ex); }
        });
    }

    private void refreshMonitoring() {
        SwingUtilities.invokeLater(() -> {
            setStatus("Loading monitoring data...");
            monitoringModel.setRowCount(0);
            try (Connection conn = DBConnection.getConnection();
                 Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM Monitoring")) {
                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getInt("monitor_id"));
                    row.add(rs.getInt("greenhouse_id"));
                    row.add(rs.getDate("date").toString());
                    row.add(rs.getDouble("temperature"));
                    row.add(rs.getDouble("humidity"));
                    row.add(rs.getDouble("water_level"));
                    monitoringModel.addRow(row);
                }
                setStatus("Monitoring loaded.");
            } catch (SQLException ex) { showError("Load monitoring failed.", ex); }
        });
    }

    private void refreshDisease() {
        SwingUtilities.invokeLater(() -> {
            setStatus("Loading crop diseases...");
            diseaseModel.setRowCount(0);
            try (Connection conn = DBConnection.getConnection();
                 Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM Crop_Disease")) {
                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getInt("disease_id"));
                    row.add(rs.getInt("crop_id"));
                    row.add(rs.getString("disease_name"));
                    row.add(rs.getString("symptoms"));
                    row.add(rs.getString("treatment"));
                    diseaseModel.addRow(row);
                }
                setStatus("Diseases loaded.");
            } catch (SQLException ex) { showError("Load diseases failed.", ex); }
        });
    }

    private void setStatus(String s) { status.setText(s); }
    private void showError(String msg, Exception ex) {
        JOptionPane.showMessageDialog(this, msg + "\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        setStatus("Error: " + ex.getMessage());
    }

    /* ---------- Main ---------- */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GreenhouseAppEnhanced app = new GreenhouseAppEnhanced();
            app.setVisible(true);
        });
    }
}
