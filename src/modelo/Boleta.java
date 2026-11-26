package modelo;

public class Boleta extends Comprobante
{
    //constructor:
    public Boleta(int numero, Fecha fecha, Orden orden)
    {
        super(numero,fecha,orden);
    }

    //sobreescritura de los métodos abstractos del padre:
    @Override
    public String getTipo()
    {
        return "Boleta";
    }

    @Override
    public String getSerie()
    {
        return "B001";
    }

    @Override
    public String getDatosCliente()
    {
        return "Cliente: "+nombreCliente+"  DNI: "+dniCliente;
    }
}
