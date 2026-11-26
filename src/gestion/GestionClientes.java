package gestion;

import modelo.Cliente;
import modelo.ClienteFrecuente;
import modelo.ClienteRegular;

public class GestionClientes
{
    //atributos privados:
    private Cliente[] lista;
    private int cant;

    //constructor:
    public GestionClientes()
    {
        lista=new Cliente[300];
        cant=0;
    }

    public int buscarPorDni(String dni)
    {
        int pos=-1;
        for(int i=0;i<cant;i++)
        {
            if(lista[i].getDni().equals(dni))
            {
                pos=i;
                break;
            }
        }
        return pos;
    }

    public Cliente obtener(String dni)
    {
        int pos=buscarPorDni(dni);
        if(pos==-1)
        {
            return null;
        }
        return lista[pos];
    }

    //1: registrado, 0: capacidad llena, -1: DNI repetido
    public int registrar(Cliente c)
    {
        if(cant>=lista.length)
        {
            return 0;
        }
        if(buscarPorDni(c.getDni())!=-1)
        {
            return -1;
        }
        lista[cant]=c;
        cant++;
        actualizarTipo(cant-1);
        return 1;
    }

    //1: modificado, -1: no existe
    public int modificar(String dni, String nombres, String apellidos, String telefono, String correo, int compras)
    {
        int pos=buscarPorDni(dni);
        if(pos==-1)
        {
            return -1;
        }
        lista[pos].setNombres(nombres);
        lista[pos].setApellidos(apellidos);
        lista[pos].setTelefono(telefono);
        lista[pos].setCorreo(correo);
        lista[pos].setCompras(compras);
        actualizarTipo(pos);
        return 1;
    }

    public int eliminar(String dni)
    {
        int pos=buscarPorDni(dni);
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

    //el tipo de cliente se actualiza solo: 5 o más compras = Coleccionista Frecuente
    public Cliente actualizarTipo(int pos)
    {
        Cliente c=lista[pos];
        if(c.getCompras()>=Cliente.MIN_COMPRAS && c instanceof ClienteRegular)
        {
            lista[pos]=new ClienteFrecuente(c.getDni(),c.getNombres(),c.getApellidos(),c.getTelefono(),c.getCorreo(),c.getCompras());
        }
        if(c.getCompras()<Cliente.MIN_COMPRAS && c instanceof ClienteFrecuente)
        {
            lista[pos]=new ClienteRegular(c.getDni(),c.getNombres(),c.getApellidos(),c.getTelefono(),c.getCorreo(),c.getCompras());
        }
        return lista[pos];
    }

    //suma una compra finalizada y devuelve el cliente vigente
    public Cliente registrarCompra(String dni)
    {
        int pos=buscarPorDni(dni);
        if(pos==-1)
        {
            return null;
        }
        lista[pos].sumarCompra();
        return actualizarTipo(pos);
    }

    //copia del arreglo ordenada de mayor a menor número de compras (selección)
    public Cliente[] ordenarPorCompras()
    {
        Cliente[] aux=new Cliente[cant];
        for(int i=0;i<cant;i++)
        {
            aux[i]=lista[i];
        }
        for(int i=0;i<cant-1;i++)
        {
            int pos=i;
            for(int j=i+1;j<cant;j++)
            {
                if(aux[j].getCompras()>aux[pos].getCompras())
                {
                    pos=j;
                }
            }
            Cliente temp=aux[i];
            aux[i]=aux[pos];
            aux[pos]=temp;
        }
        return aux;
    }

    public Cliente[] getLista()
    {
        return lista;
    }

    public int getCant()
    {
        return cant;
    }
}
