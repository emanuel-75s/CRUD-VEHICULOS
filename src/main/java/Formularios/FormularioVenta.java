/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Formularios;

//import example.proyectofinalprogramacion.conexionOracle1;
import example.proyectofinalprogramacion.conexionOracle1;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
////

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.FileOutputStream;
import java.io.IOException;
//
/**
 *
 * @author emanu
 */
public class FormularioVenta extends javax.swing.JFrame {
 
    private Connection conn = null;
    private DefaultTableModel modeloTabla;
    private double totalVenta = 0.0;
    private final int idUsuario = 7896584; // Reemplaza con tu ID de usuario
    private String fechaHoy = "";
    
    
    public void conectarBaseDeDatos() {
        conexionOracle1 conexion = conexionOracle1.getInstance();
        conn = conexion.getConnection();
    }
    
    public FormularioVenta() {
        initComponents();
         this.setLocationRelativeTo(null);
         conectarBaseDeDatos(); 
          inicializarTabla();
        cargarRepuestos();
        cargarClientes();
        
        fechaHoy = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
    }
    
    private void inicializarTabla() {
        modeloTabla = new DefaultTableModel(new Object[]{"IDVenta", "Nit","Fecha", "Usuario vendedor","precio", "Cantidad", "subTotal", }, 0);
        tblventa.setModel(modeloTabla);
        
    }
    //////////////////////////////CARGAR CLIENTE CMBCLIENTE///////////////////////////////////
    
     public void cargarClientes() {
        try {
            String sql = "SELECT nombre, idCliente FROM TBLCLIENTE";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                //cbmCliente.addItem(rs.getString("nombre"));
                int idCliente = rs.getInt("idCliente");
                 String nombre = rs.getString("nombre");
                 cbmCliente.addItem(idCliente + " - " + nombre + " "); 
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar clientes: " + e.getMessage());
        }
        
        
} 
  //////////////////////////CARGAR REPUESTOS/ cmbrepuestos///////////////   
     
      public void cargarRepuestos() {
        try {
            String sql = "SELECT nombre FROM TBLREPUESTO";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                cmbProducto.addItem(rs.getString("nombre"));
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar repuestos: " + e.getMessage());
        }
    }
    
    //////////////////////////////////////AGREGAR REPUESTO/////////////////////////////////////////////////////
       public void agregarRepuesto() {
        String repuestoSeleccionado = cmbProducto.getSelectedItem().toString();
        double precioUnitario = obtenerPrecioRepuesto(repuestoSeleccionado);
        int cantidad = Integer.parseInt(txtCantidad.getText());

        if (cantidad <= 0) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor que cero.");
            return;
        }

        double totalItem = precioUnitario * cantidad;

        // Obtener fecha actual
        String fecha = new SimpleDateFormat("yyyy-MM-dd").format(new Date());

        // Generar un ID de venta único (puedes obtenerlo de la base de datos)
        int idVenta = obtenerUltimoIdVenta() + 1;

        ////////////////
         String clienteSeleccionado = cbmCliente.getSelectedItem().toString();
    int idCliente = Integer.parseInt(clienteSeleccionado.split(" - ")[0]);
        ////////////////////
        modeloTabla.addRow(new Object[]{idVenta,idCliente, fecha, idUsuario, precioUnitario, cantidad, totalItem});
        totalVenta += totalItem;
        lblTotal.setText(String.valueOf(totalVenta));
    }
    
       
  //////////OOBTTENER PRECIO PARA DEL REPUESTO SELECCIONADO DEL COMBO PARA INSERTARLO EN LA TABLA//////////////////////////////////////////////////////////////////////////////////////////     
    
     public double obtenerPrecioRepuesto(String nombreRepuesto) {
        double precio = 0.0;

        try {
            String sql = "SELECT precio FROM TBLREPUESTO WHERE nombre = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, nombreRepuesto);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                precio = rs.getDouble("precio");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al obtener precio del repuesto: " + e.getMessage());
        }

        return precio;
    }
    
     ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
     
      public void generarVenta() {
        String clienteSeleccionado = cbmCliente.getSelectedItem().toString();
        if (clienteSeleccionado == null || clienteSeleccionado.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un cliente.");
            return;
        }

        if (modeloTabla.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay repuestos en la venta.");
            return;
        }

        
        
        try {
            int idVenta = obtenerUltimoIdVenta () + 1;
            String[] valorCombo = clienteSeleccionado.split("-");
            int idStringCliente =  Integer.valueOf(valorCombo[0].trim());
            
            String sqlVenta = "INSERT INTO TBLVENTA (IDVENTA, FECHA, TOTAL, IDUSUARIO, IDCLIENTE, CANTIDAD) VALUES (?, ?, ?, ?, ?, ?)";
            
            PreparedStatement pstmtVenta = conn.prepareStatement(sqlVenta);
             pstmtVenta.setInt(1, idVenta);
             pstmtVenta.setDate(2, java.sql.Date.valueOf(fechaHoy));
             pstmtVenta.setDouble(3, totalVenta);
             pstmtVenta.setInt(4, idUsuario);
             pstmtVenta.setInt(5, idStringCliente);
             pstmtVenta.setInt(6, Integer.valueOf(txtCantidad.getText()));

             pstmtVenta.executeUpdate();
             
             if (idVenta > 0) {
                //String repuesto = modeloTabla.getValueAt(i, 3).toString();
                //int cantidad = Integer.parseInt(modeloTabla.getValueAt(i, 4).toString());
                //double subtotal = Double.parseDouble(modeloTabla.getValueAt(i, 5).toString());

                int idDetalleVenta = obtenerUltimoIdDetalleVenta () + 1; 
                
                String sqlDetalleVenta = "INSERT INTO TblDetalle_Venta(iddetalleventa, cantidad, subtotal, IDVENTA, idrepuesto) VALUES(?, ?, ?, ?, ?)";
                PreparedStatement pstmtDetalleVenta = conn.prepareStatement(sqlDetalleVenta);
                pstmtDetalleVenta.setInt(1, idDetalleVenta);
                pstmtDetalleVenta.setInt(2, Integer.valueOf(txtCantidad.getText()));
                pstmtDetalleVenta.setDouble(3, Integer.valueOf(txtCantidad.getText()) * totalVenta);
                pstmtDetalleVenta.setInt(4, idVenta);
                pstmtDetalleVenta.setInt(5, 82956);
                //pstmtDetalleVenta.setInt(5, clienteSeleccionado); 
                
                pstmtDetalleVenta.executeUpdate();
             }
             
          //////////////////////FACTURA//////////////////////////////
              // Insertar la factura
              
              int idFactura = obtenerUltimoIdFactura () + 1; 
        String sqlFactura = "INSERT INTO TBLFACTURA (IDFACTURA, IDVENTA, TOTAL) VALUES (?, ?, ?)";
        PreparedStatement pstmtFactura = conn.prepareStatement(sqlFactura);
        pstmtFactura.setInt(1, idFactura);
        pstmtFactura.setInt(2, idVenta);
        pstmtFactura.setDouble(3, totalVenta);
        pstmtFactura.executeUpdate();

        JOptionPane.showMessageDialog(this, "Venta generada con éxito. : " + idFactura);
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Error al generar la venta: " + e.getMessage());
    ////////////////////////////////////////////////////////////////////////////////////////////

           ///////////CODIGO ELIMINADO COMENTAREADO ANTERIOR///////////////////////////////////

            JOptionPane.showMessageDialog(this, "Venta generada con éxito.");
//        } catch (SQLException e) {
//            JOptionPane.showMessageDialog(this, "Error al generar la venta: " + e.getMessage());
        }
    }
      /////////////////////////////////////////////////////
      ////////////FACTURA////////////////////////////////////////////////
      ///////////////////////////////////////////////////////////////////////
           public String generarIdVenta() {
        
        return "VENTA-1"; // Replace with actual logic
    }
       //////////////////////////////////////////////////////////////////////
            private int obtenerUltimoIdVenta() {
        int idVenta = 1;
        try {
            String sqlUltimaVenta = "SELECT MAX(idVenta) AS id FROM TBLVENTA";
            PreparedStatement pstmtUltimaVenta = conn.prepareStatement(sqlUltimaVenta);
            ResultSet rsUltimaVenta = pstmtUltimaVenta.executeQuery();

            if (rsUltimaVenta.next()) {
                idVenta = rsUltimaVenta.getInt("id");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al obtener el último ID de venta: " + e.getMessage());
        }
        return idVenta;
    }
            
    ////////// / / / /    ////////////////////////////////
      
       private int obtenerUltimoIdDetalleVenta() {
        int idDetalleVenta = 1;
        try {
            String sqlUltimaVenta = "SELECT MAX(IDDETALLEVENTA) AS id FROM TBLDetalle_Venta";
            PreparedStatement pstmtUltimaVenta = conn.prepareStatement(sqlUltimaVenta);
            ResultSet rsUltimaVenta = pstmtUltimaVenta.executeQuery();

            if (rsUltimaVenta.next()) {
                idDetalleVenta = rsUltimaVenta.getInt("id");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al obtener el último ID de detalle venta: " + e.getMessage());
        }
        return idDetalleVenta;
    }
      
    
    

    ////////////////////////////////////FACTURACION///////////////////////////////////////////////////////////////////////////////////////
   private int obtenerUltimoIdFactura() {
    int idFactura = 1; // Valor predeterminado
    try {
        String sqlUltimaFactura = "SELECT MAX(IDFACTURA) AS id FROM TBLFACTURA";
        PreparedStatement pstmtUltimaFactura = conn.prepareStatement(sqlUltimaFactura);
        ResultSet rsUltimaFactura = pstmtUltimaFactura.executeQuery();

        if (rsUltimaFactura.next()) {
            idFactura = rsUltimaFactura.getInt("id") + 1; // Incrementar el ID
        }
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Error al obtener el último ID de recibo: " + e.getMessage());
    }
    return idFactura;
}


       
       
  //////////////////////////////////////////////////////////////
   private void generarFacturaPDF(int idFactura, int idVenta, double total) {
    Document document = new Document();
    try {
        String rutaFactura = "Factura_" + idFactura + ".pdf";
        PdfWriter.getInstance(document, new FileOutputStream(rutaFactura));
        document.open();

        // Encabezado
        document.add(new Paragraph("====================================="));
        document.add(new Paragraph("        VENTA DE REPUESTOS G & G     "));
        document.add(new Paragraph("====================================="));
        document.add(new Paragraph("==========La mejor calidad==========="));
        document.add(new Paragraph("====================================="));
        document.add(new Paragraph("====================================="));
        document.add(new Paragraph("Recibo no.: " + idFactura));
        document.add(new Paragraph("Venta ID: " + idVenta));
        document.add(new Paragraph("Fecha: " + fechaHoy));

        // Cliente
        String[] clienteInfo = cbmCliente.getSelectedItem().toString().split(" - ");
        document.add(new Paragraph("Cliente NIT: " + clienteInfo[0]));
        document.add(new Paragraph("Nombre del Cliente: " + clienteInfo[1].trim()));
        document.add(new Paragraph(" ")); // Espacio en blanco
//////////////////////////////////////////////////////////
         String[] productoInfo = cmbProducto.getSelectedItem().toString().split(" - ");
        document.add(new Paragraph("repuesto: " + productoInfo[0]));
        document.add(new Paragraph("repuesto: " + productoInfo[0]));
        //document.add(new Paragraph("Nombre del repuesto: " + productoInfo[1].trim()));
        document.add(new Paragraph(" ")); // Espacio en blanco

/////////////////////////////////////////////////////////
        // Repuestos
        document.add(new Paragraph("--------------------------------------"));
        document.add(new Paragraph("Repuestos:"));
        document.add(new Paragraph(" Cantidad | Precio Unitario | Subtotal"));
        document.add(new Paragraph("--------------------------------------"));

        // Detalles de los repuestos
        for (int i = 0; i < modeloTabla.getRowCount(); i++) {
            // Verificar que la fila no esté vacía
            if (modeloTabla.getRowCount() > 0) {
                
                String cantidad = (modeloTabla.getValueAt(i, 5).toString()); 
                String precio = (modeloTabla.getValueAt(i, 4).toString()); 
                String subtotal =(modeloTabla.getValueAt(i, 6).toString());

                document.add(new Paragraph(cantidad + " | " + precio + " | " + subtotal));
            }
        }

        // Total
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Total:  Q" + total));
        document.add(new Paragraph("======================================"));
        
        document.close();
        JOptionPane.showMessageDialog(this, "Venta Generada con Exito, recibo: " + rutaFactura);
    } catch (DocumentException | IOException e) {
        JOptionPane.showMessageDialog(this, "Error al generar la recibo: " + e.getMessage());
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Error en el formato de los números: " + e.getMessage());
    }
}
       
       
       
      //////////////////FIN FACTURACION ///////////////////////////////////////////////////////////////////////////////////////////////// 
       
       @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        tblventa = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        cbmCliente = new javax.swing.JComboBox<>();
        cmbProducto = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        txtCantidad = new javax.swing.JTextField();
        lblTotal = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        btnRealizarVenta = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        tblventa.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4", "Title 5", "Title 6"
            }
        ));
        jScrollPane1.setViewportView(tblventa);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel1.setText("Cliente");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("Repuesto");

        cbmCliente.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cmbProducto.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setText("Cantidad");

        lblTotal.setText("j");

        jPanel1.setBackground(new java.awt.Color(0, 204, 255));

        btnRealizarVenta.setText("Guardar Venta");
        btnRealizarVenta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRealizarVentaActionPerformed(evt);
            }
        });

        jButton1.setText("Salir ");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setText("Generar Factura");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButton3.setText("Pagar");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 322, Short.MAX_VALUE)
                .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(77, 77, 77)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(60, 60, 60)
                .addComponent(btnRealizarVenta, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(19, 19, 19))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jButton3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnRealizarVenta, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(88, Short.MAX_VALUE))
        );

        jLabel5.setText("TOTAL:");

        jPanel2.setBackground(new java.awt.Color(0, 204, 255));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 48)); // NOI18N
        jLabel4.setText("Venta de Repuestos J");

        jLabel6.setIcon(new javax.swing.ImageIcon("C:\\Users\\emanu\\Downloads\\ICONOS\\4118382_car_engine_parts_spare_starter_icon (1).png")); // NOI18N

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(79, 79, 79)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 471, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(58, 58, 58)
                .addComponent(jLabel6)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(0, 12, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cbmCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addContainerGap())
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(29, 29, 29)
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(txtCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(33, 33, 33)
                        .addComponent(lblTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(56, 56, 56))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cbmCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbProducto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5))))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnRealizarVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRealizarVentaActionPerformed

 agregarRepuesto();
        generarVenta();
//        cargarClientes;
    }//GEN-LAST:event_btnRealizarVentaActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
      
        this.dispose();

    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
   // generarVenta();
    int idFactura = obtenerUltimoIdFactura(); 
    int idVenta = obtenerUltimoIdVenta(); 
    double total = totalVenta; 
  
    generarFacturaPDF(idFactura, idVenta, total);
        
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        MetodoPago metodoPago = new MetodoPago ();
        metodoPago.setVisible(true);

        // TODO add your handling code here:
    }//GEN-LAST:event_jButton3ActionPerformed

    
    
    
    
    
    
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
            java.util.logging.Logger.getLogger(FormularioVenta.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(FormularioVenta.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(FormularioVenta.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(FormularioVenta.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new FormularioVenta().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnRealizarVenta;
    private javax.swing.JComboBox<String> cbmCliente;
    private javax.swing.JComboBox<String> cmbProducto;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JTable tblventa;
    private javax.swing.JTextField txtCantidad;
    // End of variables declaration//GEN-END:variables
 private int IdCliente(String clienteSeleccionado) {
        //throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
return Integer.parseInt(clienteSeleccionado.split(" - ")[0]);        
    }
}





