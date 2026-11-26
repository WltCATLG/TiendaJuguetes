package modelo;

public class ClienteFrecuente extends Cliente
{
    //constructor:
    public ClienteFrecuente(String dni, String nombres, String apellidos, String telefono, String correo, int compras)
    {
        super(dni,nombres,apellidos,telefono,correo,compras);
    }

    //sobreescritura de los métodos abstractos del padre:
    @Override
    public double getDescuento()
    {
        return 0.10;
    }

    @Override
    public String getTipo()
    {
        return "Coleccionista Frecuente";
    }
}
