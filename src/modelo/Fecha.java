package modelo;

public class Fecha
{
    //atributos privados:
    private int dia, mes, anio;

    //constructor:
    public Fecha(int dia, int mes, int anio)
    {
        this.dia=dia;
        this.mes=mes;
        this.anio=anio;
    }

    //métodos funcionales:
    public static Fecha hoy()
    {
        java.time.LocalDate h=java.time.LocalDate.now();
        return new Fecha(h.getDayOfMonth(),h.getMonthValue(),h.getYear());
    }

    //convierte un texto dd/mm/aaaa en Fecha, devuelve null si el formato es incorrecto
    public static Fecha leer(String texto)
    {
        String[] p=texto.trim().split("/");
        if(p.length!=3)
        {
            return null;
        }
        try
        {
            return new Fecha(Integer.parseInt(p[0].trim()),Integer.parseInt(p[1].trim()),Integer.parseInt(p[2].trim()));
        }
        catch(NumberFormatException e)
        {
            return null;
        }
    }

    public static boolean esBisiesto(int a)
    {
        return (a%4==0 && a%100!=0) || a%400==0;
    }

    public static int diasDelMes(int m, int a)
    {
        int d;
        switch(m)
        {
            case 2:
                if(esBisiesto(a))
                {
                    d=29;
                }
                else
                {
                    d=28;
                }
                break;
            case 4: case 6: case 9: case 11:
                d=30;
                break;
            default:
                d=31;
        }
        return d;
    }

    public boolean esValida()
    {
        if(anio<1900 || anio>2100)
        {
            return false;
        }
        if(mes<1 || mes>12)
        {
            return false;
        }
        return dia>=1 && dia<=diasDelMes(mes,anio);
    }

    //cantidad de días transcurridos desde el 01/01/1900
    public int aDias()
    {
        int total=0;
        for(int a=1900;a<anio;a++)
        {
            if(esBisiesto(a))
            {
                total+=366;
            }
            else
            {
                total+=365;
            }
        }
        for(int m=1;m<mes;m++)
        {
            total+=diasDelMes(m,anio);
        }
        return total+dia;
    }

    //negativo si es anterior, 0 si es igual, positivo si es posterior
    public int compararCon(Fecha otra)
    {
        return aDias()-otra.aDias();
    }

    public int diferenciaDias(Fecha otra)
    {
        return aDias()-otra.aDias();
    }

    public Fecha sumarDias(int n)
    {
        int d=dia, m=mes, a=anio;
        for(int i=0;i<Math.abs(n);i++)
        {
            if(n>0)
            {
                d++;
                if(d>diasDelMes(m,a))
                {
                    d=1;
                    m++;
                    if(m>12)
                    {
                        m=1;
                        a++;
                    }
                }
            }
            else
            {
                d--;
                if(d<1)
                {
                    m--;
                    if(m<1)
                    {
                        m=12;
                        a--;
                    }
                    d=diasDelMes(m,a);
                }
            }
        }
        return new Fecha(d,m,a);
    }

    @Override
    public String toString()
    {
        String sd="";
        String sm="";
        if(dia<10)
        {
            sd="0";
        }
        if(mes<10)
        {
            sm="0";
        }
        return sd+dia+"/"+sm+mes+"/"+anio;
    }

    //métodos de acceso:
    public int getDia()
    {
        return dia;
    }

    public int getMes()
    {
        return mes;
    }

    public int getAnio()
    {
        return anio;
    }
}
