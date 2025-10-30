/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package ui;

import controller.SoftDrinkController;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.TableColumnModel;
import model.SoftDrink;

/**
 *
 * @author jheso
 */
public class MainForm extends javax.swing.JFrame {

    private final SoftDrinkController controller; 
    private final SoftDrinkTableModel tableModel;
    private String selectedSchoolId; 
    private String saveMode;

    
    public MainForm(SoftDrinkController controller) {
        this.controller = controller;
        this.tableModel = new SoftDrinkTableModel();   
                
        initComponents();
        setUpDefaultDisplay();
        
        setupListTable();
        setUpRowSelectionListener();        
        
        refreshSoftDrinkList(); 
    }

    private void setUpDefaultDisplay(){
        this.jLabeloriginal.setVisible(false); 
        this.jLabelstatus.setVisible(false); 
        
        this.jTextAreaoriginal.setVisible(false);
        this.jTextAreastatus.setVisible(false);
        
        // Clear all fields
        this.jTextAreaname.setText("");
        this.jTextAreacurrent.setText("");
        this.jTextAreaoriginal.setText("");
        this.jTextAreastatus.setText("");
        
        this.buttondelete.setEnabled(false);
        this.saveMode = "ADD";
        this.buttonsave.setLabel("Save"); 
    }
    
    private void setupListTable() {
        jTable1.setModel(tableModel);
        jTable1.getTableHeader().setReorderingAllowed(false);
        jTable1.setAutoCreateColumnsFromModel(true);
        jTable1.createDefaultColumnsFromModel();
        setupTableColumnWidths();
    }
    
    public void refreshSoftDrinkList(){
        String savedSelectedId = this.selectedSchoolId; 
        System.out.println("Selected Record ID:" + savedSelectedId);
                
        List<SoftDrink> schools = controller.getAllSoftDrink();
        for (SoftDrink school : schools) {
            System.out.println(school);
        }
        
        this.tableModel.setSoftDrink(schools);
        
        if (savedSelectedId != null) {
            int newModelRow = -1;
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                if (savedSelectedId.equals(tableModel.getSoftDrinkAt(i).getBarcode())) { 
                    newModelRow = i;
                    break;
                }
            }
            if (newModelRow != -1) {
                int newTableRow = jTable1.convertRowIndexToView(newModelRow);
                jTable1.setRowSelectionInterval(newTableRow, newTableRow);                
            } else {
                this.selectedSchoolId = null;
                setUpDefaultDisplay();
            }
        }
    }
    
    private void setupTableColumnWidths(){
        TableColumnModel columnModel = jTable1.getColumnModel();

        columnModel.getColumn(0).setPreferredWidth(70); columnModel.getColumn(0).setWidth(90); columnModel.getColumn(0).setMinWidth(70);
        columnModel.getColumn(1).setPreferredWidth(200);
        columnModel.getColumn(2).setPreferredWidth(70); columnModel.getColumn(2).setWidth(120); columnModel.getColumn(2).setMinWidth(70);
        columnModel.getColumn(3).setPreferredWidth(70); columnModel.getColumn(3).setMaxWidth(70); columnModel.getColumn(3).setMinWidth(70);
        columnModel.getColumn(4).setPreferredWidth(50); columnModel.getColumn(4).setMaxWidth(70); columnModel.getColumn(4).setMinWidth(50);
    
        jTable1.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_LAST_COLUMN);
    }
    
    private void setUpRowSelectionListener(){
        jTable1.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = jTable1.getSelectedRow();
                if (selectedRow != -1) {
                    int modelRow = jTable1.convertRowIndexToModel(selectedRow);
                    
                    String schoolId = this.tableModel.getSoftDrinkId(modelRow); 
                    SoftDrink selectedSoftDrink = controller.getSoftDrinkDetails(schoolId); 
                    displaySelectedRecord(selectedSoftDrink);
                } else {
                    if (this.selectedSchoolId != null) {
                        setUpDefaultDisplay();
                        this.selectedSchoolId = null;
                    }
                }
            }
        });         
    }
    
    private void displaySelectedRecord(SoftDrink softdrink){
        this.jTextAreaname.setText(softdrink.getName()); 
        this.jTextAreacurrent.setText(softdrink.getBarcode());  
        this.jTextAreaoriginal.setText(softdrink.getOriginalPrice());        
        this.jTextAreastatus.setText(softdrink.getStatus());
        
        this.selectedSchoolId = softdrink.getBarcode(); 
        
        this.jLabeloriginal.setVisible(true);
        this.jTextAreaoriginal.setVisible(true);
        this.jLabelcurrent.setVisible(true);
        this.jTextAreacurrent.setVisible(true);
        this.jLabelstatus.setVisible(true);
        this.jTextAreastatus.setVisible(true);
        
        this.buttondelete.setEnabled(true);
        this.saveMode = "UPDATE";
        this.buttonsave.setLabel("UPDATE"); 
        System.out.println("SaveMode:" + saveMode);
    }
    
    private void saveSoftDrink(){ 
        String name = this.jTextAreaname.getText().trim();
        String in = this.jTextAreacurrent.getText().trim(); 
        String out = this.jTextAreaoriginal.getText().trim();
        String status = this.jTextAreastatus.getText().trim();
        
        boolean success = false;

        if (this.saveMode.equalsIgnoreCase("ADD")) {
            if (name.isEmpty() || in.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name and IN time/date are required to record attendance (Clock In).", "Add Record", JOptionPane.WARNING_MESSAGE);
                return;
            }
            controller.handleSoftDrink(name, in, out); 
            success = true;
            JOptionPane.showMessageDialog(this, "Clock In Successfully Recorded", "Add Record", JOptionPane.INFORMATION_MESSAGE);
            
        } else if(this.saveMode.equalsIgnoreCase("UPDATE")){
            if (name.isEmpty() || in.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name and IN time/date are required for Update", "Update Record", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            boolean res = controller.handleUpdateSoftDrink(this.selectedSchoolId, name, in, out, status);
            
            if (res) {
                JOptionPane.showMessageDialog(this, "Attendance Successfully Updated", "Update Record", JOptionPane.INFORMATION_MESSAGE);
                success = true;
            } else {
                JOptionPane.showMessageDialog(this, "An error occurred while updating the record. Check if ID exists.", "Update Record", JOptionPane.ERROR_MESSAGE);
            }
        }       
        
        if (success) {
            this.jTable1.clearSelection();
            this.selectedSchoolId = null;
            setUpDefaultDisplay(); 
            refreshSoftDrinkList(); 
        }       
    }
    
    private void deleteSoftDrink(){
        if (this.selectedSchoolId != null) {
            int confirmDeletion = JOptionPane.showConfirmDialog(
                        this, 
                        "Are you sure you want to delete this attendance record? This cannot be undone.",
                        "Confirm Record Deletion", 
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
            if (confirmDeletion == JOptionPane.YES_OPTION) {
                boolean success = controller.handleDeleteSoftDrink(this.selectedSchoolId);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Attendance Record Successfully Deleted", "Record Deletion", JOptionPane.INFORMATION_MESSAGE);
                    this.jTable1.clearSelection();
                    this.selectedSchoolId = null;
                    setUpDefaultDisplay();
                    refreshSoftDrinkList(); 
                } else { 
                    JOptionPane.showMessageDialog(this, "An error occurred while deleting the record", "Record Deletion", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabeloriginal = new javax.swing.JLabel();
        jLabelname = new javax.swing.JLabel();
        jLabelcurrent = new javax.swing.JLabel();
        jLabelstatus = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTextAreaname = new javax.swing.JTextArea();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTextAreastatus = new javax.swing.JTextArea();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTextAreaoriginal = new javax.swing.JTextArea();
        jScrollPane4 = new javax.swing.JScrollPane();
        jTextAreacurrent = new javax.swing.JTextArea();
        buttonsave = new javax.swing.JButton();
        buttondelete = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane5 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(0, 0, 0));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 204, 0));
        jLabel1.setText("Softdrinks Menu's");

        jPanel2.setBackground(new java.awt.Color(255, 102, 0));
        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder(""));

        jLabeloriginal.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabeloriginal.setForeground(new java.awt.Color(255, 255, 255));
        jLabeloriginal.setText("Original Price");

        jLabelname.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabelname.setForeground(new java.awt.Color(255, 255, 255));
        jLabelname.setText("Softdrink Name");

        jLabelcurrent.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabelcurrent.setForeground(new java.awt.Color(255, 255, 255));
        jLabelcurrent.setText("Current Price");

        jLabelstatus.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabelstatus.setForeground(new java.awt.Color(255, 255, 255));
        jLabelstatus.setText("Status");

        jTextAreaname.setColumns(20);
        jTextAreaname.setRows(5);
        jScrollPane1.setViewportView(jTextAreaname);

        jTextAreastatus.setColumns(20);
        jTextAreastatus.setRows(5);
        jScrollPane2.setViewportView(jTextAreastatus);

        jTextAreaoriginal.setColumns(20);
        jTextAreaoriginal.setRows(5);
        jScrollPane3.setViewportView(jTextAreaoriginal);

        jTextAreacurrent.setColumns(20);
        jTextAreacurrent.setRows(5);
        jScrollPane4.setViewportView(jTextAreacurrent);

        buttonsave.setText("SAVE");
        buttonsave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonsaveActionPerformed(evt);
            }
        });

        buttondelete.setText("DELETE");
        buttondelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttondeleteActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabelstatus)
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabeloriginal)
                            .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabelcurrent)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabelname)))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(30, 30, 30)
                        .addComponent(buttonsave)
                        .addGap(32, 32, 32)
                        .addComponent(buttondelete)))
                .addContainerGap(15, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabelname)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabelcurrent)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(7, 7, 7)
                .addComponent(jLabeloriginal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabelstatus)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(buttondelete, javax.swing.GroupLayout.DEFAULT_SIZE, 56, Short.MAX_VALUE)
                    .addComponent(buttonsave, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(30, 30, 30))
        );

        jPanel3.setBackground(new java.awt.Color(102, 102, 102));
        jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "SOFTDRINK MENU", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 12), new java.awt.Color(255, 255, 255))); // NOI18N

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Barcode", "Softdrink's Name", "Current Price", "Original Price", "Status"
            }
        ));
        jScrollPane5.setViewportView(jTable1);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane5, javax.swing.GroupLayout.DEFAULT_SIZE, 472, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane5, javax.swing.GroupLayout.DEFAULT_SIZE, 417, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(294, 294, 294)
                        .addComponent(jLabel1)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap(22, Short.MAX_VALUE)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void buttonsaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonsaveActionPerformed
    saveSoftDrink();
    }//GEN-LAST:event_buttonsaveActionPerformed

    private void buttondeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttondeleteActionPerformed
        deleteSoftDrink();


    }//GEN-LAST:event_buttondeleteActionPerformed



    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton buttondelete;
    private javax.swing.JButton buttonsave;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabelcurrent;
    private javax.swing.JLabel jLabelname;
    private javax.swing.JLabel jLabeloriginal;
    private javax.swing.JLabel jLabelstatus;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextArea jTextAreacurrent;
    private javax.swing.JTextArea jTextAreaname;
    private javax.swing.JTextArea jTextAreaoriginal;
    private javax.swing.JTextArea jTextAreastatus;
    // End of variables declaration//GEN-END:variables
}
