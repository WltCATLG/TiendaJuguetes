package gestion;

import modelo.Boleta;
import modelo.Comprobante;
import modelo.Factura;
import modelo.Fecha;
import modelo.Orden;

public class GestionComprobantes
{
    //atributos privados:
    private Comprobante[] lista;
    private int cant, corrBoleta, corrFactura;

    //constructor:
    public GestionComprobantes()
    {
        lista=new Comprobante[300];
        cant=0;
        corrBoleta=1;
        corrFactura=1;
    }

    //emite la boleta o factura de una orden con su número correlativo
    public Comprobante emitir(Orden o, Fecha f)
    {
        Comprobante c;
        if(o.getTipoComprobante().equals("Factura"))
        {
            c=new Factura(corrFactura,f,o);
            corrFactura++;
        }
        else
        {
            c=new Boleta(corrBoleta,f,o);
            corrBoleta++;
        }
        lista[cant]=c;
        cant++;
        o.setComprobante(c);
        return c;
    }

    public Comprobante[] getLista()
    {
        return lista;
    }

    public int getCant()
    {
        return cant;
    }
}
