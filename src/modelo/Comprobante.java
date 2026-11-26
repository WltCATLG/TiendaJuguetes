package modelo;

public abstract class Comprobante implements Imprimible
{
    //atributos protegidos:
    protected int numero;
    protected Fecha fecha;
    protected String dniCliente, nombreCliente;
    protected Orden orden;
    protected double totalJuguetes, descuento, totalServicios, totalPaquetes, envio;
    protected double subtotal, igv, total, adelanto, saldo;

    //constructor (copia los importes de la orden al momento del cierre):
    public Comprobante(int numero, Fecha fecha, Orden orden)
    {
        this.numero=numero;
        this.fecha=fecha;
        this.orden=orden;
        dniCliente=orden.getCliente().getDni();
        nombreCliente=orden.getCliente().getNombreCompleto();
        totalJuguetes=orden.subtotalJuguetes();
        descuento=orden.descuento();
        totalServicios=orden.subtotalServicios();
        totalPaquetes=orden.subtotalPaquetes();
        envio=orden.cargoEnvio();
        subtotal=orden.subtotal();
        igv=orden.igv();
        total=orden.total();
        adelanto=orden.getAdelanto();
        saldo=Orden.redondear(total-adelanto);
    }

    //métodos funcionales:
    public abstract String getTipo();

    public abstract String getSerie();

    public abstract String getDatosCliente();

    public String getNumeroCompleto()
    {
        String n=""+numero;
        while(n.length()<8)
        {
            n="0"+n;
        }
        return getSerie()+"-"+n;
    }

    //muestra un importe con signo menos solo si es mayor a cero
    private String negativo(double x)
    {
        if(x>0)
        {
            return "-"+String.format("%.2f",x);
        }
        return String.format("%.2f",x);
    }

    //sobreescritura del método de la interfaz:
    @Override
    public String imprimir()
    {
        String t="==============================================\n";
        t+="        TIENDA DE JUGUETES VINTAGE\n";
        t+="        "+getTipo().toUpperCase()+" DE VENTA ELECTRÓNICA\n";
        t+="        N° "+getNumeroCompleto()+"\n";
        t+="==============================================\n";
        t+="Fecha de emisión: "+fecha+"\n";
        t+=getDatosCliente()+"\n";
        t+="Orden de venta N° "+orden.getNumero()+" ("+orden.getModalidad()+", entrega: "+orden.getTipoEntrega()+")\n";
        t+="----------------------------------------------\n";
        for(int i=0;i<orden.getCantLineas();i++)
        {
            LineaOrden l=orden.getLineas()[i];
            t+=l.getTipoItem()+" "+l.getItem().getCodigo()+" "+l.getItem().getNombre()+"\n";
            t+="     "+l.getCantidad()+" x S/ "+String.format("%.2f",l.getPrecioUnit())+" = S/ "+String.format("%.2f",l.subtotal())+"\n";
        }
        t+="----------------------------------------------\n";
        t+="Juguetes ............... S/ "+String.format("%.2f",totalJuguetes)+"\n";
        t+="Descuento cliente ("+(int)Math.round(orden.getPorcDescuento()*100)+"%) .. S/ "+negativo(descuento)+"\n";
        t+="Servicios adicionales .. S/ "+String.format("%.2f",totalServicios)+"\n";
        t+="Paquetes promocionales . S/ "+String.format("%.2f",totalPaquetes)+"\n";
        t+="Cargo por envío ........ S/ "+String.format("%.2f",envio)+"\n";
        t+="SUBTOTAL ............... S/ "+String.format("%.2f",subtotal)+"\n";
        t+="IGV (18%) .............. S/ "+String.format("%.2f",igv)+"\n";
        t+="TOTAL .................. S/ "+String.format("%.2f",total)+"\n";
        t+="Adelanto descontado .... S/ "+negativo(adelanto)+"\n";
        t+="SALDO A PAGAR .......... S/ "+String.format("%.2f",saldo)+"\n";
        t+="==============================================\n";
        return t;
    }

    //métodos de acceso:
    public int getNumero()
    {
        return numero;
    }

    public Fecha getFecha()
    {
        return fecha;
    }

    public Orden getOrden()
    {
        return orden;
    }

    public String getNombreCliente()
    {
        return nombreCliente;
    }

    public double getTotalJuguetes()
    {
        return totalJuguetes;
    }

    public double getDescuento()
    {
        return descuento;
    }

    public double getTotalServicios()
    {
        return totalServicios;
    }

    public double getTotalPaquetes()
    {
        return totalPaquetes;
    }

    public double getEnvio()
    {
        return envio;
    }

    public double getSubtotal()
    {
        return subtotal;
    }

    public double getIgv()
    {
        return igv;
    }

    public double getTotal()
    {
        return total;
    }

    public double getAdelanto()
    {
        return adelanto;
    }

    public double getSaldo()
    {
        return saldo;
    }
}
