package modelo;

public class ConsolaRetro extends Juguete
{
    //constructor:
    public ConsolaRetro(String codigo, String nombre, int anoFab, double precioBase, int stock, String estado)
    {
        super(codigo,nombre,anoFab,precioBase,stock,estado);
    }

    //sobreescritura de los métodos del padre:
    @Override
    public String getCategoria()
    {
        return "Consola Retro";
    }

    //recargo por valor histórico del 30% si tiene más de 30 años
    @Override
    public double calcularPrecioVenta()
    {
        if(calcularAntiguedad()>30)
        {
            return precioBase*1.30;
        }
        return precioBase;
    }
}
