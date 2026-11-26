package gestion;

import modelo.Juguete;

public class GestionJuguetes
{
    //atributos privados:
    private Juguete[] lista;
    private int cant;

    //constructor:
    public GestionJuguetes()
    {
        lista=new Juguete[200];
        cant=0;
    }

    //búsqueda por código (devuelve la posición o -1)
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

    public Juguete obtener(String codigo)
    {
        int pos=buscarPorCodigo(codigo);
        if(pos==-1)
        {
            return null;
        }
        return lista[pos];
    }

    //1: registrado, 0: capacidad llena, -1: código repetido
    public int registrar(Juguete j)
    {
        if(cant>=lista.length)
        {
            return 0;
        }
        if(buscarPorCodigo(j.getCodigo())!=-1)
        {
            return -1;
        }
        lista[cant]=j;
        cant++;
        return 1;
    }

    //1: modificado, -1: no existe
    public int modificar(String codigo, String nombre, int anoFab, double precioBase, int stock, String estado)
    {
        int pos=buscarPorCodigo(codigo);
        if(pos==-1)
        {
            return -1;
        }
        lista[pos].setNombre(nombre);
        lista[pos].setAnoFab(anoFab);
        lista[pos].setPrecioBase(precioBase);
        lista[pos].setStock(stock);
        lista[pos].setEstado(estado);
        lista[pos].actualizarEstado();
        return 1;
    }

    //elimina desplazando los elementos restantes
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

    //valida que el estado elegido sea coherente con el stock y las unidades apartadas ("" si es correcto)
    public String validarEstado(int stock, int apartados, String estado, boolean esNuevo)
    {
        if(esNuevo && estado.equals(Juguete.DISPONIBLE) && stock<1)
        {
            return "Un juguete Disponible debe tener stock de al menos 1 unidad.";
        }
        if(estado.equals(Juguete.VENDIDO) && stock>0)
        {
            return "Un juguete Vendido no puede tener unidades en stock (stock debe ser 0).";
        }
        if(estado.equals(Juguete.RESTAURACION) && apartados>0)
        {
            return "No se puede pasar a En Restauración: tiene "+apartados+" unidad(es) apartada(s) en una orden activa.";
        }
        return "";
    }

    //propone el siguiente código libre para un prefijo (FIG, CON, JUE)
    public String sugerirCodigo(String prefijo)
    {
        int mayor=0;
        for(int i=0;i<cant;i++)
        {
            String c=lista[i].getCodigo();
            if(c.startsWith(prefijo+"-"))
            {
                try
                {
                    int n=Integer.parseInt(c.substring(prefijo.length()+1));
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
            return prefijo+"-0"+mayor;
        }
        return prefijo+"-"+mayor;
    }

    public Juguete[] getLista()
    {
        return lista;
    }

    public int getCant()
    {
        return cant;
    }
}
