/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package persunite;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.sql.ResultSet;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 *
 * @author cclsinformatique
 */
public class PersUniteFrame extends javax.swing.JFrame {
private AgentTableManager agentManager;
    /**
     * Creates new form PersUniteFrame
     */
    public PersUniteFrame() {
        initComponents();
        KeyAdapter numericListener = new KeyAdapter()
{
    @Override
    public void keyTyped(KeyEvent e)
    {
        char c = e.getKeyChar();

        if(!Character.isDigit(c)
                && c != '.'
                && c != KeyEvent.VK_BACK_SPACE)
        {
            e.consume();
        }
    }
};

jTextField3.addKeyListener(numericListener);
jTextField4.addKeyListener(numericListener);
jTextField5.addKeyListener(numericListener);
jTextField6.addKeyListener(numericListener);
        new AgentTableManager(AgentTable);
    }
public void setAdminAccess(boolean value) {

    paramétrages.setEnabled(value);

    // أو:
    // paramétrages.setVisible(value);
}

private void loadAgentsToPrintPointage() {
    // 1. Create a dynamic table model with Checkbox column support
    DefaultTableModel model = new DefaultTableModel(
        new Object[]{"MATRIM", "NOMX", "PRENX", "Selected"}, 0
    ) {
        @Override
        public Class<?> getColumnClass(int columnIndex) {
            // Index 3 is the "Selected" column. Returning Boolean.class 
            // forces Java Swing to render real, interactive checkboxes.
            if (columnIndex == 3) {
                return Boolean.class;
            }
            return super.getColumnClass(columnIndex);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            // Only the Selected checkbox column (Index 3) should be editable
            return column == 3;
        }
    };

    // 2. Fetch agent records from your database
    String query = "SELECT MATRIM, NOMX, PRENX FROM agent ORDER BY NOMX, PRENX";
    
    // Choose your connection object (DBManager.getConnection() or DB connection URL)
    try (Connection conn = DBManager.getConnection(); 
         Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(query)) {

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getString("MATRIM"),
                rs.getString("NOMX"),
                rs.getString("PRENX"),
                Boolean.FALSE // Default state is unchecked
            });
        }

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, 
                "Erreur lors du chargement des agents : " + e.getMessage(), 
                "Erreur de Base de Données", 
                JOptionPane.ERROR_MESSAGE);
        return;
    }

    // 3. Create the JTable and apply modern designs
    JTable table = new JTable(model);
    table.setRowHeight(24); // Give cells generous height
    table.getTableHeader().setReorderingAllowed(false);

    // Apply your custom ModernTableRenderer to non-checkbox columns
    ModernTableRenderer modernRenderer = new ModernTableRenderer();
    for (int i = 0; i < 3; i++) {
        table.getColumnModel().getColumn(i).setCellRenderer(modernRenderer);
    }

    // 4. Wrap the table in a Scroll Pane (Required for JTable headers)
    JScrollPane scrollPane = new JScrollPane(table);

    // 5. Safely add the ScrollPane to jPanel3 without breaking defaults
    jPanel3.removeAll(); // Clear any previous tables or components
    jPanel3.setLayout(new java.awt.BorderLayout()); // Allow table to scale seamlessly
    jPanel3.add(scrollPane, java.awt.BorderLayout.CENTER);

    // 6. Refresh panel displays
    jPanel3.revalidate();
    jPanel3.repaint();
}
private void loadAgentInfo(String matrim)
{
    String sql =
        "SELECT " +
        "a.MATRIM, " +
        "a.NOMX, " +
        "a.PRENX, " +
        "IFNULL(wg.nom,'---') AS group_name " +
        "FROM agent a " +
        "LEFT JOIN EmployeeAssignment ea " +
        "ON ea.agent_matrim = a.MATRIM " +
        "AND ea.active = 1 " +
        "LEFT JOIN WorkGroup wg " +
        "ON wg.id = ea.group_id " +
        "WHERE a.MATRIM = ?";

    try (
        Connection conn = DBManager.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)
    )
    {
        ps.setString(1, matrim);

        ResultSet rs = ps.executeQuery();

        if(rs.next())
        {
            jLabel7.setText(rs.getString("MATRIM"));
            System.out.println(rs.getString("MATRIM"));
            jLabel8.setText(rs.getString("NOMX"));
            jLabel9.setText(rs.getString("PRENX"));
            jLabel11.setText(rs.getString("group_name"));
        }
    }
    catch(Exception ex)
    {
        ex.printStackTrace();
    }
    
}
private void loadAgentEvents(String matrim)
{
    String query =  "SELECT event_date AS Date, event_type AS Type, value AS Value, CASE justified WHEN 1 THEN 'Oui' ELSE 'Non' END AS Justified FROM EventLog WHERE agent_id = '" + matrim + "'  AND deleted = 0 ORDER BY event_date DESC";

    try (Connection conn = DBManager.getConnection();
         Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(query)) {

        DefaultTableModel model = new DefaultTableModel();

        // Fixed column order (as you requested)
        model.addColumn("Date");       // col 0
        model.addColumn("Type");       // col 1
        model.addColumn("Value");      // col 2
        model.addColumn("Justified");  // col 3

        while (rs.next()) {
            Object[] row = new Object[4];

            row[0] = rs.getObject("Date");
            row[1] = rs.getObject("Type");
            row[2] = rs.getObject("Value");
            row[3] = rs.getObject("Justified");

            model.addRow(row);
        }

        jTable1.setModel(model);  // Optional UI cleanup (keeps your layout intact)
        jTable1.setRowHeight(18);
        jTable1.getTableHeader().setReorderingAllowed(false);

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this,
                "Error loading events: " + e.getMessage(),
                "DB Error",
                JOptionPane.ERROR_MESSAGE);
    } catch (Exception ex) {
        Logger.getLogger(PersUniteFrame.class.getName()).log(Level.SEVERE, null, ex);
    }
}
/*private void loadAgentEvents(String matrim)
{
    String query =  "SELECT event_date AS Date, event_type AS Type, value AS Value, CASE justified WHEN 1 THEN 'Oui' ELSE 'Non' END AS Justified FROM EventLog WHERE agent_id = '" + matrim + "'  AND deleted = 0 ORDER BY event_date DESC";

    try (Connection conn = DBManager.getConnection();
         Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(query)) {

        DefaultTableModel model = new DefaultTableModel();

        // Fixed column order (as you requested)
        model.addColumn("Date");       // col 0
        model.addColumn("Type");       // col 1
        model.addColumn("Value");      // col 2
        model.addColumn("Justified");  // col 3

        while (rs.next()) {
            Object[] row = new Object[4];

            row[0] = rs.getObject("Date");
            row[1] = rs.getObject("Type");
            row[2] = rs.getObject("Value");
            row[3] = rs.getObject("Justified");

            model.addRow(row);
        }

        jTable1.setModel(model);  // Optional UI cleanup (keeps your layout intact)
        jTable1.setRowHeight(18);
        jTable1.getTableHeader().setReorderingAllowed(false);

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this,
                "Error loading events: " + e.getMessage(),
                "DB Error",
                JOptionPane.ERROR_MESSAGE);
    } catch (Exception ex) {
        Logger.getLogger(PersUniteFrame.class.getName()).log(Level.SEVERE, null, ex);
    }
}*/
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        Agent = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        AgentTable = new javax.swing.JPanel();
        AdminLogin = new javax.swing.JDialog();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jPasswordField1 = new javax.swing.JPasswordField();
        jLabel3 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        Configuration = new javax.swing.JDialog();
        Agentdetails = new javax.swing.JPanel();
        AgentTable1 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jDateChooser1 = new com.toedter.calendar.JDateChooser();
        jDateChooser2 = new com.toedter.calendar.JDateChooser();
        jComboBox2 = new javax.swing.JComboBox<>();
        jButton6 = new javax.swing.JButton();
        jButton8 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton9 = new javax.swing.JButton();
        jButton10 = new javax.swing.JButton();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        jTextField4 = new javax.swing.JTextField();
        jTextField5 = new javax.swing.JTextField();
        jTextField6 = new javax.swing.JTextField();
        jButton13 = new javax.swing.JButton();
        jComboBox4 = new javax.swing.JComboBox<>();
        jLabel23 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jComboBox5 = new javax.swing.JComboBox<>();
        jLabel25 = new javax.swing.JLabel();
        jComboBox6 = new javax.swing.JComboBox<>();
        jPanel6 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jButton7 = new javax.swing.JButton();
        PrintPointage = new javax.swing.JDialog();
        jPanel3 = new javax.swing.JPanel();
        jButton11 = new javax.swing.JButton();
        jButton12 = new javax.swing.JButton();
        jLabel17 = new javax.swing.JLabel();
        jComboBox3 = new javax.swing.JComboBox<>();
        jSpinner1 = new javax.swing.JSpinner();
        jLabel18 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenuItem2 = new javax.swing.JMenuItem();
        jMenu2 = new javax.swing.JMenu();
        paramétrages = new javax.swing.JMenu();
        jMenuItem1 = new javax.swing.JMenuItem();
        jMenu3 = new javax.swing.JMenu();
        jMenuItem3 = new javax.swing.JMenuItem();
        jMenuItem4 = new javax.swing.JMenuItem();

        jButton3.setText("Evenement");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jButton4.setText("Paramétrage");

        jButton5.setText("Activé/Désactivé");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 302, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 593, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton4, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout AgentTableLayout = new javax.swing.GroupLayout(AgentTable);
        AgentTable.setLayout(AgentTableLayout);
        AgentTableLayout.setHorizontalGroup(
            AgentTableLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 742, Short.MAX_VALUE)
        );
        AgentTableLayout.setVerticalGroup(
            AgentTableLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout AgentLayout = new javax.swing.GroupLayout(Agent);
        Agent.setLayout(AgentLayout);
        AgentLayout.setHorizontalGroup(
            AgentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, AgentLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(AgentTable, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        AgentLayout.setVerticalGroup(
            AgentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AgentLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(AgentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(AgentTable, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        jLabel1.setText("Nom d'utilisateur");

        jLabel2.setText("Mot de passe");

        jLabel3.setBackground(new java.awt.Color(204, 255, 204));
        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Gestion Personnel Unité");

        jButton1.setText("Log In");

        jButton2.setText("Annuler");

        javax.swing.GroupLayout AdminLoginLayout = new javax.swing.GroupLayout(AdminLogin.getContentPane());
        AdminLogin.getContentPane().setLayout(AdminLoginLayout);
        AdminLoginLayout.setHorizontalGroup(
            AdminLoginLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(AdminLoginLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(AdminLoginLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(AdminLoginLayout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 315, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(AdminLoginLayout.createSequentialGroup()
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(AdminLoginLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jPasswordField1, javax.swing.GroupLayout.PREFERRED_SIZE, 315, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(AdminLoginLayout.createSequentialGroup()
                                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                .addContainerGap(38, Short.MAX_VALUE))
        );
        AdminLoginLayout.setVerticalGroup(
            AdminLoginLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AdminLoginLayout.createSequentialGroup()
                .addGap(56, 56, 56)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(AdminLoginLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(AdminLoginLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPasswordField1, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(37, 37, 37)
                .addGroup(AdminLoginLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(25, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout ConfigurationLayout = new javax.swing.GroupLayout(Configuration.getContentPane());
        Configuration.getContentPane().setLayout(ConfigurationLayout);
        ConfigurationLayout.setHorizontalGroup(
            ConfigurationLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        ConfigurationLayout.setVerticalGroup(
            ConfigurationLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        jLabel12.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        jLabel12.setText("Type d'evenement");

        jComboBox1.setFont(new java.awt.Font("Arial Black", 0, 14)); // NOI18N
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Retard", "Sortie Anticipé", "Heure Supplémentaire", "Déplacement", "Congé", "Absence" }));

        jLabel13.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        jLabel13.setText("Valeur");

        jLabel14.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        jLabel14.setText("Date de debut");

        jLabel15.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        jLabel15.setText("Justification");

        jLabel16.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        jLabel16.setText("Date de Fin");

        jTextField2.setFont(new java.awt.Font("Arial Black", 0, 14)); // NOI18N

        jDateChooser1.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N

        jDateChooser2.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N

        jComboBox2.setFont(new java.awt.Font("Arial Black", 0, 14)); // NOI18N
        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "0-Non", "1-Oui" }));

        jButton6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton6.setText("Enrigistré");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });

        jButton8.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton8.setText("Anuler");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Date", "Type", "Valeur", "Justifié"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        jButton9.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton9.setText("Noté L'agent");
        jButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton9ActionPerformed(evt);
            }
        });

        jButton10.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton10.setText("Supprimer");
        jButton10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton10ActionPerformed(evt);
            }
        });

        jLabel19.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        jLabel19.setText("Qualité de Travail et soins apportés au matériel");

        jLabel20.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        jLabel20.setText("Respect des consignes ");

        jLabel21.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        jLabel21.setText("Assiduité");

        jLabel22.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        jLabel22.setText("Volume de Travail");

        jButton13.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton13.setText("Modifié");
        jButton13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton13ActionPerformed(evt);
            }
        });

        jComboBox4.setFont(new java.awt.Font("Arial Black", 0, 14)); // NOI18N
        jComboBox4.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12" }));

        jLabel23.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        jLabel23.setText("Mois");

        jLabel24.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        jLabel24.setText("Année");

        jComboBox5.setFont(new java.awt.Font("Arial Black", 0, 14)); // NOI18N
        jComboBox5.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "2026", "2027", "2028", "2029", "2030", "2031", "2032", "2033", "2034", "2035", "2036", "2037", "2038", "2039", "2040", "2041", "2042", "2043", "2044", "2045", "2046", "2047", "2048", "2049", "2050" }));

        jLabel25.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N
        jLabel25.setText("Taux %");

        jComboBox6.setFont(new java.awt.Font("Arial Black", 0, 14)); // NOI18N
        jComboBox6.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "50", "65", "100" }));

        javax.swing.GroupLayout AgentTable1Layout = new javax.swing.GroupLayout(AgentTable1);
        AgentTable1.setLayout(AgentTable1Layout);
        AgentTable1Layout.setHorizontalGroup(
            AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AgentTable1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(AgentTable1Layout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel19)
                            .addComponent(jLabel20)
                            .addComponent(jLabel22)
                            .addComponent(jLabel21))
                        .addGap(18, 18, 18)
                        .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(AgentTable1Layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addComponent(jButton9, javax.swing.GroupLayout.PREFERRED_SIZE, 158, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(AgentTable1Layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel24)
                                    .addComponent(jLabel23))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jComboBox4, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jComboBox5, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                    .addComponent(jScrollPane1)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, AgentTable1Layout.createSequentialGroup()
                        .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(AgentTable1Layout.createSequentialGroup()
                                .addComponent(jLabel12)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jComboBox1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(AgentTable1Layout.createSequentialGroup()
                                .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(30, 30, 30)
                                .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jDateChooser1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jComboBox2, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, AgentTable1Layout.createSequentialGroup()
                                        .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jLabel25, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jComboBox6, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(jDateChooser2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                        .addGap(34, 34, 34)
                        .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton8, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton10, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton13, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(17, 17, 17))
        );
        AgentTable1Layout.setVerticalGroup(
            AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AgentTable1Layout.createSequentialGroup()
                .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(AgentTable1Layout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, AgentTable1Layout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton8, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel25, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jComboBox6, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jButton10, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jDateChooser1, javax.swing.GroupLayout.DEFAULT_SIZE, 33, Short.MAX_VALUE)
                        .addComponent(jLabel14, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jButton13, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel16, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jDateChooser2, javax.swing.GroupLayout.DEFAULT_SIZE, 33, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(54, 54, 54)
                .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel19)
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox4, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel23))
                .addGap(5, 5, 5)
                .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel20)
                    .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel24)
                    .addComponent(jComboBox5, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel21))
                .addGap(4, 4, 4)
                .addGroup(AgentTable1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel22)
                    .addComponent(jButton9, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        jPanel6.setBackground(new java.awt.Color(255, 255, 204));
        jPanel6.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(255, 255, 255), 2, true));

        jLabel4.setFont(new java.awt.Font("Arial Black", 3, 14)); // NOI18N
        jLabel4.setText("Matricule");

        jLabel5.setFont(new java.awt.Font("Arial Black", 3, 14)); // NOI18N
        jLabel5.setText("Nom");

        jLabel6.setFont(new java.awt.Font("Arial Black", 3, 14)); // NOI18N
        jLabel6.setText("Prenom");

        jLabel7.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N

        jLabel8.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N

        jLabel9.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N

        jLabel10.setFont(new java.awt.Font("Arial Black", 3, 14)); // NOI18N
        jLabel10.setText("Groupe");

        jLabel11.setFont(new java.awt.Font("Arial Black", 1, 14)); // NOI18N

        jButton7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton7.setText("Retour au menu Agent");
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel4)
                            .addComponent(jLabel5)
                            .addComponent(jLabel6))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel6Layout.createSequentialGroup()
                                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE))))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addComponent(jLabel10)
                        .addGap(36, 36, 36)
                        .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(135, 135, 135)
                .addComponent(jButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel4)
                            .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel5)
                            .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(jButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6)
                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel10)
                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout AgentdetailsLayout = new javax.swing.GroupLayout(Agentdetails);
        Agentdetails.setLayout(AgentdetailsLayout);
        AgentdetailsLayout.setHorizontalGroup(
            AgentdetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, AgentdetailsLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(AgentdetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(AgentTable1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(109, Short.MAX_VALUE))
        );
        AgentdetailsLayout.setVerticalGroup(
            AgentdetailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AgentdetailsLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(AgentTable1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        PrintPointage.setMinimumSize(new java.awt.Dimension(785, 586));

        jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Imprimer le pointage pour :", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Arial Black", 1, 14))); // NOI18N

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 521, Short.MAX_VALUE)
        );

        jButton11.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton11.setText("Imprimer");

        jButton12.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton12.setText("Retour");

        jLabel17.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel17.setText("Mois");

        jComboBox3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jComboBox3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12" }));

        jSpinner1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jSpinner1.setModel(new javax.swing.SpinnerListModel(new String[] {"2026", "2027", "2028", "2029", "2030", "2031", "2032", "2033", "2034", "2035", "2036", "2037", "2038", "2039", "2040", "2041", "2042", "2043", "2044", "2045", "2046", "2047", "2048", "2049", "2050"}));

        jLabel18.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel18.setText("Année");

        javax.swing.GroupLayout PrintPointageLayout = new javax.swing.GroupLayout(PrintPointage.getContentPane());
        PrintPointage.getContentPane().setLayout(PrintPointageLayout);
        PrintPointageLayout.setHorizontalGroup(
            PrintPointageLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PrintPointageLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(PrintPointageLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(PrintPointageLayout.createSequentialGroup()
                        .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jSpinner1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 204, Short.MAX_VALUE)
                        .addComponent(jButton11, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton12, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        PrintPointageLayout.setVerticalGroup(
            PrintPointageLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PrintPointageLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(PrintPointageLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton12, javax.swing.GroupLayout.DEFAULT_SIZE, 33, Short.MAX_VALUE)
                    .addComponent(jButton11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel17)
                    .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jSpinner1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel18))
                .addContainerGap())
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1000, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 771, Short.MAX_VALUE)
        );

        jMenu1.setText("Import");

        jMenuItem2.setText("Importation des données de travails");
        jMenuItem2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem2ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem2);

        jMenuBar1.add(jMenu1);

        jMenu2.setText("Export");
        jMenuBar1.add(jMenu2);

        paramétrages.setText("Paramétrages");

        jMenuItem1.setText("paramétrage d'unité");
        jMenuItem1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem1ActionPerformed(evt);
            }
        });
        paramétrages.add(jMenuItem1);

        jMenuBar1.add(paramétrages);

        jMenu3.setText("Gestion Personnel");

        jMenuItem3.setText("Gestion Personnel");
        jMenuItem3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem3ActionPerformed(evt);
            }
        });
        jMenu3.add(jMenuItem3);

        jMenuItem4.setText("Impression du pointage");
        jMenuItem4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem4ActionPerformed(evt);
            }
        });
        jMenu3.add(jMenuItem4);

        jMenuBar1.add(jMenu3);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
private void importJsonToTable(
        Connection conn,
        File jsonFile,
        String tableName,
        String primaryKey
) throws Exception {

    if (!jsonFile.exists()) {

        System.out.println(
                "Fichier absent : "
                + jsonFile.getName()
        );

        return;
    }

    String json =
            new String(
                    java.nio.file.Files.readAllBytes(
                            jsonFile.toPath()
                    ),
                    java.nio.charset.StandardCharsets.UTF_8
            );

    org.json.JSONArray array =
            new org.json.JSONArray(json);

    for (int i = 0; i < array.length(); i++) {

        org.json.JSONObject obj =
                array.getJSONObject(i);

        java.util.Iterator<String> keys =
                obj.keys();

        java.util.List<String> columns =
                new java.util.ArrayList<>();

        java.util.List<Object> values =
                new java.util.ArrayList<>();

        while (keys.hasNext()) {

            String key = keys.next();

            columns.add(key);

            values.add(obj.get(key));
        }

        StringBuilder sql =
                new StringBuilder();

        sql.append("INSERT OR REPLACE INTO ")
                .append(tableName)
                .append(" (");

        for (int j = 0; j < columns.size(); j++) {

            sql.append(columns.get(j));

            if (j < columns.size() - 1) {
                sql.append(",");
            }
        }

        sql.append(") VALUES (");

        for (int j = 0; j < columns.size(); j++) {

            sql.append("?");

            if (j < columns.size() - 1) {
                sql.append(",");
            }
        }

        sql.append(")");

        PreparedStatement ps =
                conn.prepareStatement(sql.toString());

        for (int j = 0; j < values.size(); j++) {

            Object value = values.get(j);

            if (value.equals(org.json.JSONObject.NULL)) {

                ps.setObject(j + 1, null);

            } else {

                ps.setObject(j + 1, value);
            }
        }

        ps.executeUpdate();

        ps.close();
    }

    System.out.println(
            "IMPORT OK : "
            + tableName
    );
}
private void unzip(
        File zipFile,
        File destDir
) throws Exception {

    byte[] buffer = new byte[1024];

    java.util.zip.ZipInputStream zis =
            new java.util.zip.ZipInputStream(
                    new FileInputStream(zipFile)
            );

    java.util.zip.ZipEntry zipEntry =
            zis.getNextEntry();

    while (zipEntry != null) {

        File newFile =
                new File(destDir, zipEntry.getName());

        if (zipEntry.isDirectory()) {

            newFile.mkdirs();

        } else {

            new File(
                    newFile.getParent()
            ).mkdirs();

            FileOutputStream fos =
                    new FileOutputStream(newFile);

            int len;

            while ((len = zis.read(buffer)) > 0) {

                fos.write(buffer, 0, len);
            }

            fos.close();
        }

        zipEntry = zis.getNextEntry();
    }

    zis.closeEntry();

    zis.close();
}
private void deleteDirectory(File dir) {

    if (dir == null || !dir.exists()) {
        return;
    }

    File[] files = dir.listFiles();

    if (files != null) {

        for (File file : files) {

            if (file.isDirectory()) {

                deleteDirectory(file);

            } else {

                file.delete();
            }
        }
    }

    dir.delete();
}
    private void jMenuItem1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem1ActionPerformed
        // TODO add your handling code here:
           

    ParametrageUniteDialog dialog =
        new ParametrageUniteDialog(this, true);

    dialog.setVisible(true);
    }//GEN-LAST:event_jMenuItem1ActionPerformed

    private void jMenuItem2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem2ActionPerformed
        // TODO add your handling code here:
            JDialog progressDialog =
            new JDialog(this, "Import Synchronisation", true);

    progressDialog.setSize(450, 140);

    progressDialog.setLocationRelativeTo(this);

    progressDialog.setLayout(new java.awt.BorderLayout());

    JLabel lbl =
            new JLabel("Préparation import...", JLabel.CENTER);

    JProgressBar progressBar =
            new JProgressBar(0, 100);

    progressBar.setStringPainted(true);

    progressDialog.add(lbl, java.awt.BorderLayout.NORTH);

    progressDialog.add(progressBar, java.awt.BorderLayout.CENTER);

    SwingWorker<Void, Integer> worker =
            new SwingWorker<Void, Integer>() {

        @Override
        protected Void doInBackground() throws Exception {

            JFileChooser chooser = new JFileChooser();

            chooser.setDialogTitle(
                    "Choisir fichier ZIP de synchronisation"
            );

            int result = chooser.showOpenDialog(null);

            if (result != JFileChooser.APPROVE_OPTION) {
                return null;
            }

            File zipFile = chooser.getSelectedFile();

            File tempDir =
                    new File(
                            System.getProperty("java.io.tmpdir"),
                            "sync_import_" + System.currentTimeMillis()
                    );

            tempDir.mkdirs();

            Connection conn = null;

            try {

                publish(5);

                // =====================================================
                // UNZIP
                // =====================================================

                unzip(zipFile, tempDir);

                publish(15);

                // =====================================================
                // FIND REAL EXPORT DIRECTORY
                // =====================================================

                File importDir = tempDir;

                File[] files = tempDir.listFiles();

                if (files != null && files.length == 1
                        && files[0].isDirectory()) {

                    importDir = files[0];
                }

                System.out.println(
                        "IMPORT DIRECTORY = "
                        + importDir.getAbsolutePath()
                );

                publish(20);

                // =====================================================
                // DATABASE
                // =====================================================

                Class.forName("org.sqlite.JDBC");

                conn = DBManager.getConnection();

                System.out.println(
                        "IMPORT DB = "
                        + conn.getMetaData().getURL()
                );

                conn.setAutoCommit(false);

                // =====================================================
                // IMPORT AGENT
                // =====================================================

                importJsonToTable(
                        conn,
                        new File(importDir, "agent.json"),
                        "agent",
                        "MATRIM"
                );

                publish(35);

                // =====================================================
                // IMPORT WORKGROUP
                // =====================================================

                importJsonToTable(
                        conn,
                        new File(importDir, "workgroup.json"),
                        "WorkGroup",
                        "id"
                );

                publish(50);

                // =====================================================
                // IMPORT ASSIGNMENT
                // =====================================================

                importJsonToTable(
                        conn,
                        new File(importDir, "employeeassignment.json"),
                        "EmployeeAssignment",
                        "id"
                );

                publish(65);

                // =====================================================
                // IMPORT EVENTLOG
                // =====================================================

                importJsonToTable(
                        conn,
                        new File(importDir, "eventlog.json"),
                        "EventLog",
                        "id"
                );

                publish(80);

                // =====================================================
                // IMPORT JUSTIFICATION
                // =====================================================

                importJsonToTable(
                        conn,
                        new File(importDir, "justification.json"),
                        "justification",
                        "id"
                );

                publish(95);
                // =====================================================
// VALIDATION UTILISATEUR / UNITE
// =====================================================

String userSql =
    "SELECT username, matrim " +
    "FROM users " +
    "WHERE role='UNIT_USER' " +
    "AND actif=1 " +
    "AND deleted=0 " +
    "LIMIT 1";

PreparedStatement userPs =
    conn.prepareStatement(userSql);

ResultSet userRs =
    userPs.executeQuery();

if (!userRs.next()) {

    throw new Exception(
        "Aucun utilisateur unité trouvé"
    );
}

String matrim =
    userRs.getString("matrim");

String username =
    userRs.getString("username");

System.out.println(
    "VALIDATION USER = "
    + username
    + " / "
    + matrim
);

// =====================================================
// GET UNIT CONFIG
// =====================================================

String unitId = null;

PreparedStatement cfgPs =
    conn.prepareStatement(
        "SELECT value " +
        "FROM AppConfig " +
        "WHERE key='UNIT_ID'"
    );

ResultSet cfgRs =
    cfgPs.executeQuery();

if (cfgRs.next()) {

    unitId = cfgRs.getString("value");
}

if (unitId == null) {

    throw new Exception(
        "UNIT_ID introuvable dans AppConfig"
    );
}

// =====================================================
// GET UNIT STRUCT_ID
// =====================================================

PreparedStatement unitePs =
    conn.prepareStatement(
        "SELECT struct_id " +
        "FROM unite " +
        "WHERE id=?"
    );

unitePs.setString(1, unitId);

ResultSet uniteRs =
    unitePs.executeQuery();

if (!uniteRs.next()) {

    throw new Exception(
        "Unité introuvable"
    );
}

String structId =
    uniteRs.getString("struct_id");

// =====================================================
// VERIFY AGENT
// =====================================================

PreparedStatement agentPs =
    conn.prepareStatement(
        "SELECT AFFECX, NOMX, PRENX " +
        "FROM agent " +
        "WHERE MATRIM=?"
    );

agentPs.setString(1, matrim);

ResultSet agentRs =
    agentPs.executeQuery();

if (!agentRs.next()) {

    throw new Exception(
        "Le matricule utilisateur n'existe pas dans agent"
    );
}

String affecx =
    agentRs.getString("AFFECX");

String nom =
    agentRs.getString("NOMX");

String prenom =
    agentRs.getString("PRENX");

System.out.println(
    "AGENT FOUND = "
    + nom + " " + prenom
);

System.out.println(
    "AFFECX = " + affecx
    + " / STRUCT_ID = " + structId
);

// =====================================================
// VALIDATION FINALE
// =====================================================

if (!structId.equals(affecx)) {

    throw new Exception(
        "Utilisateur non lié à cette unité"
    );
}

// =====================================================
// SAVE USER NAME
// =====================================================

PreparedStatement updateUser =
    conn.prepareStatement(
        "UPDATE users " +
        "SET full_name=? " +
        "WHERE username=?"
    );

updateUser.setString(
    1,
    nom + " " + prenom
);

updateUser.setString(
    2,
    username
);

updateUser.executeUpdate();

System.out.println(
    "VALIDATION OK"
);      
                // =====================================================
                // COMMIT
                // =====================================================

                conn.commit();

                publish(100);

            } catch (Exception ex) {

                if (conn != null) {
                    conn.rollback();
                }

                throw ex;

            } finally {

                if (conn != null) {
                    conn.close();
                }

                deleteDirectory(tempDir);
            }

            return null;
        }

        @Override
        protected void process(
                java.util.List<Integer> chunks
        ) {

            int value =
                    chunks.get(chunks.size() - 1);

            progressBar.setValue(value);

            lbl.setText(
                    "Importation : " + value + "%"
            );
        }

        @Override
        protected void done() {

            progressDialog.dispose();

            try {

                get();

                JOptionPane.showMessageDialog(
                        null,
                        "Import terminé avec succès",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } catch (Exception ex) {

                ex.printStackTrace();

                JTextArea area =
                        new JTextArea();

                area.setText(ex.toString());

                JScrollPane pane =
                        new JScrollPane(area);

                pane.setPreferredSize(
                        new java.awt.Dimension(500, 200)
                );

                JOptionPane.showMessageDialog(
                        null,
                        pane,
                        "Erreur Import",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    };

    worker.execute();

    progressDialog.setVisible(true);
    }//GEN-LAST:event_jMenuItem2ActionPerformed

    private void jMenuItem3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem3ActionPerformed
        // TODO add your handling code here:
        jPanel1.removeAll();
        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(Agent, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(Agent, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel1.updateUI();
        jPanel1.revalidate();
        jPanel1.repaint();
        
 
    }//GEN-LAST:event_jMenuItem3ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
        jPanel1.removeAll();
        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(Agentdetails, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(Agentdetails, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel1.updateUI();
        jPanel1.revalidate();
        jPanel1.repaint();
        String matrim = AgentTableManager.SELECTED_MATRIM;
        loadAgentInfo(matrim);
        loadAgentEvents(matrim);
        
   
    
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        // TODO add your handling code here:
 String ag_id = jLabel7.getText();

try
{
    // ============================================
    // VALIDATION
    // ============================================

    String agentId = jLabel7.getText().trim();

    if(agentId.isEmpty() || agentId.equals("---"))
    {
        JOptionPane.showMessageDialog(
                this,
                "Aucun agent sélectionné !");
        return;
    }

    if(jComboBox1.getSelectedItem() == null)
    {
        JOptionPane.showMessageDialog(
                this,
                "Sélectionnez un type d'évènement !");
        return;
    }

    if(jDateChooser1.getDate() == null)
    {
        JOptionPane.showMessageDialog(
                this,
                "Sélectionnez la date début !");
        return;
    }

    if(jDateChooser2.getDate() == null)
    {
        JOptionPane.showMessageDialog(
                this,
                "Sélectionnez la date fin !");
        return;
    }

    // ============================================
    // DATA
    // ============================================

    String eventType =
            jComboBox1.getSelectedItem().toString();

    String value =
            jTextField2.getText().trim();

    java.sql.Date eventDate =
            new java.sql.Date(
                    jDateChooser1.getDate().getTime());

    java.sql.Date eventEndDate =
            new java.sql.Date(
                    jDateChooser2.getDate().getTime());

    // ============================================
    // HS RATE
    // ============================================

    Integer hsRate = null;

    if(eventType.equals("Heure Supplémentaire"))
    {
        if(jComboBox6.getSelectedItem() == null
                || jComboBox6.getSelectedItem().toString().trim().isEmpty())
        {
            JOptionPane.showMessageDialog(
                    this,
                    "Sélectionnez le taux des heures supplémentaires !");
            return;
        }

        hsRate = Integer.parseInt(
                jComboBox6.getSelectedItem().toString().trim());
    }

    // ============================================
    // JUSTIFIED
    // ============================================

    int justified = 0;

    String justification =
            jComboBox2.getSelectedItem().toString();

    if(justification.startsWith("1"))
    {
        justified = 1;
    }

    // ============================================
    // DATE CHECK
    // ============================================

    if(eventEndDate.before(eventDate))
    {
        JOptionPane.showMessageDialog(
                this,
                "La date fin doit être supérieure ou égale à la date début !");
        return;
    }

    // ============================================
    // INSERT
    // ============================================

    String sql =
            "INSERT INTO EventLog (" +
            "agent_id," +
            "event_type," +
            "event_date," +
            "event_end_date," +
            "value," +
            "justified," +
            "hs_rate," +
            "source," +
            "synced," +
            "uuid," +
            "version," +
            "deleted" +
            ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";

    try(Connection conn =
                DBManager.getConnection();
        PreparedStatement ps =
                conn.prepareStatement(sql))
    {
        ps.setString(1, agentId);

        ps.setString(2, eventType);

        ps.setDate(3, eventDate);

        ps.setDate(4, eventEndDate);

        ps.setString(5, value);

        ps.setInt(6, justified);

        if(hsRate == null)
        {
            ps.setNull(7, java.sql.Types.INTEGER);
        }
        else
        {
            ps.setInt(7, hsRate);
        }

        ps.setString(8, "LOCAL");

        ps.setInt(9, 0);

        ps.setString(
                10,
                java.util.UUID.randomUUID().toString()
        );

        ps.setInt(11, 0);

        ps.setInt(12, 0);

        ps.executeUpdate();
    }

    // ============================================
    // SUCCESS
    // ============================================

    JOptionPane.showMessageDialog(
            this,
            "Evènement enregistré avec succès.");

    jTextField2.setText("");

    loadAgentEvents(ag_id);
}
catch(Exception ex)
{
    ex.printStackTrace();

    JOptionPane.showMessageDialog(
            this,
            ex.getMessage()
    );
}
        loadAgentEvents(ag_id);
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
        // TODO add your handling code here:
         jPanel1.removeAll();
        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(Agent, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(Agent, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel1.updateUI();
        jPanel1.revalidate();
        jPanel1.repaint();
    }//GEN-LAST:event_jButton7ActionPerformed

    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton9ActionPerformed
        // TODO add your handling code here:
        try
{
    //====================================================
    // AGENT
    //====================================================

    String matrim = jLabel7.getText().trim();

    if(matrim.isEmpty())
    {
        JOptionPane.showMessageDialog(
                this,
                "Aucun agent sélectionné !");
        return;
    }

    //====================================================
    // MONTH / YEAR
    //====================================================

    int mois =
            Integer.parseInt(
                    jComboBox4.getSelectedItem().toString()
            );

    int annee =
            Integer.parseInt(
                    jComboBox5.getSelectedItem().toString()
            );

    //====================================================
    // NOTES
    //====================================================

    double qualite;
    double respect;
    double assiduite;
    double volume;

    try
    {
        qualite =
                Double.parseDouble(
                        jTextField3.getText().trim());

        respect =
                Double.parseDouble(
                        jTextField4.getText().trim());

        assiduite =
                Double.parseDouble(
                        jTextField5.getText().trim());

        volume =
                Double.parseDouble(
                        jTextField6.getText().trim());
    }
    catch(NumberFormatException ex)
    {
        JOptionPane.showMessageDialog(
                this,
                "Les notes doivent être numériques !");
        return;
    }

    //====================================================
    // VALIDATION 0 -> 5
    //====================================================

    if(qualite < 0 || qualite > 5)
    {
        JOptionPane.showMessageDialog(
                this,
                "Qualité de Travail doit être entre 0 et 5");
        return;
    }

    if(respect < 0 || respect > 5)
    {
        JOptionPane.showMessageDialog(
                this,
                "Respect des consignes doit être entre 0 et 5");
        return;
    }

    if(assiduite < 0 || assiduite > 5)
    {
        JOptionPane.showMessageDialog(
                this,
                "Assiduité doit être entre 0 et 5");
        return;
    }

    if(volume < 0 || volume > 5)
    {
        JOptionPane.showMessageDialog(
                this,
                "Volume de Travail doit être entre 0 et 5");
        return;
    }

    //====================================================
    // TOTAL
    //====================================================

    double total =
            qualite
            + respect
            + assiduite
            + volume;

    if(total > 20)
    {
        JOptionPane.showMessageDialog(
                this,
                "La note totale ne peut dépasser 20");
        return;
    }

    //====================================================
    // DATABASE
    //====================================================

    try(Connection conn =
                DBManager.getConnection())
    {
        //================================================
        // CHECK IF ALREADY EXISTS
        //================================================

        String checkSql =
                "SELECT COUNT(*) " +
                "FROM Note_Agent " +
                "WHERE agent_matrim=? " +
                "AND mois=? " +
                "AND annee=?";

        PreparedStatement checkPs =
                conn.prepareStatement(checkSql);

        checkPs.setString(1, matrim);
        checkPs.setInt(2, mois);
        checkPs.setInt(3, annee);

        ResultSet rs =
                checkPs.executeQuery();

        if(rs.next() && rs.getInt(1) > 0)
        {
            JOptionPane.showMessageDialog(
                    this,
                    "Cet agent a déjà été noté pour cette période.");
            return;
        }

        //================================================
        // INSERT
        //================================================

        String insertSql =
                "INSERT INTO Note_Agent (" +
                "agent_matrim," +
                "annee," +
                "mois," +
                "note_qualite_travail," +
                "note_respect_consignes," +
                "note_assiduite," +
                "note_volume_travail," +
                "note_totale" +
                ") VALUES (?,?,?,?,?,?,?,?)";

        PreparedStatement ps =
                conn.prepareStatement(insertSql);

        ps.setString(1, matrim);
        ps.setInt(2, annee);
        ps.setInt(3, mois);

        ps.setDouble(4, qualite);
        ps.setDouble(5, respect);
        ps.setDouble(6, assiduite);
        ps.setDouble(7, volume);

        ps.setDouble(8, total);

        ps.executeUpdate();

        JOptionPane.showMessageDialog(
                this,
                "Notation enregistrée avec succès.\n"
                + "Total = "
                + total
                + " / 20");

        //================================================
        // RESET
        //================================================

        jTextField3.setText("");
        jTextField4.setText("");
        jTextField5.setText("");
        jTextField6.setText("");
    }

}
catch(Exception ex)
{
    ex.printStackTrace();

    JOptionPane.showMessageDialog(
            this,
            ex.getMessage()
    );
}
    }//GEN-LAST:event_jButton9ActionPerformed

    private void jButton10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton10ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton10ActionPerformed

    private void jMenuItem4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem4ActionPerformed
        // TODO add your handling code here:
   jPanel3.setLayout(new java.awt.BorderLayout());
jPanel3.removeAll(); // Clear any previous tables to avoid stacking/overlapping

// 2. Define custom Headers as requested
String[] columnHeaders = {"MATRICULE", "NOM", "PRENOM", "Imprimé"};

// 3. Create a strict, type-safe table model
DefaultTableModel model = new DefaultTableModel(columnHeaders, 0) {
    @Override
    public Class<?> getColumnClass(int columnIndex) {
        // Tells Swing that column index 3 contains Checkboxes (Booleans)
        if (columnIndex == 3) {
            return Boolean.class;
        }
        return String.class;
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        // Only allow editing on the Checkbox ("Imprimé") column
        return column == 3;
    }
};

// 4. Create and configure the dynamic JTable
JTable selectionTable = new JTable(model);
selectionTable.setRowHeight(24); // Gives beautiful typography breathing room
selectionTable.getTableHeader().setReorderingAllowed(false);
selectionTable.setShowGrid(false);
selectionTable.setIntercellSpacing(new java.awt.Dimension(0, 0));

// 5. Apply your custom ModernTableRenderer
ModernTableRenderer customRenderer = new ModernTableRenderer();
for (int i = 0; i < 3; i++) {
    selectionTable.getColumnModel().getColumn(i).setCellRenderer(customRenderer);
}

// 6. Fetch data and populate the table model using column indices
//String query = "SELECT * FROM agent ORDER BY NOMX, PRENX";
String query =
    "SELECT " +
    "MATRIM, " +
    "NOMX, " +
    "PRENX " +
    "FROM agent " +
    "WHERE AFFECX = ? " +
    "ORDER BY NOMX, PRENX";

try (
    java.sql.Connection conn = DBManager.getConnection();
    java.sql.PreparedStatement ps = conn.prepareStatement(query)
) {

    ps.setString(1, String.valueOf(UserSession.affecx));

    try (java.sql.ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {

            Object[] rowData = new Object[4];

            System.out.println(
                "MATRIM=[" + rs.getString("MATRIM") + "] " +
                "NOMX=[" + rs.getString("NOMX") + "] " +
                "PRENX=[" + rs.getString("PRENX") + "]"
            );

            // 1. Fetch Matricule (MATRIM)
            String matrValue = null;

            try {
                matrValue = rs.getString(1);
            } catch (Exception e) {
                try {
                    matrValue = rs.getString("MATRIM");
                } catch (Exception ex) {
                }
            }

            rowData[0] =
                (matrValue != null)
                ? matrValue.trim()
                : "[N/A]";

            // 2. Fetch Nom (NOMX)
            String nomValue = null;

            try {
                nomValue = rs.getString(2);
            } catch (Exception e) {
                try {
                    nomValue = rs.getString("NOMX");
                } catch (Exception ex) {
                    try {
                        nomValue = rs.getString("NOM");
                    } catch (Exception ex2) {
                    }
                }
            }

            if (nomValue == null || nomValue.trim().isEmpty()) {
                nomValue = "[NOM VIDE EN BD]";
            }

            rowData[1] = nomValue.trim();

            // 3. Fetch Prenom (PRENX)
            String prenomValue = null;

            try {
                prenomValue = rs.getString(3);
            } catch (Exception e) {
                try {
                    prenomValue = rs.getString("PRENX");
                } catch (Exception ex) {
                    try {
                        prenomValue = rs.getString("PRENOM");
                    } catch (Exception ex2) {
                    }
                }
            }

            if (prenomValue == null || prenomValue.trim().isEmpty()) {
                prenomValue = "[PRENOM VIDE EN BD]";
            }

            rowData[2] = prenomValue.trim();

            // 4. Default Checkbox status
            rowData[3] = Boolean.FALSE;

            model.addRow(rowData);
        }
    }

} catch (Exception e) {

    e.printStackTrace();

    javax.swing.JOptionPane.showMessageDialog(
        this,
        "Erreur lors du chargement des agents: " + e.getMessage(),
        "Erreur DB",
        javax.swing.JOptionPane.ERROR_MESSAGE
    );
}


/*try (java.sql.Connection conn = DBManager.getConnection();
     java.sql.PreparedStatement ps = conn.prepareStatement(query)
     ps.setString(1, String.valueOf(UserSession.affecx)) ;
    // ps.setString(1, String.valueOf(UserSession.affecx));
     java.sql.ResultSet rs = ps.executeQuery()) {

    while (rs.next()) {
        Object[] rowData = new Object[4];
          System.out.println(
        "MATRIM=[" + rs.getString("MATRIM") + "] " +
        "NOMX=[" + rs.getString("NOMX") + "] " +
        "PRENX=[" + rs.getString("PRENX") + "]"
    );
        // 1. Fetch Matricule (MATRIM) - Column index 1
        String matrValue = null;
        try {
            matrValue = rs.getString(1); // 1-based, first column
        } catch (Exception e) {
            try { matrValue = rs.getString("MATRIM"); } catch (Exception ex) {}
        }
        rowData[0] = (matrValue != null) ? matrValue.trim() : "[N/A]";

        // 2. Fetch Nom (NOMX) - Column index 3
        String nomValue = null;
        try {
            nomValue = rs.getString(3); // 1-based, third column
        } catch (Exception e) {
            try { nomValue = rs.getString("NOMX"); } catch (Exception ex) {
                try { nomValue = rs.getString("NOM"); } catch (Exception ex2) {}
            }
        }
        if (nomValue == null || nomValue.trim().isEmpty()) {
            nomValue = "[NOM VIDE EN BD]";
        }
        rowData[1] = nomValue.trim();

        // 3. Fetch Prenom (PRENX) - Column index 4
        String prenomValue = null;
        try {
            prenomValue = rs.getString(4); // 1-based, fourth column
        } catch (Exception e) {
            try { prenomValue = rs.getString("PRENX"); } catch (Exception ex) {
                try { prenomValue = rs.getString("PRENOM"); } catch (Exception ex2) {}
            }
        }
        if (prenomValue == null || prenomValue.trim().isEmpty()) {
            prenomValue = "[PRENOM VIDE EN BD]";
        }
        rowData[2] = prenomValue.trim();

        // 4. Default Checkbox status
        rowData[3] = Boolean.FALSE;

        model.addRow(rowData);
    }

} 
     catch (Exception e) {
    e.printStackTrace();
    javax.swing.JOptionPane.showMessageDialog(this, 
        "Erreur lors du chargement des agents: " + e.getMessage(), 
        "Erreur DB", 
        javax.swing.JOptionPane.ERROR_MESSAGE);
}*/

// 7. Embed the JTable in a JScrollPane & mount it into jPanel3
javax.swing.JScrollPane scrollPane = new javax.swing.JScrollPane(selectionTable);
scrollPane.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240), 1));
scrollPane.getViewport().setBackground(java.awt.Color.WHITE);

jPanel3.add(scrollPane, java.awt.BorderLayout.CENTER);

// 8. Revalidate & Repaint jPanel3 to display updates instantaneously
jPanel3.revalidate();
jPanel3.repaint();

// 9. Show the Dialog
PrintPointage.setLocationRelativeTo(this);
PrintPointage.setVisible(true);
    }//GEN-LAST:event_jMenuItem4ActionPerformed

    private void jButton13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton13ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton13ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(PersUniteFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(PersUniteFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(PersUniteFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(PersUniteFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new PersUniteFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JDialog AdminLogin;
    private javax.swing.JPanel Agent;
    private javax.swing.JPanel AgentTable;
    private javax.swing.JPanel AgentTable1;
    private javax.swing.JPanel Agentdetails;
    private javax.swing.JDialog Configuration;
    private javax.swing.JDialog PrintPointage;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton10;
    private javax.swing.JButton jButton11;
    private javax.swing.JButton jButton12;
    private javax.swing.JButton jButton13;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JButton jButton9;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JComboBox<String> jComboBox3;
    private javax.swing.JComboBox<String> jComboBox4;
    private javax.swing.JComboBox<String> jComboBox5;
    private javax.swing.JComboBox<String> jComboBox6;
    private com.toedter.calendar.JDateChooser jDateChooser1;
    private com.toedter.calendar.JDateChooser jDateChooser2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenu jMenu3;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JMenuItem jMenuItem2;
    private javax.swing.JMenuItem jMenuItem3;
    private javax.swing.JMenuItem jMenuItem4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPasswordField jPasswordField1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSpinner jSpinner1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JTextField jTextField6;
    private javax.swing.JMenu paramétrages;
    // End of variables declaration//GEN-END:variables
}
