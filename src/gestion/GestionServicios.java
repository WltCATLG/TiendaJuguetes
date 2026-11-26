package gestion;

import modelo.ServicioAdicional;

public class GestionServicios
{
    //atributos privados:
    private ServicioAdicional[] lista;
    private int cant;

    //constructor:
    public GestionServicios()
    {
        lista=new ServicioAdicional[100];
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

    public ServicioAdicional obtener(String codigo)
    {
        int pos=buscarPorCodigo(codigo);
        if(pos==-1)
        {
            return null;
        }
        return lista[pos];
    }

    //1: registrado, 0: capacidad llena, -1: código repetido
    public int registrar(ServicioAdicional s)
    {
        if(cant>=lista.length)
        {
            return 0;
        }
        if(buscarPorCodigo(s.getCodigo())!=-1)
        {
            return -1;
        }
        lista[cant]=s;
        cant++;
        return 1;
    }

    public int modificar(String codigo, String nombre, double precio, int stock)
    {
        int pos=buscarPorCodigo(codigo);
        if(pos==-1)
        {
            return -1;
        }
        lista[pos].setNombre(nombre);
        lista[pos].setPrecioUnit(precio);
        lista[pos].setStock(stock);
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

    public String sugerirCodigo()
    {
        int mayor=0;
        for(int i=0;i<cant;i++)
        {
            String c=lista[i].getCodigo();
            if(c.startsWith("SER-"))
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
            return "SER-0"+mayor;
        }
        return "SER-"+mayor;
    }

    public ServicioAdicional[] getLista()
    {
        return lista;
    }

    public int getCant()
    {
        return cant;
    }
}
