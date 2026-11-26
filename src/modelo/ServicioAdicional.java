package modelo;

public class ServicioAdicional implements Vendible
{
    //atributos privados:
    private String codigo, nombre;
    private double precioUnit;
    private int stock;

    //constructor:
    public ServicioAdicional(String codigo, String nombre, double precioUnit, int stock)
    {
        this.codigo=codigo;
        this.nombre=nombre;
        this.precioUnit=precioUnit;
        this.stock=stock;
    }

    //métodos funcionales:
    @Override
    public double calcularPrecioVenta()
    {
        return precioUnit;
    }

    public void reservar(int c)
    {
        stock-=c;
    }

    public void liberar(int c)
    {
        stock+=c;
    }

    //métodos de acceso:
    @Override
    public String getCodigo()
    {
        return codigo;
    }

    @Override
    public String getNombre()
    {
        return nombre;
    }

    public void setNombre(String nombre)
    {
        this.nombre=nombre;
    }

    public double getPrecioUnit()
    {
        return precioUnit;
    }

    public void setPrecioUnit(double precioUnit)
    {
        this.precioUnit=precioUnit;
    }

    public int getStock()
    {
        return stock;
    }

    public void setStock(int stock)
    {
        this.stock=stock;
    }
}
