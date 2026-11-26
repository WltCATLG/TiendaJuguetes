package gestion;

import modelo.Cliente;
import modelo.Comprobante;
import modelo.Empleado;
import modelo.Fecha;
import modelo.Juguete;
import modelo.LineaOrden;
import modelo.Orden;
import modelo.PaqueteColeccionable;
import modelo.ServicioAdicional;
import modelo.Vendible;

public class GestionOrdenes
{
    //acciones sobre el stock:
    private static final int RESERVAR=0, LIBERAR=1, VENDER=2, REVERTIR=3;

    //atributos privados:
    private Orden[] lista;
    private int cant, proximo;
    private GestionJuguetes gj;
    private GestionClientes gc;
    private GestionServicios gs;
    private GestionPaquetes gp;
    private GestionComprobantes gcomp;

    //constructor:
    public GestionOrdenes(GestionJuguetes gj, GestionClientes gc, GestionServicios gs, GestionPaquetes gp, GestionComprobantes gcomp)
    {
        this.gj=gj;
        this.gc=gc;
        this.gs=gs;
        this.gp=gp;
        this.gcomp=gcomp;
        lista=new Orden[300];
        cant=0;
        proximo=1;
    }

    public int buscarPorNumero(int numero)
    {
        int pos=-1;
        for(int i=0;i<cant;i++)
        {
            if(lista[i].getNumero()==numero)
            {
                pos=i;
                break;
            }
        }
        return pos;
    }

    public Orden obtener(int numero)
    {
        int pos=buscarPorNumero(numero);
        if(pos==-1)
        {
            return null;
        }
        return lista[pos];
    }

    public int getProximoNumero()
    {
        return proximo;
    }

    //busca un código dentro de un arreglo de textos (devuelve la posición o -1)
    private int posEn(String[] arr, int n, String cod)
    {
        for(int i=0;i<n;i++)
        {
            if(arr[i].equals(cod))
            {
                return i;
            }
        }
        return -1;
    }

    //valida la orden antes de registrarla; devuelve "" si todo es correcto o el motivo exacto del rechazo
    public String validar(Cliente cliente, Fecha hoy, String textoEntrega, String tipoComp, String ruc, String razon,
                          LineaOrden[] lineas, int n)
    {
        if(cant>=lista.length)
        {
            return "Se alcanzó la capacidad máxima de órdenes del sistema.";
        }
        if(cliente==null)
        {
            return "Debe seleccionar un cliente titular para la orden.";
        }
        if(n==0)
        {
            return "La orden debe incluir al menos un juguete, servicio o paquete.";
        }
        //(b) validez de la fecha de reserva/apartado (entrega programada)
        Fecha entrega=Fecha.leer(textoEntrega);
        if(entrega==null)
        {
            return "La fecha de entrega debe tener el formato dd/mm/aaaa.";
        }
        if(!entrega.esValida())
        {
            return "La fecha de entrega "+textoEntrega.trim()+" no es una fecha válida del calendario.";
        }
        if(entrega.compararCon(hoy)<0)
        {
            return "La fecha de entrega ("+entrega+") no puede ser anterior a la fecha de registro ("+hoy+").";
        }
        if(tipoComp.equals("Factura"))
        {
            if(ruc.trim().length()!=11 || !soloDigitos(ruc.trim()))
            {
                return "Para emitir Factura debe ingresar un RUC de 11 dígitos.";
            }
            if(razon.trim().isEmpty())
            {
                return "Para emitir Factura debe ingresar la razón social.";
            }
        }
        //(a) elementos repetidos y cantidades válidas
        for(int i=0;i<n;i++)
        {
            Vendible vi=lineas[i].getItem();
            if(lineas[i].getCantidad()<=0)
            {
                return "La cantidad de "+vi.getCodigo()+" debe ser mayor a 0.";
            }
            for(int k=0;k<i;k++)
            {
                if(lineas[k].getItem().getCodigo().equals(vi.getCodigo()))
                {
                    return "El "+lineas[i].getTipoItem().toLowerCase()+" "+vi.getCodigo()+" está repetido en la orden.";
                }
            }
        }
        //demanda total de cada juguete y servicio (sueltos y dentro de paquetes)
        //cada línea aporta como máximo 10 juguetes y 10 servicios (un paquete)
        String[] codJ=new String[n*10];
        String[] orgJ=new String[n*10];
        int[] demJ=new int[n*10];
        String[] codS=new String[n*10];
        String[] orgS=new String[n*10];
        int[] demS=new int[n*10];
        int nj=0, ns=0;
        for(int i=0;i<n;i++)
        {
            Vendible v=lineas[i].getItem();
            int c=lineas[i].getCantidad();
            if(v instanceof Juguete)
            {
                int p=posEn(codJ,nj,v.getCodigo());
                if(p==-1)
                {
                    codJ[nj]=v.getCodigo();
                    orgJ[nj]="";
                    demJ[nj]=c;
                    nj++;
                }
                else
                {
                    demJ[p]+=c;
                }
            }
            if(v instanceof ServicioAdicional)
            {
                int p=posEn(codS,ns,v.getCodigo());
                if(p==-1)
                {
                    codS[ns]=v.getCodigo();
                    orgS[ns]="";
                    demS[ns]=c;
                    ns++;
                }
                else
                {
                    demS[p]+=c;
                }
            }
            if(v instanceof PaqueteColeccionable)
            {
                PaqueteColeccionable paq=(PaqueteColeccionable)v;
                for(int k=0;k<paq.getCantJ();k++)
                {
                    String cj=paq.getJuguetes()[k].getCodigo();
                    int p=posEn(codJ,nj,cj);
                    if(p==-1)
                    {
                        codJ[nj]=cj;
                        orgJ[nj]=" (incluido en el paquete "+paq.getCodigo()+")";
                        demJ[nj]=c;
                        nj++;
                    }
                    else
                    {
                        demJ[p]+=c;
                    }
                }
                for(int k=0;k<paq.getCantS();k++)
                {
                    String cs=paq.getServicios()[k].getCodigo();
                    int p=posEn(codS,ns,cs);
                    if(p==-1)
                    {
                        codS[ns]=cs;
                        orgS[ns]=" (incluido en el paquete "+paq.getCodigo()+")";
                        demS[ns]=c;
                        ns++;
                    }
                    else
                    {
                        demS[p]+=c;
                    }
                }
            }
        }
        //(a) y (c) disponibilidad de cada juguete
        for(int i=0;i<nj;i++)
        {
            Juguete j=gj.obtener(codJ[i]);
            if(j==null)
            {
                return "El juguete "+codJ[i]+" ya no existe en el catálogo.";
            }
            if(j.getEstado().equals(Juguete.RESTAURACION))
            {
                return "El juguete "+codJ[i]+" se encuentra En Restauración y no puede ser vendido ni apartado"+orgJ[i]+".";
            }
            if(j.getStock()==0)
            {
                if(j.getApartados()>0)
                {
                    return "El juguete "+codJ[i]+" ya se encuentra apartado en otra orden activa"+orgJ[i]+".";
                }
                return "El juguete "+codJ[i]+" ya fue vendido y no tiene unidades disponibles"+orgJ[i]+".";
            }
            if(demJ[i]>j.getStock())
            {
                return "La cantidad solicitada de "+codJ[i]+" ("+demJ[i]+") supera el stock disponible ("+j.getStock()+")"+orgJ[i]+".";
            }
        }
        //(c) stock de los servicios
        for(int i=0;i<ns;i++)
        {
            ServicioAdicional s=gs.obtener(codS[i]);
            if(s==null)
            {
                return "El servicio "+codS[i]+" ya no existe en el catálogo.";
            }
            if(demS[i]>s.getStock())
            {
                return "La cantidad solicitada del servicio "+codS[i]+" ("+demS[i]+") supera el stock disponible ("+s.getStock()+")"+orgS[i]+".";
            }
        }
        return "";
    }

    private boolean soloDigitos(String t)
    {
        for(int i=0;i<t.length();i++)
        {
            if(t.charAt(i)<'0' || t.charAt(i)>'9')
            {
                return false;
            }
        }
        return true;
    }

    //registra la orden en estado Pendiente y aparta las unidades (solo debe llamarse si validar devolvió "")
    public Orden crear(Cliente cliente, Empleado vendedor, String modalidad, String tipoEntrega, Fecha hoy, Fecha entrega,
                       String tipoComp, String ruc, String razon, LineaOrden[] lineas, int n)
    {
        Orden o=new Orden(proximo,cliente,vendedor,modalidad,tipoEntrega,hoy,entrega,tipoComp,ruc.trim(),razon.trim());
        proximo++;
        for(int i=0;i<n;i++)
        {
            o.agregarLinea(lineas[i]);
        }
        moverStock(o,RESERVAR);
        o.registrarCambio(hoy,Orden.PENDIENTE,vendedor.getUsuario(),"Orden registrada");
        lista[cant]=o;
        cant++;
        return o;
    }

    //aplica una acción sobre el stock de todos los elementos de la orden
    private void moverStock(Orden o, int accion)
    {
        for(int i=0;i<o.getCantLineas();i++)
        {
            LineaOrden l=o.getLineas()[i];
            Vendible v=l.getItem();
            int c=l.getCantidad();
            if(v instanceof Juguete)
            {
                aplicarJuguete((Juguete)v,c,accion);
            }
            if(v instanceof ServicioAdicional)
            {
                aplicarServicio((ServicioAdicional)v,c,accion);
            }
            if(v instanceof PaqueteColeccionable)
            {
                PaqueteColeccionable p=(PaqueteColeccionable)v;
                for(int k=0;k<p.getCantJ();k++)
                {
                    aplicarJuguete(p.getJuguetes()[k],c,accion);
                }
                for(int k=0;k<p.getCantS();k++)
                {
                    aplicarServicio(p.getServicios()[k],c,accion);
                }
            }
        }
    }

    private void aplicarJuguete(Juguete j, int c, int accion)
    {
        if(accion==RESERVAR)
        {
            j.reservar(c);
        }
        if(accion==LIBERAR)
        {
            j.liberar(c);
        }
        if(accion==VENDER)
        {
            j.venderApartados(c);
        }
        if(accion==REVERTIR)
        {
            j.revertirVenta(c);
        }
    }

    private void aplicarServicio(ServicioAdicional s, int c, int accion)
    {
        if(accion==RESERVAR)
        {
            s.reservar(c);
        }
        if(accion==LIBERAR || accion==REVERTIR)
        {
            s.liberar(c);
        }
    }

    //comprueba que la orden exista y no esté cerrada ("" si se puede modificar)
    private String verificarModificable(Orden o, int numero)
    {
        if(o==null)
        {
            return "La orden N° "+numero+" no existe.";
        }
        if(o.estaCerrada())
        {
            return "La orden N° "+numero+" está "+o.getEstado()+" y ya no puede modificarse.";
        }
        return "";
    }

    //Pendiente -> Confirmada: el vendedor registra el adelanto del 50%
    public String confirmar(int numero, Empleado vendedor, Fecha f)
    {
        Orden o=obtener(numero);
        String msg=verificarModificable(o,numero);
        if(!msg.equals(""))
        {
            return msg;
        }
        if(!o.getEstado().equals(Orden.PENDIENTE))
        {
            return "Solo se puede confirmar una orden Pendiente (la orden N° "+numero+" está "+o.getEstado()+").";
        }
        double ad=o.adelantoRequerido();
        o.setAdelanto(ad);
        o.registrarCambio(f,Orden.CONFIRMADA,vendedor.getUsuario(),"Adelanto del 50% registrado: S/ "+String.format("%.2f",ad));
        return "";
    }

    //Confirmada -> En Preparación: el almacenero verifica el producto
    public String preparar(int numero, Empleado almacenero, Fecha f)
    {
        Orden o=obtener(numero);
        String msg=verificarModificable(o,numero);
        if(!msg.equals(""))
        {
            return msg;
        }
        if(!o.getEstado().equals(Orden.CONFIRMADA))
        {
            return "Solo se puede preparar una orden Confirmada (la orden N° "+numero+" está "+o.getEstado()+").";
        }
        o.setAlmacenero(almacenero);
        String det;
        if(o.getModalidad().equals("Venta"))
        {
            moverStock(o,VENDER);
            o.setJuguetesVendidos(true);
            det="Productos verificados y empaquetados; juguetes marcados como Vendidos";
        }
        else
        {
            det="Productos verificados y empaquetados; juguetes permanecen Apartados";
        }
        o.registrarCambio(f,Orden.PREPARACION,almacenero.getUsuario(),det);
        return "";
    }

    //En Preparación -> Finalizada: entrega al cliente, emisión del comprobante y suma de la compra
    public String finalizar(int numero, Empleado almacenero, Fecha f)
    {
        Orden o=obtener(numero);
        String msg=verificarModificable(o,numero);
        if(!msg.equals(""))
        {
            return msg;
        }
        if(!o.getEstado().equals(Orden.PREPARACION))
        {
            return "Solo se puede finalizar una orden En Preparación (la orden N° "+numero+" está "+o.getEstado()+").";
        }
        if(!o.isJuguetesVendidos())
        {
            moverStock(o,VENDER);
            o.setJuguetesVendidos(true);
        }
        Comprobante c=gcomp.emitir(o,f);
        Cliente nuevo=gc.registrarCompra(o.getCliente().getDni());
        if(nuevo!=null)
        {
            reasignarCliente(nuevo.getDni(),nuevo);
        }
        o.setFechaCierre(f);
        o.registrarCambio(f,Orden.FINALIZADA,almacenero.getUsuario(),"Entrega registrada. "+c.getTipo()+" "+c.getNumeroCompleto());
        return "";
    }

    //cancelación: con 24 horas o más de anticipación se devuelve el adelanto, si no queda retenido
    public String cancelar(int numero, Empleado usuario, Fecha f)
    {
        Orden o=obtener(numero);
        String msg=verificarModificable(o,numero);
        if(!msg.equals(""))
        {
            return msg;
        }
        if(o.isJuguetesVendidos())
        {
            moverStock(o,REVERTIR);
            o.setJuguetesVendidos(false);
        }
        else
        {
            moverStock(o,LIBERAR);
        }
        String det="Orden cancelada";
        if(o.getAdelanto()>0)
        {
            int dias=o.getFechaEntrega().diferenciaDias(f);
            if(dias>=1)
            {
                o.setAdelantoDevuelto(o.getAdelanto());
                det+=". Cancelación con 24 horas o más de anticipación: adelanto devuelto S/ "+String.format("%.2f",o.getAdelanto());
            }
            else
            {
                o.setAdelantoRetenido(o.getAdelanto());
                det+=". Cancelación con menos de 24 horas: adelanto retenido por gastos administrativos S/ "+String.format("%.2f",o.getAdelanto());
            }
        }
        o.registrarCambio(f,Orden.CANCELADA,usuario.getUsuario(),det);
        return "";
    }

    //cuando cambia el tipo de un cliente se actualiza la referencia en sus órdenes
    public void reasignarCliente(String dni, Cliente nuevo)
    {
        for(int i=0;i<cant;i++)
        {
            if(lista[i].getCliente().getDni().equals(dni))
            {
                lista[i].setCliente(nuevo);
            }
        }
    }

    //indica si un juguete, servicio o paquete está en alguna orden que aún no se cerró
    public boolean elementoEnOrdenActiva(String cod)
    {
        for(int i=0;i<cant;i++)
        {
            if(!lista[i].estaCerrada())
            {
                for(int k=0;k<lista[i].getCantLineas();k++)
                {
                    Vendible v=lista[i].getLineas()[k].getItem();
                    if(v.getCodigo().equals(cod))
                    {
                        return true;
                    }
                    if(v instanceof PaqueteColeccionable)
                    {
                        if(((PaqueteColeccionable)v).incluyeJuguete(cod) || ((PaqueteColeccionable)v).incluyeServicio(cod))
                        {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    //indica si el paquete figura en alguna orden (abierta o cerrada)
    public boolean paqueteUsado(String cod)
    {
        for(int i=0;i<cant;i++)
        {
            for(int k=0;k<lista[i].getCantLineas();k++)
            {
                if(lista[i].getLineas()[k].getItem().getCodigo().equals(cod))
                {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean clienteConOrdenesActivas(String dni)
    {
        for(int i=0;i<cant;i++)
        {
            if(!lista[i].estaCerrada() && lista[i].getCliente().getDni().equals(dni))
            {
                return true;
            }
        }
        return false;
    }

    //unidades {disponible, apartado, vendido} de un juguete en una fecha determinada
    public int[] unidadesEn(Juguete j, Fecha d)
    {
        int apartado=0, vendido=0;
        for(int i=0;i<cant;i++)
        {
            String e=lista[i].estadoEn(d);
            if(e!=null)
            {
                int u=lista[i].unidadesDe(j);
                if(lista[i].estaVendidaEn(d))
                {
                    vendido+=u;
                }
                else
                {
                    if(!e.equals(Orden.CANCELADA))
                    {
                        apartado+=u;
                    }
                }
            }
        }
        int total=j.getStock()+j.getApartados()+j.getVendidos();
        int disp=total-apartado-vendido;
        if(disp<0)
        {
            disp=0;
        }
        int[] r={disp,apartado,vendido};
        return r;
    }

    public Orden[] getLista()
    {
        return lista;
    }

    public int getCant()
    {
        return cant;
    }
}
