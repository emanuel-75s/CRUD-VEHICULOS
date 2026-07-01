/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Formularios;
import com.itextpdf.text.Document;
import com.itextpdf.text.pdf.PdfWriter;
import example.proyectofinalprogramacion.conexionOracle1;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author emanu
 */
public class recibo extends javax.swing.JFrame {

    
private Connection conn = null;
 private DefaultTableModel modeloTabla;

    public void conectarBaseDeDatos() {
        conexionOracle1 conexion = conexionOracle1.getInstance();
        conn = conexion.getConnection();
    }
    public recibo() {
        initComponents();
        this.setLocationRelativeTo(null);
          conectarBaseDeDatos(); 
          inicializarTabla ();
         cargarDatos();
    }

   private void inicializarTabla() {
        modeloTabla = new DefaultTableModel(new Object[]{"idrepuesto","nombre","precio", "cantidad" }, 0);
        table45.setModel(modeloTabla);
        
    }
    
    
    
     private void cargarDatos() {
        String sql = "SELECT idrepuesto, nombre, precio, cantidad FROM TBLREPUESTO ";

        try {
            Statement stmt = conn.createStatement();  // Crear el statement para ejecutar la consulta
            ResultSet rs = stmt.executeQuery(sql);  // Ejecutar la consulta SQL

            // Llenar la tabla con los datos obtenidos
            while (rs.next()) {
                int idrepuesto = rs.getInt("idrepuesto");
                String nombre = rs.getString("nombre");
                String precio = rs.getString("precio");
                String cantidad = rs.getString("cantidad");

                // Agregar una fila al modelo de la tabla
                modeloTabla.addRow(new Object[]{idrepuesto, nombre, precio, cantidad});
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    
     private void buscarRepuesto (){
     String nombreBuscado = repuestobuscar.getText().trim();
     
      if (!nombreBuscado.isEmpty()) {
            // Limpiar la tabla antes de agregar los resultados filtrados
            modeloTabla.setRowCount(0);
            
            String sql = "SELECT idrepuesto, nombre, precio, cantidad FROM TBLREPUESTO WHERE(nombre) LIKE ?";
            
             try {
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, "%" + nombreBuscado.toLowerCase() + "%");  // Usar el valor del JTextField en la consulta

                ResultSet rs = ps.executeQuery();
                
                
                 while (rs.next()) {
                    int idRepuesto = rs.getInt("idrepuesto");
                    String nombre = rs.getString("nombre");
                    String precio = rs.getString("precio");
                     String cantidad = rs.getString("cantidad");
                    

                    modeloTabla.addRow(new Object[]{idRepuesto, nombre, precio, cantidad});
                }

                  if (modeloTabla.getRowCount() == 0) {
                    //System.out.println("No se encontraron Repuesto con el el nombre Escrito: " + nombreBuscado);
                }
                    JOptionPane.showMessageDialog(null, "Repuesto encontrado correctamente.");
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
                       
                e.printStackTrace();
            }
            
        } else {
          System.out.println("Por favor, Ingrese el NIT.");
            
            //JOptionPane.showMessageDialog(null, "Por Favor ingrese in nNIT.");
        }

            
            
      }
      
      ///////////////////////////////////////
     
//      private void generarFacturaPDF(int idFactura, int idVenta, double total) {
//    Document document = new Document();
//    try {
//        String rutaFactura = "Factura_" + idFactura + ".pdf";
//        PdfWriter.getInstance(document, new FileOutputStream(rutaFactura));
//        document.open();
    

             
             
             
             
             
             
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        repuestobuscar = new javax.swing.JTextField();
        btnBuscarRepuesto = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        table45 = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        btnBuscarRepuesto.setText("Buscar Repuesto");
        btnBuscarRepuesto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarRepuestoActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(repuestobuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnBuscarRepuesto, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnBuscarRepuesto, javax.swing.GroupLayout.DEFAULT_SIZE, 44, Short.MAX_VALUE)
                    .addComponent(repuestobuscar))
                .addContainerGap(19, Short.MAX_VALUE))
        );

        table45.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(table45);

        jButton1.setText("jButton1");

        jButton2.setText("jButton2");

        jButton3.setText("jButton3");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 528, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(35, 35, 35)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, 177, Short.MAX_VALUE)
                    .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(0, 119, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                        .addGap(15, 15, 15))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(133, Short.MAX_VALUE))))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBuscarRepuestoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarRepuestoActionPerformed
        // TODO add your handling code here:
        buscarRepuesto ();
    }//GEN-LAST:event_btnBuscarRepuestoActionPerformed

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
            java.util.logging.Logger.getLogger(recibo.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(recibo.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(recibo.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(recibo.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new recibo().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBuscarRepuesto;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField repuestobuscar;
    private javax.swing.JTable table45;
    // End of variables declaration//GEN-END:variables
}
