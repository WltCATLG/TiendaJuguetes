package gestion;

import modelo.Juguete;
import modelo.PaqueteColeccionable;
import modelo.ServicioAdicional;

public class GestionPaquetes
{
    //atributos privados:
    private PaqueteColeccionable[] lista;
    private int cant;

    //constructor:
    public GestionPaquetes()
    {
        lista=new PaqueteColeccionable[50];
        cant=0;
    }

    public int buscarPorCodigo(String codigo)
    {
        int pos=-1;
        for(int i=0;i<cant;i++)
        {
            if(lista[i].getCodigo().equalsIgnoreCase(codigo))
            {
                pos=i;
                break;
            }
        }
        return pos;
    }

    public PaqueteColeccionable obtener(String codigo)
    {
        int pos=buscarPorCodigo(codigo);
        if(pos==-1)
        {
            return null;
        }
        return lista[pos];
    }

    //1: registrado, 0: capacidad llena, -1: código repetido
    public int registrar(PaqueteColeccionable p)
    {
        if(cant>=lista.length)
        {
            return 0;
        }
        if(buscarPorCodigo(p.getCodigo())!=-1)
        {
            return -1;
        }
        lista[cant]=p;
        cant++;
        return 1;
    }

    //reemplaza el contenido del paquete por los elementos recibidos
    public int modificar(String codigo, String nombre, double precio, Juguete[] js, int nj, ServicioAdicional[] ss, int ns)
    {
        int pos=buscarPorCodigo(codigo);
        if(pos==-1)
        {
            return -1;
        }
        lista[pos].setNombre(nombre);
        lista[pos].setPrecioPromo(precio);
        lista[pos].limpiarElementos();
        for(int i=0;i<nj;i++)
        {
            lista[pos].agregarJuguete(js[i]);
        }
        for(int i=0;i<ns;i++)
        {
            lista[pos].agregarServicio(ss[i]);
        }
        return 1;
    }

    public int eliminar(String codigo)
    {
        int pos=buscarPorCodigo(codigo);
        if(pos==-1)
        {
            return -1;
        }
        for(int i=pos;i<cant-1;i++)
        {
            lista[i]=lista[i+1];
        }
        lista[cant-1]=null;
        cant--;
        return 1;
    }

    //indica si algún paquete incluye el juguete o el servicio indicado
    public boolean usaJuguete(String cod)
    {
        for(int i=0;i<cant;i++)
        {
            if(lista[i].incluyeJuguete(cod))
            {
                return true;
            }
        }
        return false;
    }

    public boolean usaServicio(String cod)
    {
        for(int i=0;i<cant;i++)
        {
            if(lista[i].incluyeServicio(cod))
            {
                return true;
            }
        }
        return false;
    }

    public String sugerirCodigo()
    {
        int mayor=0;
        for(int i=0;i<cant;i++)
        {
            String c=lista[i].getCodigo();
            if(c.startsWith("PAQ-"))
            {
                try
                {
                    int n=Integer.parseInt(c.substring(4));
                    if(n>mayor)
                    {
                        mayor=n;
                    }
                }
                catch(NumberFormatException e)
                {
                }
            }
        }
        mayor++;
        if(mayor<10)
        {
            return "PAQ-0"+mayor;
        }
        return "PAQ-"+mayor;
    }

    public PaqueteColeccionable[] getLista()
    {
        return lista;
    }

    public int getCant()
    {
        return cant;
    }
}
