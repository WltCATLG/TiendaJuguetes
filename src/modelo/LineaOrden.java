package modelo;

public class LineaOrden
{
    //atributos privados:
    private Vendible item;
    private int cantidad;
    private double precioUnit;

    //constructor (el precio queda fijado al momento de crear la orden):
    public LineaOrden(Vendible item, int cantidad)
    {
        this.item=item;
        this.cantidad=cantidad;
        this.precioUnit=item.calcularPrecioVenta();
    }

    //métodos funcionales:
    public double subtotal()
    {
        return precioUnit*cantidad;
    }

    public String getTipoItem()
    {
        if(item instanceof Juguete)
        {
            return "Juguete";
        }
        if(item instanceof ServicioAdicional)
        {
            return "Servicio";
        }
        return "Paquete";
    }

    //métodos de acceso:
    public Vendible getItem()
    {
        return item;
    }

    public int getCantidad()
    {
        return cantidad;
    }

    public double getPrecioUnit()
    {
        return precioUnit;
    }
}
