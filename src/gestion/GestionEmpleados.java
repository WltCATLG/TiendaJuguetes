package gestion;

import modelo.Empleado;

public class GestionEmpleados
{
    //atributos privados:
    private Empleado[] lista;
    private int cant;

    //constructor:
    public GestionEmpleados()
    {
        lista=new Empleado[50];
        cant=0;
        //empleados precargados para probar los tres roles desde el inicio
        registrar(new Empleado("11111111","Carlos","Mendoza","admin","123","Administrador"));
        registrar(new Empleado("22222222","Lucia","Torres","vend","123","Vendedor"));
        registrar(new Empleado("33333333","Jorge","Rojas","alma","123","Almacenero"));
        registrar(new Empleado("44444444","Marco","Vega","mvega","123","Vendedor"));
        registrar(new Empleado("55555555","Rosa","Diaz","rdiaz","123","Almacenero"));
    }

    //búsqueda por DNI (devuelve la posición o -1)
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

    //búsqueda por usuario, sin distinguir mayúsculas (devuelve la posición o -1)
    public int buscarPorUsuario(String usuario)
    {
        int pos=-1;
        for(int i=0;i<cant;i++)
        {
            if(lista[i].getUsuario().equalsIgnoreCase(usuario))
            {
                pos=i;
                break;
            }
        }
        return pos;
    }

    //1: registrado, 0: capacidad llena, -1: DNI repetido, -2: usuario repetido
    public int registrar(Empleado e)
    {
        if(cant>=lista.length)
        {
            return 0;
        }
        if(buscarPorDni(e.getDni())!=-1)
        {
            return -1;
        }
        if(buscarPorUsuario(e.getUsuario())!=-1)
        {
            return -2;
        }
        lista[cant]=e;
        cant++;
        return 1;
    }

    //1: modificado, -1: no existe, -2: usuario repetido, -3: se quedaría sin Administrador
    public int modificar(String dni, String nombres, String apellidos, String usuario, String contrasena, String rol)
    {
        int pos=buscarPorDni(dni);
        if(pos==-1)
        {
            return -1;
        }
        int posUsuario=buscarPorUsuario(usuario);
        if(posUsuario!=-1 && posUsuario!=pos)
        {
            return -2;
        }
        if(lista[pos].getRol().equals("Administrador") && !rol.equals("Administrador") && contarRol("Administrador")==1)
        {
            return -3;
        }
        lista[pos].setNombres(nombres);
        lista[pos].setApellidos(apellidos);
        lista[pos].setUsuario(usuario);
        lista[pos].setContrasena(contrasena);
        lista[pos].setRol(rol);
        return 1;
    }

    //1: eliminado, -1: no existe, -2: es el único Administrador
    public int eliminar(String dni)
    {
        int pos=buscarPorDni(dni);
        if(pos==-1)
        {
            return -1;
        }
        if(lista[pos].getRol().equals("Administrador") && contarRol("Administrador")==1)
        {
            return -2;
        }
        for(int i=pos;i<cant-1;i++)
        {
            lista[i]=lista[i+1];
        }
        lista[cant-1]=null;
        cant--;
        return 1;
    }

    //cuenta los empleados de un rol
    public int contarRol(String rol)
    {
        int c=0;
        for(int i=0;i<cant;i++)
        {
            if(lista[i].getRol().equals(rol))
            {
                c++;
            }
        }
        return c;
    }

    //devuelve el empleado con ese usuario (o null)
    public Empleado obtenerPorUsuario(String usuario)
    {
        int pos=buscarPorUsuario(usuario);
        if(pos==-1)
        {
            return null;
        }
        return lista[pos];
    }

    //valida las credenciales del inicio de sesión (devuelve el empleado o null)
    public Empleado validarLogin(String usuario, String contrasena)
    {
        for(int i=0;i<cant;i++)
        {
            if(lista[i].getUsuario().equals(usuario) && lista[i].getContrasena().equals(contrasena))
            {
                return lista[i];
            }
        }
        return null;
    }

    //métodos de acceso:
    public Empleado[] getLista()
    {
        return lista;
    }

    public int getCant()
    {
        return cant;
    }
}
