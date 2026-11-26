package vista;

import gestion.Tienda;
import java.awt.Font;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import modelo.Cliente;
import modelo.Empleado;
import modelo.Fecha;
import modelo.Juguete;
import modelo.LineaOrden;
import modelo.Orden;
import modelo.PaqueteColeccionable;
import modelo.ServicioAdicional;
import modelo.Vendible;

public class VentanaOrdenes extends javax.swing.JFrame
{
    //atributos privados:
    private Tienda tienda;
    private Empleado empleado;
    private LineaOrden[] carrito;
    private int cantCarrito;
    private DefaultTableModel modCarrito, modOrdenes;

    //constructor:
    public VentanaOrdenes(Tienda tienda, Empleado empleado)
    {
        initComponents();
        this.tienda=tienda;
        this.empleado=empleado;
        carrito=new LineaOrden[30];
        cantCarrito=0;
        setTitle("Órdenes de venta / apartados - "+empleado.getNombreCompleto()+" ("+empleado.getRol()+")");
        lblFechaRegistro.setText(Fecha.hoy().toString());
        txtEntrega.setText(Fecha.hoy().sumarDias(3).toString());
        lblTotales.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        txtDetalle.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12));
        modCarrito=(DefaultTableModel)tablaCarrito.getModel();
        modOrdenes=(DefaultTableModel)tablaOrdenes.getModel();
        int[] anchosCarrito={60,55,180,40,75,70};
        for(int i=0;i<anchosCarrito.length;i++)
        {
            tablaCarrito.getColumnModel().getColumn(i).setPreferredWidth(anchosCarrito[i]);
        }
        int[] anchosOrdenes={35,75,170,75,70,90,100,80,85};
        for(int i=0;i<anchosOrdenes.length;i++)
        {
            tablaOrdenes.getColumnModel().getColumn(i).setPreferredWidth(anchosOrdenes[i]);
        }
        //cada rol ve solo la pestaña y los botones que le corresponden
        if(!empleado.getRol().equals("Vendedor"))
        {
            pestanas.remove(panelNueva);
            btnConfirmar.setVisible(false);
            btnCancelar.setVisible(false);
        }
        if(!empleado.getRol().equals("Almacenero"))
        {
            btnPreparar.setVisible(false);
            btnFinalizar.setVisible(false);
        }
        actualizarVista();
        setLocationRelativeTo(null);
    }

    //métodos funcionales:
    private void actualizarVista()
    {
        if(cboCliente!=null)
        {
            cargarClientes();
            cargarItems();
            actualizarTotales();
        }
        cargarOrdenes();
    }

    private void cargarClientes()
    {
        String dniSel=null;
        int idx=cboCliente.getSelectedIndex();
        if(idx>=0 && idx<tienda.getGc().getCant())
        {
            dniSel=tienda.getGc().getLista()[idx].getDni();
        }
        cboCliente.removeAllItems();
        for(int i=0;i<tienda.getGc().getCant();i++)
        {
            Cliente c=tienda.getGc().getLista()[i];
            cboCliente.addItem(c.getDni()+" - "+c.getNombreCompleto()+" ("+c.getTipo()+")");
            if(c.getDni().equals(dniSel))
            {
                cboCliente.setSelectedIndex(i);
            }
        }
    }

    //llena el combo de elementos según el tipo elegido (juguete, servicio o paquete)
    private void cargarItems()
    {
        int sel=cboItem.getSelectedIndex();
        String tipo=cboTipoItem.getSelectedItem().toString();
        cboItem.removeAllItems();
        if(tipo.equals("Juguete"))
        {
            for(int i=0;i<tienda.getGj().getCant();i++)
            {
                Juguete j=tienda.getGj().getLista()[i];
                cboItem.addItem(j.getCodigo()+" - "+j.getNombre()+" | S/ "+String.format("%.2f",j.calcularPrecioVenta())+" | "+j.getEstado()+" ("+j.getStock()+")");
            }
        }
        if(tipo.equals("Servicio"))
        {
            for(int i=0;i<tienda.getGs().getCant();i++)
            {
                ServicioAdicional s=tienda.getGs().getLista()[i];
                cboItem.addItem(s.getCodigo()+" - "+s.getNombre()+" | S/ "+String.format("%.2f",s.getPrecioUnit())+" | stock "+s.getStock());
            }
        }
        if(tipo.equals("Paquete"))
        {
            for(int i=0;i<tienda.getGp().getCant();i++)
            {
                PaqueteColeccionable pq=tienda.getGp().getLista()[i];
                cboItem.addItem(pq.getCodigo()+" - "+pq.getNombre()+" | S/ "+String.format("%.2f",pq.getPrecioPromo())+" | "+pq.listarContenido());
            }
        }
        if(sel>=0 && sel<cboItem.getItemCount())
        {
            cboItem.setSelectedIndex(sel);
        }
    }

    //devuelve el elemento elegido en el combo (o null)
    private Vendible itemElegido()
    {
        int i=cboItem.getSelectedIndex();
        if(i<0)
        {
            return null;
        }
        String tipo=cboTipoItem.getSelectedItem().toString();
        if(tipo.equals("Juguete"))
        {
            return tienda.getGj().getLista()[i];
        }
        if(tipo.equals("Servicio"))
        {
            return tienda.getGs().getLista()[i];
        }
        return tienda.getGp().getLista()[i];
    }

    private Cliente clienteElegido()
    {
        int i=cboCliente.getSelectedIndex();
        if(i<0 || i>=tienda.getGc().getCant())
        {
            return null;
        }
        return tienda.getGc().getLista()[i];
    }

    private void cargarCarrito()
    {
        modCarrito.setRowCount(0);
        for(int i=0;i<cantCarrito;i++)
        {
            LineaOrden l=carrito[i];
            Object[] fila={l.getTipoItem(),l.getItem().getCodigo(),l.getItem().getNombre(),l.getCantidad(),
                           String.format("%.2f",l.getPrecioUnit()),String.format("%.2f",l.subtotal())};
            modCarrito.addRow(fila);
        }
        actualizarTotales();
    }

    //calcula los importes con una orden temporal (solo para mostrarlos)
    private void actualizarTotales()
    {
        Cliente c=clienteElegido();
        if(c==null)
        {
            lblTotales.setText(" ");
            return;
        }
        Orden t=new Orden(0,c,empleado,"Venta",cboEntrega.getSelectedItem().toString(),Fecha.hoy(),Fecha.hoy(),"Boleta","","");
        for(int i=0;i<cantCarrito;i++)
        {
            t.agregarLinea(carrito[i]);
        }
        lblTotales.setText("<html>Juguetes: S/ "+String.format("%.2f",t.subtotalJuguetes())
            +"&nbsp;&nbsp; Descuento ("+(int)Math.round(t.getPorcDescuento()*100)+"%): -S/ "+String.format("%.2f",t.descuento())
            +"&nbsp;&nbsp; Servicios: S/ "+String.format("%.2f",t.subtotalServicios())
            +"<br>Paquetes: S/ "+String.format("%.2f",t.subtotalPaquetes())+"&nbsp;&nbsp; Envío: S/ "+String.format("%.2f",t.cargoEnvio())
            +"&nbsp;&nbsp; Subtotal: S/ "+String.format("%.2f",t.subtotal())+"&nbsp;&nbsp; IGV (18%): S/ "+String.format("%.2f",t.igv())
            +"<br><b>TOTAL: S/ "+String.format("%.2f",t.total())+"&nbsp;&nbsp; Adelanto (50%): S/ "+String.format("%.2f",t.adelantoRequerido())+"</b></html>");
    }

    private void cargarOrdenes()
    {
        int numSel=-1;
        if(tablaOrdenes.getSelectedRow()!=-1)
        {
            numSel=Integer.parseInt(tablaOrdenes.getValueAt(tablaOrdenes.getSelectedRow(),0).toString());
        }
        modOrdenes.setRowCount(0);
        //las órdenes más recientes primero
        for(int i=tienda.getGo().getCant()-1;i>=0;i--)
        {
            Orden o=tienda.getGo().getLista()[i];
            Object[] fila={o.getNumero(),o.getFechaRegistro().toString(),o.getCliente().getNombreCompleto(),o.getModalidad(),
                           o.getTipoEntrega(),o.getFechaEntrega().toString(),o.getEstado(),String.format("%.2f",o.total()),
                           String.format("%.2f",o.getAdelanto())};
            modOrdenes.addRow(fila);
        }
        if(numSel!=-1)
        {
            for(int i=0;i<modOrdenes.getRowCount();i++)
            {
                if(Integer.parseInt(modOrdenes.getValueAt(i,0).toString())==numSel)
                {
                    tablaOrdenes.setRowSelectionInterval(i,i);
                }
            }
        }
        mostrarDetalle();
    }

    private Orden ordenElegida()
    {
        int f=tablaOrdenes.getSelectedRow();
        if(f==-1)
        {
            return null;
        }
        return tienda.getGo().obtener(Integer.parseInt(tablaOrdenes.getValueAt(f,0).toString()));
    }

    private void mostrarDetalle()
    {
        Orden o=ordenElegida();
        if(o==null)
        {
            txtDetalle.setText("Seleccione una orden de la tabla para ver su detalle e historial.");
        }
        else
        {
            txtDetalle.setText(o.imprimir());
            txtDetalle.setCaretPosition(0);
        }
    }

    //muestra un texto largo (comprobante) en un cuadro de diálogo
    private void mostrarTexto(String titulo, String texto)
    {
        JTextArea ta=new JTextArea(texto);
        ta.setEditable(false);
        ta.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12));
        JScrollPane sp=new JScrollPane(ta);
        sp.setPreferredSize(new java.awt.Dimension(440,440));
        JOptionPane.showMessageDialog(this,sp,titulo,JOptionPane.PLAIN_MESSAGE);
    }

    private void vaciarFormulario()
    {
        cantCarrito=0;
        carrito=new LineaOrden[30];
        cargarCarrito();
        txtEntrega.setText(Fecha.hoy().sumarDias(3).toString());
        cboComp.setSelectedIndex(0);
        txtRuc.setText("");
        txtRazon.setText("");
    }

    //pasos comunes después de cambiar el estado de una orden
    private void refrescar()
    {
        cargarOrdenes();
        if(cboCliente!=null)
        {
            cargarItems();
        }
    }

    //cambia el estado de la orden elegida según el botón pulsado
    private void gestionarOrden(Object o)
    {
        Fecha hoy=Fecha.hoy();
        Orden ord=ordenElegida();
        if(ord==null)
        {
            JOptionPane.showMessageDialog(this,"Seleccione una orden de la tabla.","Aviso",JOptionPane.WARNING_MESSAGE);
            return;
        }
        int num=ord.getNumero();
        String msg="";
        if(o==btnComprobante)
        {
            if(ord.getComprobante()==null)
            {
                JOptionPane.showMessageDialog(this,"La orden N° "+num+" aún no tiene comprobante (se emite al finalizar).","Sin comprobante",JOptionPane.INFORMATION_MESSAGE);
            }
            else
            {
                mostrarTexto(ord.getComprobante().getTipo()+" "+ord.getComprobante().getNumeroCompleto(),ord.getComprobante().imprimir());
            }
            return;
        }
        //una orden Cancelada o Finalizada ya no se puede modificar
        if(ord.estaCerrada())
        {
            JOptionPane.showMessageDialog(this,"La orden N° "+num+" está "+ord.getEstado()+" y ya no puede modificarse.","Operación no permitida",JOptionPane.ERROR_MESSAGE);
            return;
        }
        if(o==btnConfirmar)
        {
            int r=JOptionPane.showConfirmDialog(this,"¿Registrar el pago del adelanto del 50% (S/ "+String.format("%.2f",ord.adelantoRequerido())
                    +") de la orden N° "+num+"?","Confirmar orden",JOptionPane.YES_NO_OPTION);
            if(r!=JOptionPane.YES_OPTION)
            {
                return;
            }
            msg=tienda.getGo().confirmar(num,empleado,hoy);
            if(msg.equals(""))
            {
                JOptionPane.showMessageDialog(this,"Orden N° "+num+" confirmada. Adelanto registrado: S/ "+String.format("%.2f",ord.getAdelanto()));
            }
        }
        if(o==btnPreparar)
        {
            msg=tienda.getGo().preparar(num,empleado,hoy);
            if(msg.equals(""))
            {
                JOptionPane.showMessageDialog(this,"Orden N° "+num+" en preparación. Los productos fueron verificados y empaquetados.");
            }
        }
        if(o==btnFinalizar)
        {
            int r=JOptionPane.showConfirmDialog(this,"¿Registrar la entrega de la orden N° "+num+" al cliente?\nSe emitirá la "
                    +ord.getTipoComprobante().toLowerCase()+" con el cálculo final.","Finalizar orden",JOptionPane.YES_NO_OPTION);
            if(r!=JOptionPane.YES_OPTION)
            {
                return;
            }
            msg=tienda.getGo().finalizar(num,empleado,hoy);
            if(msg.equals(""))
            {
                mostrarTexto("Comprobante emitido - "+ord.getComprobante().getNumeroCompleto(),ord.getComprobante().imprimir());
            }
        }
        if(o==btnCancelar)
        {
            String regla;
            if(ord.getFechaEntrega().diferenciaDias(hoy)>=1)
            {
                regla="Faltan 24 horas o más para la entrega: se devolverá el adelanto.";
            }
            else
            {
                regla="Faltan menos de 24 horas para la entrega: el adelanto (si existe) queda retenido.";
            }
            int r=JOptionPane.showConfirmDialog(this,"¿Cancelar la orden N° "+num+"?\n"+regla,"Cancelar orden",JOptionPane.YES_NO_OPTION);
            if(r!=JOptionPane.YES_OPTION)
            {
                return;
            }
            msg=tienda.getGo().cancelar(num,empleado,hoy);
            if(msg.equals(""))
            {
                String t="Orden N° "+num+" cancelada.";
                if(ord.getAdelantoDevuelto()>0)
                {
                    t+="\nAdelanto devuelto: S/ "+String.format("%.2f",ord.getAdelantoDevuelto());
                }
                if(ord.getAdelantoRetenido()>0)
                {
                    t+="\nAdelanto retenido por gastos administrativos: S/ "+String.format("%.2f",ord.getAdelantoRetenido());
                }
                JOptionPane.showMessageDialog(this,t);
            }
        }
        if(!msg.equals(""))
        {
            JOptionPane.showMessageDialog(this,msg,"Operación no permitida",JOptionPane.ERROR_MESSAGE);
        }
        refrescar();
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
        pestanas = new javax.swing.JTabbedPane();
        panelNueva = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        cboCliente = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        cboModalidad = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        cboEntrega = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        lblFechaRegistro = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtEntrega = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        cboComp = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        txtRuc = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        txtRazon = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        cboTipoItem = new javax.swing.JComboBox<>();
        jLabel10 = new javax.swing.JLabel();
        cboItem = new javax.swing.JComboBox<>();
        jLabel11 = new javax.swing.JLabel();
        txtCant = new javax.swing.JTextField();
        btnAgregar = new javax.swing.JButton();
        btnQuitar = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablaCarrito = new javax.swing.JTable();
        lblTotales = new javax.swing.JLabel();
        btnRegistrar = new javax.swing.JButton();
        btnVaciar = new javax.swing.JButton();
        btnMenu1 = new javax.swing.JButton();
        panelGestion = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tablaOrdenes = new javax.swing.JTable();
        jScrollPane3 = new javax.swing.JScrollPane();
        txtDetalle = new javax.swing.JTextArea();
        btnConfirmar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();
        btnPreparar = new javax.swing.JButton();
        btnFinalizar = new javax.swing.JButton();
        btnComprobante = new javax.swing.JButton();
        btnActualizar = new javax.swing.JButton();
        btnMenu2 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Órdenes de venta / apartados");
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowActivated(java.awt.event.WindowEvent evt) {
                formWindowActivated(evt);
            }
        });

        jLabel1.setText("Cliente titular:");

        cboCliente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboClienteActionPerformed(evt);
            }
        });

        jLabel2.setText("Modalidad:");

        cboModalidad.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Venta", "Apartado" }));

        jLabel3.setText("Tipo de entrega:");

        cboEntrega.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tienda", "Delivery" }));
        cboEntrega.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboEntregaActionPerformed(evt);
            }
        });

        jLabel4.setText("Fecha registro:");

        lblFechaRegistro.setText("-");

        jLabel5.setText("Fecha entrega:");

        jLabel6.setText("Comprobante:");

        cboComp.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Boleta", "Factura" }));
        cboComp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboCompActionPerformed(evt);
            }
        });

        jLabel7.setText("RUC:");

        txtRuc.setEnabled(false);

        jLabel8.setText("Razón social:");

        txtRazon.setEnabled(false);

        jLabel9.setText("Tipo de elemento:");

        cboTipoItem.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Juguete", "Servicio", "Paquete" }));
        cboTipoItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboTipoItemActionPerformed(evt);
            }
        });

        jLabel10.setText("Elemento:");

        jLabel11.setText("Cantidad:");

        txtCant.setText("1");

        btnAgregar.setText("Agregar");
        btnAgregar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAgregarActionPerformed(evt);
            }
        });

        btnQuitar.setText("Quitar");
        btnQuitar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQuitarActionPerformed(evt);
            }
        });

        tablaCarrito.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Tipo", "Código", "Nombre", "Cant.", "Precio unit.", "Subtotal"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });

        jScrollPane1.setViewportView(tablaCarrito);

        lblTotales.setText(" ");

        btnRegistrar.setText("Registrar orden");
        btnRegistrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarActionPerformed(evt);
            }
        });

        btnVaciar.setText("Vaciar");
        btnVaciar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVaciarActionPerformed(evt);
            }
        });

        btnMenu1.setText("Menú");
        btnMenu1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMenu1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelNuevaLayout = new javax.swing.GroupLayout(panelNueva);
        panelNueva.setLayout(panelNuevaLayout);
        panelNuevaLayout.setHorizontalGroup(
            panelNuevaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(130, 130, 130)
                .addComponent(cboCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 290, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(130, 130, 130)
                .addComponent(cboModalidad, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(130, 130, 130)
                .addComponent(cboEntrega, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(130, 130, 130)
                .addComponent(lblFechaRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(130, 130, 130)
                .addComponent(txtEntrega, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(130, 130, 130)
                .addComponent(cboComp, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(130, 130, 130)
                .addComponent(txtRuc, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(130, 130, 130)
                .addComponent(txtRazon, javax.swing.GroupLayout.PREFERRED_SIZE, 290, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(130, 130, 130)
                .addComponent(cboTipoItem, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(130, 130, 130)
                .addComponent(cboItem, javax.swing.GroupLayout.PREFERRED_SIZE, 290, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(130, 130, 130)
                .addComponent(txtCant, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(190, 190, 190)
                .addComponent(btnAgregar, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(310, 310, 310)
                .addComponent(btnQuitar, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(440, 440, 440)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 545, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(440, 440, 440)
                .addComponent(lblTotales, javax.swing.GroupLayout.PREFERRED_SIZE, 545, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(440, 440, 440)
                .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(590, 590, 590)
                .addComponent(btnVaciar, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(690, 690, 690)
                .addComponent(btnMenu1, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(0, 1000, Short.MAX_VALUE)
        );
        panelNuevaLayout.setVerticalGroup(
            panelNuevaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(cboCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(47, 47, 47)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(47, 47, 47)
                .addComponent(cboModalidad, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(79, 79, 79)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(79, 79, 79)
                .addComponent(cboEntrega, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(111, 111, 111)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(111, 111, 111)
                .addComponent(lblFechaRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(143, 143, 143)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(143, 143, 143)
                .addComponent(txtEntrega, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(175, 175, 175)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(175, 175, 175)
                .addComponent(cboComp, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(207, 207, 207)
                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(207, 207, 207)
                .addComponent(txtRuc, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(239, 239, 239)
                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(239, 239, 239)
                .addComponent(txtRazon, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(285, 285, 285)
                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(285, 285, 285)
                .addComponent(cboTipoItem, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(317, 317, 317)
                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(317, 317, 317)
                .addComponent(cboItem, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(349, 349, 349)
                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(349, 349, 349)
                .addComponent(txtCant, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(348, 348, 348)
                .addComponent(btnAgregar, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(348, 348, 348)
                .addComponent(btnQuitar, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 420, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(445, 445, 445)
                .addComponent(lblTotales, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(540, 540, 540)
                .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(540, 540, 540)
                .addComponent(btnVaciar, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelNuevaLayout.createSequentialGroup()
                .addGap(540, 540, 540)
                .addComponent(btnMenu1, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(0, 590, Short.MAX_VALUE)
        );

        pestanas.addTab("Nueva orden", panelNueva);

        tablaOrdenes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "N°", "Registro", "Cliente", "Modalidad", "Entrega", "Fecha entrega", "Estado", "Total (S/)", "Adelanto (S/)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tablaOrdenes.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tablaOrdenesMouseClicked(evt);
            }
        });

        jScrollPane2.setViewportView(tablaOrdenes);

        txtDetalle.setEditable(false);

        jScrollPane3.setViewportView(txtDetalle);

        btnConfirmar.setText("Confirmar (adelanto 50%)");
        btnConfirmar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConfirmarActionPerformed(evt);
            }
        });

        btnCancelar.setText("Cancelar orden");
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });

        btnPreparar.setText("Registrar preparación");
        btnPreparar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrepararActionPerformed(evt);
            }
        });

        btnFinalizar.setText("Registrar entrega");
        btnFinalizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFinalizarActionPerformed(evt);
            }
        });

        btnComprobante.setText("Ver comprobante");
        btnComprobante.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnComprobanteActionPerformed(evt);
            }
        });

        btnActualizar.setText("Actualizar");
        btnActualizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnActualizarActionPerformed(evt);
            }
        });

        btnMenu2.setText("Menú");
        btnMenu2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMenu2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelGestionLayout = new javax.swing.GroupLayout(panelGestion);
        panelGestion.setLayout(panelGestionLayout);
        panelGestionLayout.setHorizontalGroup(
            panelGestionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelGestionLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 970, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelGestionLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 970, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelGestionLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(btnConfirmar, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelGestionLayout.createSequentialGroup()
                .addGap(215, 215, 215)
                .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelGestionLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(btnPreparar, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelGestionLayout.createSequentialGroup()
                .addGap(195, 195, 195)
                .addComponent(btnFinalizar, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelGestionLayout.createSequentialGroup()
                .addGap(355, 355, 355)
                .addComponent(btnComprobante, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelGestionLayout.createSequentialGroup()
                .addGap(505, 505, 505)
                .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelGestionLayout.createSequentialGroup()
                .addGap(615, 615, 615)
                .addComponent(btnMenu2, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(0, 1000, Short.MAX_VALUE)
        );
        panelGestionLayout.setVerticalGroup(
            panelGestionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelGestionLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelGestionLayout.createSequentialGroup()
                .addGap(285, 285, 285)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelGestionLayout.createSequentialGroup()
                .addGap(540, 540, 540)
                .addComponent(btnConfirmar, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelGestionLayout.createSequentialGroup()
                .addGap(540, 540, 540)
                .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelGestionLayout.createSequentialGroup()
                .addGap(540, 540, 540)
                .addComponent(btnPreparar, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelGestionLayout.createSequentialGroup()
                .addGap(540, 540, 540)
                .addComponent(btnFinalizar, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelGestionLayout.createSequentialGroup()
                .addGap(540, 540, 540)
                .addComponent(btnComprobante, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelGestionLayout.createSequentialGroup()
                .addGap(540, 540, 540)
                .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(panelGestionLayout.createSequentialGroup()
                .addGap(540, 540, 540)
                .addComponent(btnMenu2, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(0, 590, Short.MAX_VALUE)
        );

        pestanas.addTab("Gestión de órdenes", panelGestion);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(pestanas, javax.swing.GroupLayout.PREFERRED_SIZE, 1010, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(0, 1010, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(pestanas, javax.swing.GroupLayout.PREFERRED_SIZE, 643, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(0, 643, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 1010, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(0, 1010, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 643, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(0, 643, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    //eventos (generados con doble clic en el diseñador):
    private void btnMenu1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMenu1ActionPerformed
        dispose();
    }//GEN-LAST:event_btnMenu1ActionPerformed

    private void btnMenu2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMenu2ActionPerformed
        dispose();
    }//GEN-LAST:event_btnMenu2ActionPerformed

    private void cboTipoItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboTipoItemActionPerformed
        cboItem.setSelectedIndex(-1);
        cargarItems();
    }//GEN-LAST:event_cboTipoItemActionPerformed

    private void cboCompActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboCompActionPerformed
        boolean fac=cboComp.getSelectedItem().toString().equals("Factura");
        txtRuc.setEnabled(fac);
        txtRazon.setEnabled(fac);
    }//GEN-LAST:event_cboCompActionPerformed

    private void cboClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboClienteActionPerformed
        actualizarTotales();
    }//GEN-LAST:event_cboClienteActionPerformed

    private void cboEntregaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboEntregaActionPerformed
        actualizarTotales();
    }//GEN-LAST:event_cboEntregaActionPerformed

    private void btnVaciarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVaciarActionPerformed
        vaciarFormulario();
    }//GEN-LAST:event_btnVaciarActionPerformed

    private void btnAgregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarActionPerformed
        Vendible v=itemElegido();
        if(v==null)
        {
            JOptionPane.showMessageDialog(this,"Seleccione un elemento para agregar.","Aviso",JOptionPane.WARNING_MESSAGE);
            return;
        }
        int cant;
        try
        {
            cant=Integer.parseInt(txtCant.getText().trim());
        }
        catch(NumberFormatException ex)
        {
            JOptionPane.showMessageDialog(this,"La cantidad debe ser un número entero.","Dato incorrecto",JOptionPane.WARNING_MESSAGE);
            return;
        }
        if(cant<=0)
        {
            JOptionPane.showMessageDialog(this,"La cantidad debe ser mayor a 0.","Dato incorrecto",JOptionPane.WARNING_MESSAGE);
            return;
        }
        if(cantCarrito>=carrito.length)
        {
            JOptionPane.showMessageDialog(this,"La orden admite como máximo 30 elementos.","Aviso",JOptionPane.WARNING_MESSAGE);
            return;
        }
        carrito[cantCarrito]=new LineaOrden(v,cant);
        cantCarrito++;
        cargarCarrito();
    }//GEN-LAST:event_btnAgregarActionPerformed

    private void btnQuitarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuitarActionPerformed
        int f=tablaCarrito.getSelectedRow();
        if(f==-1)
        {
            JOptionPane.showMessageDialog(this,"Seleccione en la tabla el elemento que desea quitar.","Aviso",JOptionPane.WARNING_MESSAGE);
            return;
        }
        for(int i=f;i<cantCarrito-1;i++)
        {
            carrito[i]=carrito[i+1];
        }
        carrito[cantCarrito-1]=null;
        cantCarrito--;
        cargarCarrito();
    }//GEN-LAST:event_btnQuitarActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        Fecha hoy=Fecha.hoy();
        Cliente c=clienteElegido();
        String comp=cboComp.getSelectedItem().toString();
        String msg=tienda.getGo().validar(c,hoy,txtEntrega.getText(),comp,txtRuc.getText(),txtRazon.getText(),carrito,cantCarrito);
        if(!msg.equals(""))
        {
            JOptionPane.showMessageDialog(this,msg,"Orden rechazada",JOptionPane.ERROR_MESSAGE);
            return;
        }
        Orden nueva=tienda.getGo().crear(c,empleado,cboModalidad.getSelectedItem().toString(),cboEntrega.getSelectedItem().toString(),
                hoy,Fecha.leer(txtEntrega.getText()),comp,txtRuc.getText(),txtRazon.getText(),carrito,cantCarrito);
        JOptionPane.showMessageDialog(this,"Orden N° "+nueva.getNumero()+" registrada en estado Pendiente.\nTotal estimado: S/ "
                +String.format("%.2f",nueva.total())+"\nAdelanto a cobrar al confirmar (50%): S/ "+String.format("%.2f",nueva.adelantoRequerido()));
        vaciarFormulario();
        refrescar();
        pestanas.setSelectedIndex(1);
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        refrescar();
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnConfirmarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfirmarActionPerformed
        gestionarOrden(btnConfirmar);
    }//GEN-LAST:event_btnConfirmarActionPerformed

    private void btnPrepararActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrepararActionPerformed
        gestionarOrden(btnPreparar);
    }//GEN-LAST:event_btnPrepararActionPerformed

    private void btnFinalizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFinalizarActionPerformed
        gestionarOrden(btnFinalizar);
    }//GEN-LAST:event_btnFinalizarActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        gestionarOrden(btnCancelar);
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void btnComprobanteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnComprobanteActionPerformed
        gestionarOrden(btnComprobante);
    }//GEN-LAST:event_btnComprobanteActionPerformed

    private void tablaOrdenesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tablaOrdenesMouseClicked
        mostrarDetalle();
    }//GEN-LAST:event_tablaOrdenesMouseClicked

    private void formWindowActivated(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowActivated
        //al volver a la ventana se recargan los datos
        actualizarVista();
    }//GEN-LAST:event_formWindowActivated

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnAgregar;
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnComprobante;
    private javax.swing.JButton btnConfirmar;
    private javax.swing.JButton btnFinalizar;
    private javax.swing.JButton btnMenu1;
    private javax.swing.JButton btnMenu2;
    private javax.swing.JButton btnPreparar;
    private javax.swing.JButton btnQuitar;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JButton btnVaciar;
    private javax.swing.JComboBox<String> cboCliente;
    private javax.swing.JComboBox<String> cboComp;
    private javax.swing.JComboBox<String> cboEntrega;
    private javax.swing.JComboBox<String> cboItem;
    private javax.swing.JComboBox<String> cboModalidad;
    private javax.swing.JComboBox<String> cboTipoItem;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JLabel lblFechaRegistro;
    private javax.swing.JLabel lblTotales;
    private javax.swing.JPanel panelGestion;
    private javax.swing.JPanel panelNueva;
    private javax.swing.JTabbedPane pestanas;
    private javax.swing.JTable tablaCarrito;
    private javax.swing.JTable tablaOrdenes;
    private javax.swing.JTextField txtCant;
    private javax.swing.JTextArea txtDetalle;
    private javax.swing.JTextField txtEntrega;
    private javax.swing.JTextField txtRazon;
    private javax.swing.JTextField txtRuc;
    // End of variables declaration//GEN-END:variables
}
