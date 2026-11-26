package modelo;

public class Orden implements Imprimible
{
    //constantes de estado:
    public static final String PENDIENTE="Pendiente";
    public static final String CONFIRMADA="Confirmada";
    public static final String PREPARACION="En Preparación";
    public static final String FINALIZADA="Finalizada";
    public static final String CANCELADA="Cancelada";
    //constantes de cálculo:
    public static final double IGV=0.18;
    public static final double CARGO_ENVIO=15.0;
    public static final double PORC_ADELANTO=0.50;

    //atributos privados:
    private int numero, cantLineas, cantHist;
    private Cliente cliente;
    private Empleado vendedor, almacenero;
    private String modalidad, tipoEntrega, estado, tipoComprobante, ruc, razonSocial;
    private Fecha fechaRegistro, fechaEntrega, fechaCierre;
    private double porcDescuento, adelanto, adelantoDevuelto, adelantoRetenido;
    private boolean juguetesVendidos;
    private LineaOrden[] lineas;
    private CambioEstado[] historial;
    private Comprobante comprobante;

    //constructor:
    public Orden(int numero, Cliente cliente, Empleado vendedor, String modalidad, String tipoEntrega,
                 Fecha fechaRegistro, Fecha fechaEntrega, String tipoComprobante, String ruc, String razonSocial)
    {
        this.numero=numero;
        this.cliente=cliente;
        this.vendedor=vendedor;
        this.modalidad=modalidad;
        this.tipoEntrega=tipoEntrega;
        this.fechaRegistro=fechaRegistro;
        this.fechaEntrega=fechaEntrega;
        this.tipoComprobante=tipoComprobante;
        this.ruc=ruc;
        this.razonSocial=razonSocial;
        //el descuento se obtiene de forma polimórfica según el tipo de cliente
        this.porcDescuento=cliente.getDescuento();
        estado=PENDIENTE;
        lineas=new LineaOrden[30];
        historial=new CambioEstado[20];
        cantLineas=0;
        cantHist=0;
        adelanto=0;
        juguetesVendidos=false;
    }

    //métodos funcionales:
    public static double redondear(double x)
    {
        return Math.round(x*100)/100.0;
    }

    public void agregarLinea(LineaOrden l)
    {
        lineas[cantLineas]=l;
        cantLineas++;
    }

    public void registrarCambio(Fecha f, String nuevoEstado, String usuario, String detalle)
    {
        estado=nuevoEstado;
        historial[cantHist]=new CambioEstado(f,nuevoEstado,usuario,detalle);
        cantHist++;
    }

    public boolean estaCerrada()
    {
        return estado.equals(FINALIZADA) || estado.equals(CANCELADA);
    }

    public double subtotalJuguetes()
    {
        double s=0;
        for(int i=0;i<cantLineas;i++)
        {
            if(lineas[i].getItem() instanceof Juguete)
            {
                s+=lineas[i].subtotal();
            }
        }
        return redondear(s);
    }

    public double descuento()
    {
        return redondear(subtotalJuguetes()*porcDescuento);
    }

    public double subtotalServicios()
    {
        double s=0;
        for(int i=0;i<cantLineas;i++)
        {
            if(lineas[i].getItem() instanceof ServicioAdicional)
            {
                s+=lineas[i].subtotal();
            }
        }
        return redondear(s);
    }

    public double subtotalPaquetes()
    {
        double s=0;
        for(int i=0;i<cantLineas;i++)
        {
            if(lineas[i].getItem() instanceof PaqueteColeccionable)
            {
                s+=lineas[i].subtotal();
            }
        }
        return redondear(s);
    }

    public double cargoEnvio()
    {
        if(tipoEntrega.equals("Delivery"))
        {
            return CARGO_ENVIO;
        }
        return 0;
    }

    //valor de venta (sin IGV)
    public double subtotal()
    {
        return redondear(subtotalJuguetes()-descuento()+subtotalServicios()+subtotalPaquetes()+cargoEnvio());
    }

    public double igv()
    {
        return redondear(subtotal()*IGV);
    }

    public double total()
    {
        return redondear(subtotal()+igv());
    }

    public double adelantoRequerido()
    {
        return redondear(total()*PORC_ADELANTO);
    }

    public int cantPaquetes()
    {
        int c=0;
        for(int i=0;i<cantLineas;i++)
        {
            if(lineas[i].getItem() instanceof PaqueteColeccionable)
            {
                c+=lineas[i].getCantidad();
            }
        }
        return c;
    }

    //unidades de un juguete incluidas en la orden (sueltas o dentro de paquetes)
    public int unidadesDe(Juguete j)
    {
        int u=0;
        for(int i=0;i<cantLineas;i++)
        {
            Vendible v=lineas[i].getItem();
            if(v instanceof Juguete)
            {
                if(((Juguete)v).getCodigo().equals(j.getCodigo()))
                {
                    u+=lineas[i].getCantidad();
                }
            }
            if(v instanceof PaqueteColeccionable)
            {
                PaqueteColeccionable p=(PaqueteColeccionable)v;
                if(p.incluyeJuguete(j.getCodigo()))
                {
                    u+=lineas[i].getCantidad();
                }
            }
        }
        return u;
    }

    //unidades de juguetes de una categoría incluidas en la orden
    public int unidadesCategoria(String categoria)
    {
        int u=0;
        for(int i=0;i<cantLineas;i++)
        {
            Vendible v=lineas[i].getItem();
            if(v instanceof Juguete)
            {
                if(((Juguete)v).getCategoria().equals(categoria))
                {
                    u+=lineas[i].getCantidad();
                }
            }
            if(v instanceof PaqueteColeccionable)
            {
                PaqueteColeccionable p=(PaqueteColeccionable)v;
                for(int k=0;k<p.getCantJ();k++)
                {
                    if(p.getJuguetes()[k].getCategoria().equals(categoria))
                    {
                        u+=lineas[i].getCantidad();
                    }
                }
            }
        }
        return u;
    }

    //estado que tenía la orden en una fecha (null si todavía no existía)
    public String estadoEn(Fecha d)
    {
        String e=null;
        for(int i=0;i<cantHist;i++)
        {
            if(historial[i].getFecha().compararCon(d)<=0)
            {
                e=historial[i].getEstado();
            }
        }
        return e;
    }

    //indica si en esa fecha los juguetes de la orden ya figuraban como vendidos
    //(una Venta se marca como vendida al prepararse; un Apartado, al finalizarse)
    public boolean estaVendidaEn(Fecha d)
    {
        String e=estadoEn(d);
        if(e==null)
        {
            return false;
        }
        if(e.equals(FINALIZADA))
        {
            return true;
        }
        return e.equals(PREPARACION) && modalidad.equals("Venta");
    }

    //fecha del último cambio hacia un estado (null si nunca estuvo en ese estado)
    public Fecha fechaDeEstado(String est)
    {
        Fecha f=null;
        for(int i=0;i<cantHist;i++)
        {
            if(historial[i].getEstado().equals(est))
            {
                f=historial[i].getFecha();
            }
        }
        return f;
    }

    //sobreescritura del método de la interfaz:
    @Override
    public String imprimir()
    {
        String t="ORDEN N° "+numero+"  -  Estado: "+estado+"\n";
        t+="Cliente: "+cliente.getNombreCompleto()+" (DNI "+cliente.getDni()+", "+cliente.getTipo()+")\n";
        t+="Vendedor: "+vendedor.getNombreCompleto();
        if(almacenero!=null)
        {
            t+="   Almacenero: "+almacenero.getNombreCompleto();
        }
        t+="\nModalidad: "+modalidad+"   Entrega: "+tipoEntrega+"   Comprobante: "+tipoComprobante+"\n";
        t+="Registro: "+fechaRegistro+"   Entrega programada: "+fechaEntrega+"\n";
        t+="\nDetalle:\n";
        for(int i=0;i<cantLineas;i++)
        {
            LineaOrden l=lineas[i];
            t+="  ["+l.getTipoItem()+"] "+l.getItem().getCodigo()+" "+l.getItem().getNombre()+" x"+l.getCantidad()
               +"  S/ "+String.format("%.2f",l.getPrecioUnit())+" = S/ "+String.format("%.2f",l.subtotal())+"\n";
        }
        t+="\nTotal estimado (con IGV): S/ "+String.format("%.2f",total());
        t+="\nAdelanto registrado: S/ "+String.format("%.2f",adelanto);
        if(adelantoDevuelto>0)
        {
            t+="  (devuelto S/ "+String.format("%.2f",adelantoDevuelto)+")";
        }
        if(adelantoRetenido>0)
        {
            t+="  (retenido por gastos administrativos)";
        }
        t+="\n\nHistorial de cambios:\n";
        for(int i=0;i<cantHist;i++)
        {
            t+="  "+historial[i].getFecha()+"  "+historial[i].getEstado()+"  ["+historial[i].getUsuario()+"]  "+historial[i].getDetalle()+"\n";
        }
        return t;
    }

    //métodos de acceso:
    public int getNumero()
    {
        return numero;
    }

    public Cliente getCliente()
    {
        return cliente;
    }

    public void setCliente(Cliente cliente)
    {
        this.cliente=cliente;
    }

    public Empleado getVendedor()
    {
        return vendedor;
    }

    public Empleado getAlmacenero()
    {
        return almacenero;
    }

    public void setAlmacenero(Empleado almacenero)
    {
        this.almacenero=almacenero;
    }

    public String getModalidad()
    {
        return modalidad;
    }

    public String getTipoEntrega()
    {
        return tipoEntrega;
    }

    public String getEstado()
    {
        return estado;
    }

    public String getTipoComprobante()
    {
        return tipoComprobante;
    }

    public String getRuc()
    {
        return ruc;
    }

    public String getRazonSocial()
    {
        return razonSocial;
    }

    public Fecha getFechaRegistro()
    {
        return fechaRegistro;
    }

    public Fecha getFechaEntrega()
    {
        return fechaEntrega;
    }

    public Fecha getFechaCierre()
    {
        return fechaCierre;
    }

    public void setFechaCierre(Fecha fechaCierre)
    {
        this.fechaCierre=fechaCierre;
    }

    public double getPorcDescuento()
    {
        return porcDescuento;
    }

    public double getAdelanto()
    {
        return adelanto;
    }

    public void setAdelanto(double adelanto)
    {
        this.adelanto=adelanto;
    }

    public double getAdelantoDevuelto()
    {
        return adelantoDevuelto;
    }

    public void setAdelantoDevuelto(double adelantoDevuelto)
    {
        this.adelantoDevuelto=adelantoDevuelto;
    }

    public double getAdelantoRetenido()
    {
        return adelantoRetenido;
    }

    public void setAdelantoRetenido(double adelantoRetenido)
    {
        this.adelantoRetenido=adelantoRetenido;
    }

    public boolean isJuguetesVendidos()
    {
        return juguetesVendidos;
    }

    public void setJuguetesVendidos(boolean juguetesVendidos)
    {
        this.juguetesVendidos=juguetesVendidos;
    }

    public LineaOrden[] getLineas()
    {
        return lineas;
    }

    public int getCantLineas()
    {
        return cantLineas;
    }

    public CambioEstado[] getHistorial()
    {
        return historial;
    }

    public int getCantHist()
    {
        return cantHist;
    }

    public Comprobante getComprobante()
    {
        return comprobante;
    }

    public void setComprobante(Comprobante comprobante)
    {
        this.comprobante=comprobante;
    }
}
