package modelo;

public abstract class Cliente extends Persona
{
    //constante: compras finalizadas necesarias para ser Coleccionista Frecuente
    public static final int MIN_COMPRAS=5;

    //atributos protegidos:
    protected String telefono, correo;
    protected int compras;

    //constructor:
    public Cliente(String dni, String nombres, String apellidos, String telefono, String correo, int compras)
    {
        super(dni,nombres,apellidos);
        this.telefono=telefono;
        this.correo=correo;
        this.compras=compras;
    }

    //métodos funcionales (cada tipo de cliente define su descuento):
    public abstract double getDescuento();

    public abstract String getTipo();

    public void sumarCompra()
    {
        compras++;
    }

    //sobreescritura del método del padre:
    @Override
    public String mostrarDatos()
    {
        return dni+" - "+getNombreCompleto()+" ("+getTipo()+", "+compras+" compras)";
    }

    //métodos de acceso:
    public String getTelefono()
    {
        return telefono;
    }

    public void setTelefono(String telefono)
    {
        this.telefono=telefono;
    }

    public String getCorreo()
    {
        return correo;
    }

    public void setCorreo(String correo)
    {
        this.correo=correo;
    }

    public int getCompras()
    {
        return compras;
    }

    public void setCompras(int compras)
    {
        this.compras=compras;
    }
}
