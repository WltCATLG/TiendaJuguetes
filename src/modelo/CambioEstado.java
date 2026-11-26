package modelo;

public class CambioEstado
{
    //atributos privados:
    private Fecha fecha;
    private String estado, usuario, detalle;

    //constructor:
    public CambioEstado(Fecha fecha, String estado, String usuario, String detalle)
    {
        this.fecha=fecha;
        this.estado=estado;
        this.usuario=usuario;
        this.detalle=detalle;
    }

    //métodos de acceso:
    public Fecha getFecha()
    {
        return fecha;
    }

    public String getEstado()
    {
        return estado;
    }

    public String getUsuario()
    {
        return usuario;
    }

    public String getDetalle()
    {
        return detalle;
    }
}
