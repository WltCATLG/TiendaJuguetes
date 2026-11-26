package vista;

import gestion.Tienda;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import modelo.ConsolaRetro;
import modelo.Fecha;
import modelo.FiguraAccion;
import modelo.JuegoMesa;
import modelo.Juguete;

public class VentanaJuguetes extends javax.swing.JFrame
{
    //atributos privados:
    private Tienda tienda;
    private DefaultTableModel modelo;

    //constructor:
    public VentanaJuguetes(Tienda tienda)
    {
        initComponents();
        this.tienda=tienda;
        modelo=(DefaultTableModel)tabla.getModel();
        int[] anchos={62,105,170,48,72,78,42,45,42,102};
        for(int i=0;i<anchos.length;i++)
        {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        cargarTabla();
        sugerirCodigo();
        setLocationRelativeTo(null);
    }

    //métodos funcionales:
    private void cargarTabla()
    {
        modelo.setRowCount(0);
        Juguete[] lista=tienda.getGj().getLista();
        for(int i=0;i<tienda.getGj().getCant();i++)
        {
            Juguete j=lista[i];
            Object[] fila={j.getCodigo(),j.getCategoria(),j.getNombre(),j.getAnoFab(),
                           String.format("%.2f",j.getPrecioBase()),String.format("%.2f",j.calcularPrecioVenta()),
                           j.getStock(),j.getApartados(),j.getVendidos(),j.getEstado()};
            modelo.addRow(fila);
        }
    }

    private String prefijo()
    {
        String c=cboCategoria.getSelectedItem().toString();
        if(c.equals("Figura de Acción"))
        {
            return "FIG";
        }
        if(c.equals("Consola Retro"))
        {
            return "CON";
        }
        return "JUE";
    }

    private void sugerirCodigo()
    {
        if(txtCodigo.isEnabled())
        {
            txtCodigo.setText(tienda.getGj().sugerirCodigo(prefijo()));
        }
    }

    private void limpiar()
    {
        txtCodigo.setEnabled(true);
        cboCategoria.setEnabled(true);
        txtNombre.setText("");
        txtAno.setText("");
        txtPrecio.setText("");
        txtStock.setText("");
        cboEstado.setSelectedIndex(0);
        lblPrecioVenta.setText("-");
        tabla.clearSelection();
        sugerirCodigo();
    }

    private void seleccionar()
    {
        int f=tabla.getSelectedRow();
        if(f==-1)
        {
            return;
        }
        txtCodigo.setText(tabla.getValueAt(f,0).toString());
        cboCategoria.setSelectedItem(tabla.getValueAt(f,1).toString());
        txtNombre.setText(tabla.getValueAt(f,2).toString());
        txtAno.setText(tabla.getValueAt(f,3).toString());
        txtPrecio.setText(tabla.getValueAt(f,4).toString());
        txtStock.setText(tabla.getValueAt(f,6).toString());
        String est=tabla.getValueAt(f,9).toString();
        if(est.equals(Juguete.APARTADO))
        {
            est=Juguete.DISPONIBLE;
        }
        cboEstado.setSelectedItem(est);
        lblPrecioVenta.setText("S/ "+tabla.getValueAt(f,5));
        //el código y la categoría no se cambian al modificar
        txtCodigo.setEnabled(false);
        cboCategoria.setEnabled(false);
    }

    //crea el objeto de la subclase que corresponde a la categoría elegida
    private Juguete crearJuguete(String cat, String cod, String nom, int ano, double precio, int stock, String estado)
    {
        if(cat.equals("Figura de Acción"))
        {
            return new FiguraAccion(cod,nom,ano,precio,stock,estado);
        }
        if(cat.equals("Consola Retro"))
        {
            return new ConsolaRetro(cod,nom,ano,precio,stock,estado);
        }
        return new JuegoMesa(cod,nom,ano,precio,stock,estado);
    }

    //valida los campos; devuelve el mensaje de error o "" si son correctos
    private String validarCampos()
    {
        if(txtCodigo.getText().trim().isEmpty() || txtNombre.getText().trim().isEmpty() || txtAno.getText().trim().isEmpty()
           || txtPrecio.getText().trim().isEmpty() || txtStock.getText().trim().isEmpty())
        {
            return "Todos los campos son obligatorios.";
        }
        try
        {
            int ano=Integer.parseInt(txtAno.getText().trim());
            double precio=Double.parseDouble(txtPrecio.getText().trim().replace(',','.'));
            int stock=Integer.parseInt(txtStock.getText().trim());
            int actual=Fecha.hoy().getAnio();
            if(ano<1900 || ano>actual)
            {
                return "El año de fabricación debe estar entre 1900 y "+actual+".";
            }
            if(precio<=0)
            {
                return "El precio base debe ser mayor a 0.";
            }
            if(stock<0)
            {
                return "El stock no puede ser negativo.";
            }
            //al modificar se consideran las unidades que ya están apartadas
            int apartados=0;
            if(!txtCodigo.isEnabled())
            {
                Juguete jugueteActual=tienda.getGj().obtener(txtCodigo.getText().trim());
                if(jugueteActual==null)
                {
                    return "El juguete "+txtCodigo.getText().trim()+" ya no existe en el catálogo.";
                }
                apartados=jugueteActual.getApartados();
            }
            return tienda.getGj().validarEstado(stock,apartados,cboEstado.getSelectedItem().toString(),txtCodigo.isEnabled());
        }
        catch(NumberFormatException ex)
        {
            return "Año, precio y stock deben ser valores numéricos (el año y el stock enteros).";
        }
    }

    private Juguete juguetePorFormulario()
    {
        return crearJuguete(cboCategoria.getSelectedItem().toString(),txtCodigo.getText().trim().toUpperCase(),
                txtNombre.getText().trim(),Integer.parseInt(txtAno.getText().trim()),
                Double.parseDouble(txtPrecio.getText().trim().replace(',','.')),
                Integer.parseInt(txtStock.getText().trim()),cboEstado.getSelectedItem().toString());
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        cboCategoria = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        txtCodigo = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtAno = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtPrecio = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtStock = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        cboEstado = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        lblPrecioVenta = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabla = new javax.swing.JTable();
        btnRegistrar = new javax.swing.JButton();
        btnModificar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnCalcular = new javax.swing.JButton();
        btnMenu = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Gestión de juguetes");

        jLabel1.setText("Categoría:");

        cboCategoria.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Figura de Acción", "Consola Retro", "Juego de Mesa" }));
        cboCategoria.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboCategoriaActionPerformed(evt);
            }
        });

        jLabel2.setText("Código:");

        jLabel3.setText("Nombre:");

        jLabel4.setText("Año fabricación:");

        jLabel5.setText("Precio base (S/):");

        jLabel6.setText("Stock:");

        jLabel7.setText("Estado:");

        cboEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Disponible", "Vendido", "En Restauración" }));

        jLabel8.setText("Precio venta:");

        lblPrecioVenta.setText("-");

        tabla.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "Categoría", "Nombre", "Año", "Precio base", "Precio venta", "Stock", "Apart.", "Vend.", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tabla.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tablaMouseClicked(evt);
            }
        });

        jScrollPane1.setViewportView(tabla);

        btnRegistrar.setText("Registrar");
        btnRegistrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarActionPerformed(evt);
            }
        });

        btnModificar.setText("Modificar");
        btnModificar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnModificarActionPerformed(evt);
            }
        });

        btnEliminar.setText("Eliminar");
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });

        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });

        btnCalcular.setText("Ver precio de venta");
        btnCalcular.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCalcularActionPerformed(evt);
            }
        });

        btnMenu.setText("Menú");
        btnMenu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMenuActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(135, 135, 135)
                .addComponent(cboCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(135, 135, 135)
                .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(135, 135, 135)
                .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(135, 135, 135)
                .addComponent(txtAno, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(135, 135, 135)
                .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(135, 135, 135)
                .addComponent(txtStock, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(135, 135, 135)
                .addComponent(cboEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(135, 135, 135)
                .addComponent(lblPrecioVenta, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(330, 330, 330)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 775, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(110, 110, 110)
                .addComponent(btnModificar, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(205, 205, 205)
                .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(295, 295, 295)
                .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(380, 380, 380)
                .addComponent(btnCalcular, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(535, 535, 535)
                .addComponent(btnMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(0, 1120, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(cboCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(60, 60, 60)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(60, 60, 60)
                .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(100, 100, 100)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(100, 100, 100)
                .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(140, 140, 140)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(140, 140, 140)
                .addComponent(txtAno, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(180, 180, 180)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(180, 180, 180)
                .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(220, 220, 220)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(220, 220, 220)
                .addComponent(txtStock, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(260, 260, 260)
                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(260, 260, 260)
                .addComponent(cboEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(300, 300, 300)
                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(300, 300, 300)
                .addComponent(lblPrecioVenta, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 375, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(410, 410, 410)
                .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(410, 410, 410)
                .addComponent(btnModificar, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(410, 410, 410)
                .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(410, 410, 410)
                .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(410, 410, 410)
                .addComponent(btnCalcular, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(410, 410, 410)
                .addComponent(btnMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(0, 490, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 1120, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(0, 1120, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 490, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(0, 490, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    //eventos (generados con doble clic en el diseñador):
    private void cboCategoriaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboCategoriaActionPerformed
        sugerirCodigo();
    }//GEN-LAST:event_cboCategoriaActionPerformed

    private void btnMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMenuActionPerformed
        dispose();
    }//GEN-LAST:event_btnMenuActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiar();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnCalcularActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCalcularActionPerformed
        String msg=validarCampos();
        if(!msg.equals(""))
        {
            JOptionPane.showMessageDialog(this,msg,"Datos incorrectos",JOptionPane.WARNING_MESSAGE);
            return;
        }
        //el precio se calcula con el método sobrescrito de la subclase (polimorfismo)
        Juguete j=juguetePorFormulario();
        lblPrecioVenta.setText("S/ "+String.format("%.2f",j.calcularPrecioVenta())+"  ("+j.calcularAntiguedad()+" años)");
    }//GEN-LAST:event_btnCalcularActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        String msg=validarCampos();
        if(!msg.equals(""))
        {
            JOptionPane.showMessageDialog(this,msg,"Datos incorrectos",JOptionPane.WARNING_MESSAGE);
            return;
        }
        int r=tienda.getGj().registrar(juguetePorFormulario());
        if(r==1)
        {
            JOptionPane.showMessageDialog(this,"Juguete registrado correctamente.");
            cargarTabla();
            limpiar();
        }
        if(r==0)
        {
            JOptionPane.showMessageDialog(this,"Se alcanzó la capacidad máxima del catálogo.","Error",JOptionPane.ERROR_MESSAGE);
        }
        if(r==-1)
        {
            JOptionPane.showMessageDialog(this,"Ya existe un juguete con el código "+txtCodigo.getText().trim().toUpperCase()+".","Código repetido",JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void btnModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarActionPerformed
        if(txtCodigo.isEnabled())
        {
            JOptionPane.showMessageDialog(this,"Seleccione un juguete de la tabla para modificarlo.","Aviso",JOptionPane.WARNING_MESSAGE);
            return;
        }
        String msg=validarCampos();
        if(!msg.equals(""))
        {
            JOptionPane.showMessageDialog(this,msg,"Datos incorrectos",JOptionPane.WARNING_MESSAGE);
            return;
        }
        Juguete j=juguetePorFormulario();
        int r=tienda.getGj().modificar(j.getCodigo(),j.getNombre(),j.getAnoFab(),j.getPrecioBase(),j.getStock(),j.getEstado());
        if(r==1)
        {
            JOptionPane.showMessageDialog(this,"Datos del juguete actualizados.");
            cargarTabla();
            limpiar();
        }
        else
        {
            JOptionPane.showMessageDialog(this,"No se encontró el juguete.","Error",JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnModificarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        if(txtCodigo.isEnabled())
        {
            JOptionPane.showMessageDialog(this,"Seleccione un juguete de la tabla para eliminarlo.","Aviso",JOptionPane.WARNING_MESSAGE);
            return;
        }
        String cod=txtCodigo.getText().trim();
        if(tienda.getGo().elementoEnOrdenActiva(cod))
        {
            JOptionPane.showMessageDialog(this,"No se puede eliminar "+cod+": está en una orden que aún no se cierra.","Eliminación no permitida",JOptionPane.ERROR_MESSAGE);
            return;
        }
        if(tienda.getGp().usaJuguete(cod))
        {
            JOptionPane.showMessageDialog(this,"No se puede eliminar "+cod+": forma parte de un paquete promocional.","Eliminación no permitida",JOptionPane.ERROR_MESSAGE);
            return;
        }
        int c=JOptionPane.showConfirmDialog(this,"¿Eliminar el juguete "+cod+"?","Confirmar",JOptionPane.YES_NO_OPTION);
        if(c==JOptionPane.YES_OPTION)
        {
            tienda.getGj().eliminar(cod);
            JOptionPane.showMessageDialog(this,"Juguete eliminado.");
            cargarTabla();
            limpiar();
        }
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void tablaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tablaMouseClicked
        seleccionar();
    }//GEN-LAST:event_tablaMouseClicked

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCalcular;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnMenu;
    private javax.swing.JButton btnModificar;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JComboBox<String> cboCategoria;
    private javax.swing.JComboBox<String> cboEstado;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblPrecioVenta;
    private javax.swing.JTable tabla;
    private javax.swing.JTextField txtAno;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtPrecio;
    private javax.swing.JTextField txtStock;
    // End of variables declaration//GEN-END:variables
}
