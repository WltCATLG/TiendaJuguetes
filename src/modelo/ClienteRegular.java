package modelo;

public class ClienteRegular extends Cliente
{
    //constructor:
    public ClienteRegular(String dni, String nombres, String apellidos, String telefono, String correo, int compras)
    {
        super(dni,nombres,apellidos,telefono,correo,compras);
    }

    //sobreescritura de los métodos abstractos del padre:
    @Override
    public double getDescuento()
    {
        return 0;
    }

    @Override
    public String getTipo()
    {
        return "Regular";
    }
}
