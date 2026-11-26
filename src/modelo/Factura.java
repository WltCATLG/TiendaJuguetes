package modelo;

public class Factura extends Comprobante
{
    //atributos privados:
    private String ruc, razonSocial;

    //constructor:
    public Factura(int numero, Fecha fecha, Orden orden)
    {
        super(numero,fecha,orden);
        this.ruc=orden.getRuc();
        this.razonSocial=orden.getRazonSocial();
    }

    //sobreescritura de los métodos abstractos del padre:
    @Override
    public String getTipo()
    {
        return "Factura";
    }

    @Override
    public String getSerie()
    {
        return "F001";
    }

    @Override
    public String getDatosCliente()
    {
        return "Razón social: "+razonSocial+"  RUC: "+ruc+"\nContacto: "+nombreCliente;
    }

    //métodos de acceso:
    public String getRuc()
    {
        return ruc;
    }

    public String getRazonSocial()
    {
        return razonSocial;
    }
}
