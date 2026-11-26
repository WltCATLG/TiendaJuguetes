package modelo;

//interfaz: todo lo que puede agregarse a una orden de venta
public interface Vendible
{
    String getCodigo();
    String getNombre();
    double calcularPrecioVenta();
}
