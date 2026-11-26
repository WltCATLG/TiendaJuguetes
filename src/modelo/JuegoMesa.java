package modelo;

public class JuegoMesa extends Juguete
{
    //constructor:
    public JuegoMesa(String codigo, String nombre, int anoFab, double precioBase, int stock, String estado)
    {
        super(codigo,nombre,anoFab,precioBase,stock,estado);
    }

    //sobreescritura de los métodos del padre:
    @Override
    public String getCategoria()
    {
        return "Juego de Mesa";
    }

    //recargo por valor histórico del 20% si tiene más de 30 años
    @Override
    public double calcularPrecioVenta()
    {
        if(calcularAntiguedad()>30)
        {
            return precioBase*1.20;
        }
        return precioBase;
    }
}
