package modelo;

public abstract class Persona
{
    //atributos protegidos:
    protected String dni, nombres, apellidos;

    //constructor:
    public Persona(String dni, String nombres, String apellidos)
    {
        this.dni=dni;
        this.nombres=nombres;
        this.apellidos=apellidos;
    }

    //métodos funcionales:
    public String getNombreCompleto()
    {
        return nombres+" "+apellidos;
    }

    public abstract String mostrarDatos();

    //métodos de acceso:
    public String getDni()
    {
        return dni;
    }

    public void setDni(String dni)
    {
        this.dni=dni;
    }

    public String getNombres()
    {
        return nombres;
    }

    public void setNombres(String nombres)
    {
        this.nombres=nombres;
    }

    public String getApellidos()
    {
        return apellidos;
    }

    public void setApellidos(String apellidos)
    {
        this.apellidos=apellidos;
    }
}
