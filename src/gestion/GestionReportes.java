package gestion;

import modelo.Cliente;
import modelo.Comprobante;
import modelo.Empleado;
import modelo.Fecha;
import modelo.Juguete;
import modelo.Orden;

public class GestionReportes
{
    //categorías de juguetes:
    public static final String[] CATEGORIAS={"Figura de Acción","Consola Retro","Juego de Mesa"};

    //atributos privados:
    private GestionJuguetes gj;
    private GestionClientes gc;
    private GestionEmpleados ge;
    private GestionOrdenes go;
    private GestionComprobantes gcomp;

    //constructor:
    public GestionReportes(GestionJuguetes gj, GestionClientes gc, GestionEmpleados ge, GestionOrdenes go, GestionComprobantes gcomp)
    {
        this.gj=gj;
        this.gc=gc;
        this.ge=ge;
        this.go=go;
        this.gcomp=gcomp;
    }

    private boolean enRango(Fecha f, Fecha d1, Fecha d2)
    {
        return f.compararCon(d1)>=0 && f.compararCon(d2)<=0;
    }

    //rotación por categoría: unidades vendidas en el rango y porcentaje de salida
    public Object[][] rotacion(Fecha d1, Fecha d2)
    {
        Object[][] filas=new Object[CATEGORIAS.length+1][4];
        int totVend=0, totStock=0;
        for(int c=0;c<CATEGORIAS.length;c++)
        {
            int vend=0;
            for(int i=0;i<go.getCant();i++)
            {
                Orden o=go.getLista()[i];
                if(o.getEstado().equals(Orden.FINALIZADA) && enRango(o.getFechaCierre(),d1,d2))
                {
                    vend+=o.unidadesCategoria(CATEGORIAS[c]);
                }
            }
            //unidades que seguían en la tienda (libres o apartadas) al cierre del rango
            int stock=0;
            for(int i=0;i<gj.getCant();i++)
            {
                Juguete j=gj.getLista()[i];
                if(j.getCategoria().equals(CATEGORIAS[c]))
                {
                    int[] u=go.unidadesEn(j,d2);
                    stock+=u[0]+u[1];
                }
            }
            filas[c][0]=CATEGORIAS[c];
            filas[c][1]=vend;
            filas[c][2]=stock;
            filas[c][3]=porcentaje(vend,vend+stock);
            totVend+=vend;
            totStock+=stock;
        }
        int u=CATEGORIAS.length;
        filas[u][0]="TOTAL";
        filas[u][1]=totVend;
        filas[u][2]=totStock;
        filas[u][3]=porcentaje(totVend,totVend+totStock);
        return filas;
    }

    private String porcentaje(int parte, int total)
    {
        if(total==0)
        {
            return "0.00 %";
        }
        return String.format("%.2f",parte*100.0/total)+" %";
    }

    //productividad: órdenes registradas por vendedor, órdenes y paquetes verificados por almacenero
    public Object[][] productividad()
    {
        int n=0;
        for(int i=0;i<ge.getCant();i++)
        {
            if(!ge.getLista()[i].getRol().equals("Administrador"))
            {
                n++;
            }
        }
        Object[][] filas=new Object[n][5];
        int f=0;
        for(int i=0;i<ge.getCant();i++)
        {
            Empleado e=ge.getLista()[i];
            if(e.getRol().equals("Administrador"))
            {
                continue;
            }
            int registradas=0, verificadas=0, paquetes=0;
            for(int k=0;k<go.getCant();k++)
            {
                Orden o=go.getLista()[k];
                if(o.getVendedor().getDni().equals(e.getDni()))
                {
                    registradas++;
                }
                if(o.getAlmacenero()!=null && o.getAlmacenero().getDni().equals(e.getDni()))
                {
                    verificadas++;
                    paquetes+=o.cantPaquetes();
                }
            }
            filas[f][0]=e.getNombreCompleto();
            filas[f][1]=e.getRol();
            filas[f][2]=registradas;
            filas[f][3]=verificadas;
            filas[f][4]=paquetes;
            f++;
        }
        return filas;
    }

    //clientes con mayor cantidad de compras finalizadas (orden descendente)
    public Object[][] topClientes()
    {
        Cliente[] orden=gc.ordenarPorCompras();
        int n=0;
        for(int i=0;i<orden.length;i++)
        {
            if(orden[i].getCompras()>0)
            {
                n++;
            }
        }
        Object[][] filas=new Object[n][5];
        for(int i=0;i<n;i++)
        {
            filas[i][0]=i+1;
            filas[i][1]=orden[i].getDni();
            filas[i][2]=orden[i].getNombreCompleto();
            filas[i][3]=orden[i].getTipo();
            filas[i][4]=orden[i].getCompras();
        }
        return filas;
    }

    //ingresos del rango desglosados por juguetes, servicios y paquetes
    public Object[][] ingresos(Fecha d1, Fecha d2)
    {
        double juguetes=0, servicios=0, paquetes=0, envio=0, subtotal=0, igv=0, total=0, retenido=0;
        int comp=0;
        for(int i=0;i<gcomp.getCant();i++)
        {
            Comprobante c=gcomp.getLista()[i];
            if(enRango(c.getFecha(),d1,d2))
            {
                juguetes+=c.getTotalJuguetes()-c.getDescuento();
                servicios+=c.getTotalServicios();
                paquetes+=c.getTotalPaquetes();
                envio+=c.getEnvio();
                subtotal+=c.getSubtotal();
                igv+=c.getIgv();
                total+=c.getTotal();
                comp++;
            }
        }
        for(int i=0;i<go.getCant();i++)
        {
            Orden o=go.getLista()[i];
            if(o.getEstado().equals(Orden.CANCELADA) && enRango(o.fechaDeEstado(Orden.CANCELADA),d1,d2))
            {
                retenido+=o.getAdelantoRetenido();
            }
        }
        Object[][] filas={
            {"Venta de juguetes (neto de descuentos)",m(juguetes)},
            {"Servicios adicionales",m(servicios)},
            {"Paquetes promocionales",m(paquetes)},
            {"Cargos por envío",m(envio)},
            {"Total sin IGV",m(subtotal)},
            {"IGV (18%)",m(igv)},
            {"TOTAL INGRESOS",m(total)},
            {"Comprobantes emitidos",""+comp},
            {"Adelantos retenidos por cancelación (no afectos a IGV)",m(retenido)}
        };
        return filas;
    }

    private String m(double x)
    {
        return String.format("%.2f",x);
    }
}
