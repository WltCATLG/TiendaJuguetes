package vista;

import gestion.Tienda;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import modelo.Juguete;
import modelo.PaqueteColeccionable;
import modelo.ServicioAdicional;

public class VentanaPaquetes extends javax.swing.JFrame
{
    //atributos privados:
    private Tienda tienda;
    private DefaultTableModel modelo;

    //constructor:
    public VentanaPaquetes(Tienda tienda)
    {
        initComponents();
        this.tienda=tienda;
        //listas con los juguetes y servicios que existen (Ctrl + clic para elegir varios)
        DefaultListModel<String> mj=new DefaultListModel<String>();
        for(int i=0;i<tienda.getGj().getCant();i++)
        {
            Juguete j=tienda.getGj().getLista()[i];
            mj.addElement(j.getCodigo()+" - "+j.getNombre());
        }
        listaJug.setModel(mj);
        DefaultListModel<String> ms=new DefaultListModel<String>();
        for(int i=0;i<tienda.getGs().getCant();i++)
        {
            ServicioAdicional s=tienda.getGs().getLista()[i];
            ms.addElement(s.getCodigo()+" - "+s.getNombre());
        }
        listaSer.setModel(ms);
        modelo=(DefaultTableModel)tabla.getModel();
        int[] anchos={60,120,85,250};
        for(int i=0;i<anchos.length;i++)
        {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        cargarTabla();
        limpiar();
        setLocationRelativeTo(null);
    }

    //métodos funcionales:
    private void cargarTabla()
    {
        modelo.setRowCount(0);
        PaqueteColeccionable[] lista=tienda.getGp().getLista();
        for(int i=0;i<tienda.getGp().getCant();i++)
        {
            Object[] fila={lista[i].getCodigo(),lista[i].getNombre(),String.format("%.2f",lista[i].getPrecioPromo()),lista[i].listarContenido()};
            modelo.addRow(fila);
        }
    }

    private void limpiar()
    {
        txtCodigo.setEnabled(true);
        txtCodigo.setText(tienda.getGp().sugerirCodigo());
        txtNombre.setText("");
        txtPrecio.setText("");
        listaJug.clearSelection();
        listaSer.clearSelection();
        tabla.clearSelection();
    }

    //muestra el paquete elegido y marca en las listas sus elementos
    private void seleccionar()
    {
        int f=tabla.getSelectedRow();
        if(f==-1)
        {
            return;
        }
        PaqueteColeccionable p=tienda.getGp().obtener(tabla.getValueAt(f,0).toString());
        txtCodigo.setText(p.getCodigo());
        txtNombre.setText(p.getNombre());
        txtPrecio.setText(String.format("%.2f",p.getPrecioPromo()));
        txtCodigo.setEnabled(false);
        listaJug.clearSelection();
        for(int i=0;i<listaJug.getModel().getSize();i++)
        {
            if(p.incluyeJuguete(codigoDe(listaJug,i)))
            {
                listaJug.addSelectionInterval(i,i);
            }
        }
        listaSer.clearSelection();
        for(int i=0;i<listaSer.getModel().getSize();i++)
        {
            if(p.incluyeServicio(codigoDe(listaSer,i)))
            {
                listaSer.addSelectionInterval(i,i);
            }
        }
    }

    //código del elemento de la posición i de una lista ("COD - Nombre")
    private String codigoDe(JList<String> lista, int i)
    {
        return lista.getModel().getElementAt(i).split(" - ")[0];
    }

    //valida los campos; devuelve el mensaje de error o "" si son correctos
    private String validarCampos()
    {
        if(txtCodigo.getText().trim().isEmpty() || txtNombre.getText().trim().isEmpty() || txtPrecio.getText().trim().isEmpty())
        {
            return "El código, el nombre y el precio promocional son obligatorios.";
        }
        try
        {
            double precio=Double.parseDouble(txtPrecio.getText().trim().replace(',','.'));
            if(precio<=0)
            {
                return "El precio promocional debe ser mayor a 0.";
            }
        }
        catch(NumberFormatException ex)
        {
            return "El precio promocional debe ser numérico.";
        }
        if(listaJug.getSelectedIndices().length+listaSer.getSelectedIndices().length==0)
        {
            return "El paquete debe incluir al menos un juguete o un servicio.";
        }
        if(listaJug.getSelectedIndices().length>10 || listaSer.getSelectedIndices().length>10)
        {
            return "Un paquete admite como máximo 10 juguetes y 10 servicios.";
        }
        return "";
    }

    //carga en el paquete los elementos seleccionados en las listas
    private void llenarPaquete(PaqueteColeccionable p)
    {
        int[] ij=listaJug.getSelectedIndices();
        for(int i=0;i<ij.length;i++)
        {
            Juguete j=tienda.getGj().obtener(codigoDe(listaJug,ij[i]));
            if(j!=null)
            {
                p.agregarJuguete(j);
            }
        }
        int[] is=listaSer.getSelectedIndices();
        for(int i=0;i<is.length;i++)
        {
            ServicioAdicional s=tienda.getGs().obtener(codigoDe(listaSer,is[i]));
            if(s!=null)
            {
                p.agregarServicio(s);
            }
        }
    }

    //indica si la selección de las listas coincide con el contenido actual del paquete
    private boolean mismoContenido(PaqueteColeccionable p)
    {
        int[] ij=listaJug.getSelectedIndices();
        int[] is=listaSer.getSelectedIndices();
        if(ij.length!=p.getCantJ() || is.length!=p.getCantS())
        {
            return false;
        }
        for(int i=0;i<ij.length;i++)
        {
            if(!p.incluyeJuguete(codigoDe(listaJug,ij[i])))
            {
                return false;
            }
        }
        for(int i=0;i<is.length;i++)
        {
            if(!p.incluyeServicio(codigoDe(listaSer,is[i])))
            {
                return false;
            }
        }
        return true;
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
        txtCodigo = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtPrecio = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        listaJug = new javax.swing.JList<>();
        jLabel5 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        listaSer = new javax.swing.JList<>();
        jScrollPane3 = new javax.swing.JScrollPane();
        tabla = new javax.swing.JTable();
        btnRegistrar = new javax.swing.JButton();
        btnModificar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnMenu = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Paquetes promocionales");

        jLabel1.setText("Código:");

        jLabel2.setText("Nombre:");

        jLabel3.setText("Precio promo. (S/):");

        jLabel4.setText("Juguetes incluidos (Ctrl + clic):");

        jScrollPane1.setViewportView(listaJug);

        jLabel5.setText("Servicios incluidos:");

        jScrollPane2.setViewportView(listaSer);

        tabla.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "Nombre", "Precio promo.", "Contenido"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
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

        jScrollPane3.setViewportView(tabla);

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
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(135, 135, 135)
                .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(135, 135, 135)
                .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(135, 135, 135)
                .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 290, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(330, 330, 330)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(330, 330, 330)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(610, 610, 610)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 515, javax.swing.GroupLayout.PREFERRED_SIZE))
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
                .addComponent(btnMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(0, 1150, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(60, 60, 60)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(60, 60, 60)
                .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(100, 100, 100)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(100, 100, 100)
                .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(140, 140, 140)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(165, 165, 165)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 215, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 340, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 365, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(395, 395, 395)
                .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(395, 395, 395)
                .addComponent(btnModificar, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(395, 395, 395)
                .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(395, 395, 395)
                .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(395, 395, 395)
                .addComponent(btnMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(0, 460, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 1150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(0, 1150, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 460, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(0, 460, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    //eventos (generados con doble clic en el diseñador):
    private void btnMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMenuActionPerformed
        dispose();
    }//GEN-LAST:event_btnMenuActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiar();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        String msg=validarCampos();
        if(!msg.equals(""))
        {
            JOptionPane.showMessageDialog(this,msg,"Datos incorrectos",JOptionPane.WARNING_MESSAGE);
            return;
        }
        PaqueteColeccionable p=new PaqueteColeccionable(txtCodigo.getText().trim().toUpperCase(),txtNombre.getText().trim(),
                Double.parseDouble(txtPrecio.getText().trim().replace(',','.')));
        llenarPaquete(p);
        int r=tienda.getGp().registrar(p);
        if(r==1)
        {
            JOptionPane.showMessageDialog(this,"Paquete registrado correctamente.");
            cargarTabla();
            limpiar();
        }
        if(r==0)
        {
            JOptionPane.showMessageDialog(this,"Se alcanzó la capacidad máxima de paquetes.","Error",JOptionPane.ERROR_MESSAGE);
        }
        if(r==-1)
        {
            JOptionPane.showMessageDialog(this,"Ya existe un paquete con el código "+p.getCodigo()+".","Código repetido",JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void btnModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarActionPerformed
        if(txtCodigo.isEnabled())
        {
            JOptionPane.showMessageDialog(this,"Seleccione un paquete de la tabla para modificarlo.","Aviso",JOptionPane.WARNING_MESSAGE);
            return;
        }
        String msg=validarCampos();
        if(!msg.equals(""))
        {
            JOptionPane.showMessageDialog(this,msg,"Datos incorrectos",JOptionPane.WARNING_MESSAGE);
            return;
        }
        String cod=txtCodigo.getText().trim();
        PaqueteColeccionable actual=tienda.getGp().obtener(cod);
        if(actual==null)
        {
            JOptionPane.showMessageDialog(this,"El paquete "+cod+" ya no existe.","Error",JOptionPane.ERROR_MESSAGE);
            cargarTabla();
            limpiar();
            return;
        }
        //el stock apartado depende del contenido: no se cambia si el paquete ya se usó en órdenes
        if(!mismoContenido(actual) && tienda.getGo().paqueteUsado(cod))
        {
            JOptionPane.showMessageDialog(this,"No se puede cambiar el contenido de "+cod+" porque ya figura en órdenes registradas.\n"
                    +"Solo puede modificar su nombre y su precio promocional.","Modificación no permitida",JOptionPane.ERROR_MESSAGE);
            return;
        }
        PaqueteColeccionable temp=new PaqueteColeccionable("TMP","TMP",1);
        llenarPaquete(temp);
        tienda.getGp().modificar(cod,txtNombre.getText().trim(),Double.parseDouble(txtPrecio.getText().trim().replace(',','.')),
                temp.getJuguetes(),temp.getCantJ(),temp.getServicios(),temp.getCantS());
        JOptionPane.showMessageDialog(this,"Paquete actualizado.");
        cargarTabla();
        limpiar();
    }//GEN-LAST:event_btnModificarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        if(txtCodigo.isEnabled())
        {
            JOptionPane.showMessageDialog(this,"Seleccione un paquete de la tabla para eliminarlo.","Aviso",JOptionPane.WARNING_MESSAGE);
            return;
        }
        String cod=txtCodigo.getText().trim();
        if(tienda.getGo().elementoEnOrdenActiva(cod))
        {
            JOptionPane.showMessageDialog(this,"No se puede eliminar "+cod+": está en una orden que aún no se cierra.","Eliminación no permitida",JOptionPane.ERROR_MESSAGE);
            return;
        }
        int c=JOptionPane.showConfirmDialog(this,"¿Eliminar el paquete "+cod+"?","Confirmar",JOptionPane.YES_NO_OPTION);
        if(c==JOptionPane.YES_OPTION)
        {
            tienda.getGp().eliminar(cod);
            JOptionPane.showMessageDialog(this,"Paquete eliminado.");
            cargarTabla();
            limpiar();
        }
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void tablaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tablaMouseClicked
        seleccionar();
    }//GEN-LAST:event_tablaMouseClicked

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnMenu;
    private javax.swing.JButton btnModificar;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JList<String> listaJug;
    private javax.swing.JList<String> listaSer;
    private javax.swing.JTable tabla;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtPrecio;
    // End of variables declaration//GEN-END:variables
}
