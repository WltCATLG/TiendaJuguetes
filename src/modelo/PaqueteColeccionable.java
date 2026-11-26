package modelo;

public class PaqueteColeccionable implements Vendible
{
    //atributos privados:
    private String codigo, nombre;
    private double precioPromo;
    private Juguete[] juguetes;
    private ServicioAdicional[] servicios;
    private int cantJ, cantS;

    //constructor:
    public PaqueteColeccionable(String codigo, String nombre, double precioPromo)
    {
        this.codigo=codigo;
        this.nombre=nombre;
        this.precioPromo=precioPromo;
        juguetes=new Juguete[10];
        servicios=new ServicioAdicional[10];
        cantJ=0;
        cantS=0;
    }

    //métodos funcionales:
    //el precio del paquete es cerrado, no se recalcula con sus elementos
    @Override
    public double calcularPrecioVenta()
    {
        return precioPromo;
    }

    public boolean agregarJuguete(Juguete j)
    {
        if(cantJ>=juguetes.length)
        {
            return false;
        }
        juguetes[cantJ]=j;
        cantJ++;
        return true;
    }

    public boolean agregarServicio(ServicioAdicional s)
    {
        if(cantS>=servicios.length)
        {
            return false;
        }
        servicios[cantS]=s;
        cantS++;
        return true;
    }

    public void limpiarElementos()
    {
        juguetes=new Juguete[10];
        servicios=new ServicioAdicional[10];
        cantJ=0;
        cantS=0;
    }

    public boolean incluyeJuguete(String cod)
    {
        for(int i=0;i<cantJ;i++)
        {
            if(juguetes[i].getCodigo().equals(cod))
            {
                return true;
            }
        }
        return false;
    }

    public boolean incluyeServicio(String cod)
    {
        for(int i=0;i<cantS;i++)
        {
            if(servicios[i].getCodigo().equals(cod))
            {
                return true;
            }
        }
        return false;
    }

    //texto con el contenido del paquete
    public String listarContenido()
    {
        String t="";
        for(int i=0;i<cantJ;i++)
        {
            t+=juguetes[i].getCodigo()+" ";
        }
        for(int i=0;i<cantS;i++)
        {
            t+=servicios[i].getCodigo()+" ";
        }
        return t.trim();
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

    public double getPrecioPromo()
    {
        return precioPromo;
    }

    public void setPrecioPromo(double precioPromo)
    {
        this.precioPromo=precioPromo;
    }

    public Juguete[] getJuguetes()
    {
        return juguetes;
    }

    public ServicioAdicional[] getServicios()
    {
        return servicios;
    }

    public int getCantJ()
    {
        return cantJ;
    }

    public int getCantS()
    {
        return cantS;
    }
}
