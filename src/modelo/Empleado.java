package modelo;

public class Empleado extends Persona
{
    //atributos privados:
    private String usuario, contrasena, rol;

    //constructor:
    public Empleado(String dni, String nombres, String apellidos, String usuario, String contrasena, String rol)
    {
        super(dni,nombres,apellidos);
        this.usuario=usuario;
        this.contrasena=contrasena;
        this.rol=rol;
    }

    //sobreescritura del método del padre:
    @Override
    public String mostrarDatos()
    {
        return dni+" - "+getNombreCompleto()+" ("+rol+")";
    }

    //métodos de acceso:
    public String getUsuario()
    {
        return usuario;
    }

    public void setUsuario(String usuario)
    {
        this.usuario=usuario;
    }

    public String getContrasena()
    {
        return contrasena;
    }

    public void setContrasena(String contrasena)
    {
        this.contrasena=contrasena;
    }

    public String getRol()
    {
        return rol;
    }

    public void setRol(String rol)
    {
        this.rol=rol;
    }
}
