package modelo;

public abstract class Juguete implements Vendible
{
    //constantes de estado:
    public static final String DISPONIBLE="Disponible";
    public static final String APARTADO="Apartado";
    public static final String VENDIDO="Vendido";
    public static final String RESTAURACION="En Restauración";

    //atributos protegidos:
    protected String codigo, nombre, estado;
    protected int anoFab, stock, apartados, vendidos;
    protected double precioBase;

    //constructor:
    public Juguete(String codigo, String nombre, int anoFab, double precioBase, int stock, String estado)
    {
        this.codigo=codigo;
        this.nombre=nombre;
        this.anoFab=anoFab;
        this.precioBase=precioBase;
        this.stock=stock;
        this.estado=estado;
        apartados=0;
        vendidos=0;
    }

    //métodos funcionales:
    public abstract String getCategoria();

    //cada categoría calcula su precio de venta de forma distinta (polimorfismo)
    @Override
    public abstract double calcularPrecioVenta();

    public int calcularAntiguedad()
    {
        return Fecha.hoy().getAnio()-anoFab;
    }

    //recalcula el estado según las unidades libres, apartadas y vendidas
    public void actualizarEstado()
    {
        if(estado.equals(RESTAURACION))
        {
            return;
        }
        if(stock>0)
        {
            estado=DISPONIBLE;
        }
        else
        {
            if(apartados>0)
            {
                estado=APARTADO;
            }
            else
            {
                estado=VENDIDO;
            }
        }
    }

    public void reservar(int c)
    {
        stock-=c;
        apartados+=c;
        actualizarEstado();
    }

    public void liberar(int c)
    {
        apartados-=c;
        stock+=c;
        actualizarEstado();
    }

    public void venderApartados(int c)
    {
        apartados-=c;
        vendidos+=c;
        actualizarEstado();
    }

    public void revertirVenta(int c)
    {
        vendidos-=c;
        stock+=c;
        actualizarEstado();
    }

    public void ingresarStock(int c)
    {
        stock+=c;
        actualizarEstado();
    }

    //métodos de acceso:
    @Override
    public String getCodigo()
    {
        return codigo;
    }

    public void setCodigo(String codigo)
    {
        this.codigo=codigo;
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

    public int getAnoFab()
    {
        return anoFab;
    }

    public void setAnoFab(int anoFab)
    {
        this.anoFab=anoFab;
    }

    public double getPrecioBase()
    {
        return precioBase;
    }

    public void setPrecioBase(double precioBase)
    {
        this.precioBase=precioBase;
    }

    public int getStock()
    {
        return stock;
    }

    public void setStock(int stock)
    {
        this.stock=stock;
    }

    public int getApartados()
    {
        return apartados;
    }

    public int getVendidos()
    {
        return vendidos;
    }

    public String getEstado()
    {
        return estado;
    }

    public void setEstado(String estado)
    {
        this.estado=estado;
    }
}
