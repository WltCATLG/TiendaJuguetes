package modelo;

public class FiguraAccion extends Juguete
{
    //constructor:
    public FiguraAccion(String codigo, String nombre, int anoFab, double precioBase, int stock, String estado)
    {
        super(codigo,nombre,anoFab,precioBase,stock,estado);
    }

    //sobreescritura de los métodos del padre:
    @Override
    public String getCategoria()
    {
        return "Figura de Acción";
    }

    //recargo por valor histórico del 25% si tiene más de 30 años
    @Override
    public double calcularPrecioVenta()
    {
        if(calcularAntiguedad()>30)
        {
            return precioBase*1.25;
        }
        return precioBase;
    }
}
