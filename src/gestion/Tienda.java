package gestion;

import modelo.ClienteFrecuente;
import modelo.ClienteRegular;
import modelo.ConsolaRetro;
import modelo.Empleado;
import modelo.Fecha;
import modelo.FiguraAccion;
import modelo.JuegoMesa;
import modelo.Juguete;
import modelo.LineaOrden;
import modelo.Orden;
import modelo.PaqueteColeccionable;
import modelo.ServicioAdicional;

//clase controladora: reúne todos los arreglos de objetos del sistema
public class Tienda
{
    //atributos privados:
    private GestionEmpleados ge;
    private GestionJuguetes gj;
    private GestionClientes gc;
    private GestionServicios gs;
    private GestionPaquetes gp;
    private GestionComprobantes gcomp;
    private GestionOrdenes go;
    private GestionReportes gr;

    //constructor:
    public Tienda()
    {
        ge=new GestionEmpleados();
        gj=new GestionJuguetes();
        gc=new GestionClientes();
        gs=new GestionServicios();
        gp=new GestionPaquetes();
        gcomp=new GestionComprobantes();
        go=new GestionOrdenes(gj,gc,gs,gp,gcomp);
        gr=new GestionReportes(gj,gc,ge,go,gcomp);
        cargarDatosIniciales();
    }

    //datos de prueba para poder usar el sistema desde el inicio
    private void cargarDatosIniciales()
    {
        //figuras de acción
        gj.registrar(new FiguraAccion("FIG-01","Optimus Prime Transformers G1",1984,350,2,Juguete.DISPONIBLE));
        gj.registrar(new FiguraAccion("FIG-02","He-Man Amos del Universo",1982,220,2,Juguete.DISPONIBLE));
        gj.registrar(new FiguraAccion("FIG-03","Luke Skywalker Kenner",1978,480,1,Juguete.DISPONIBLE));
        gj.registrar(new FiguraAccion("FIG-04","Batman Super Powers",1985,150,3,Juguete.DISPONIBLE));
        gj.registrar(new FiguraAccion("FIG-05","Lion-O Thundercats",1985,180,1,Juguete.DISPONIBLE));
        gj.registrar(new FiguraAccion("FIG-06","Red Ranger Power Rangers",1994,90,4,Juguete.DISPONIBLE));
        gj.registrar(new FiguraAccion("FIG-07","Pikachu Hasbro",2000,60,5,Juguete.DISPONIBLE));
        //consolas retro
        gj.registrar(new ConsolaRetro("CON-01","Nintendo NES",1985,450,2,Juguete.DISPONIBLE));
        gj.registrar(new ConsolaRetro("CON-02","Sega Genesis",1989,380,2,Juguete.DISPONIBLE));
        gj.registrar(new ConsolaRetro("CON-03","Super Nintendo SNES",1991,420,1,Juguete.DISPONIBLE));
        gj.registrar(new ConsolaRetro("CON-04","Atari 2600",1977,520,1,Juguete.DISPONIBLE));
        gj.registrar(new ConsolaRetro("CON-05","PlayStation 1",1995,300,3,Juguete.DISPONIBLE));
        gj.registrar(new ConsolaRetro("CON-06","Game Boy Color",1998,200,2,Juguete.DISPONIBLE));
        gj.registrar(new ConsolaRetro("CON-07","Atari Lynx",1989,350,1,Juguete.RESTAURACION));
        //juegos de mesa
        gj.registrar(new JuegoMesa("JUE-01","Monopoly edición 1975",1975,160,2,Juguete.DISPONIBLE));
        gj.registrar(new JuegoMesa("JUE-02","Scrabble clásico",1980,90,3,Juguete.DISPONIBLE));
        gj.registrar(new JuegoMesa("JUE-03","Clue Cluedo",1972,130,1,Juguete.DISPONIBLE));
        gj.registrar(new JuegoMesa("JUE-04","Risk edición 1990",1990,110,2,Juguete.DISPONIBLE));
        gj.registrar(new JuegoMesa("JUE-05","Jenga",2000,60,3,Juguete.DISPONIBLE));
        //servicios adicionales
        gs.registrar(new ServicioAdicional("SER-01","Caja acrílica de protección",35,20));
        gs.registrar(new ServicioAdicional("SER-02","Envío express",25,30));
        gs.registrar(new ServicioAdicional("SER-03","Restauración de pintura",80,10));
        gs.registrar(new ServicioAdicional("SER-04","Certificado de autenticidad",20,15));
        //paquetes promocionales
        PaqueteColeccionable p1=new PaqueteColeccionable("PAQ-01","Kit Retro Gamer",650);
        p1.agregarJuguete(gj.obtener("CON-01"));
        p1.agregarJuguete(gj.obtener("CON-06"));
        p1.agregarServicio(gs.obtener("SER-01"));
        gp.registrar(p1);
        PaqueteColeccionable p2=new PaqueteColeccionable("PAQ-02","Set Ochentero",470);
        p2.agregarJuguete(gj.obtener("FIG-02"));
        p2.agregarJuguete(gj.obtener("FIG-04"));
        p2.agregarServicio(gs.obtener("SER-01"));
        p2.agregarServicio(gs.obtener("SER-04"));
        gp.registrar(p2);
        //clientes
        gc.registrar(new ClienteRegular("70123456","Ana","Quispe Rojas","987654321","ana.quispe@mail.com",0));
        gc.registrar(new ClienteRegular("71234567","Luis","Paredes Vega","986543210","luis.paredes@mail.com",3));
        gc.registrar(new ClienteFrecuente("72345678","María","Castillo Soto","985432109","maria.castillo@mail.com",6));
        gc.registrar(new ClienteFrecuente("73456789","Diego","Salas Ruiz","984321098","diego.salas@mail.com",9));
        gc.registrar(new ClienteRegular("74567890","Camila","Ortega Luna","983210987","camila.ortega@mail.com",1));
        cargarOrdenesIniciales();
    }

    //órdenes de ejemplo en distintos estados, creadas con las mismas reglas del sistema
    private void cargarOrdenesIniciales()
    {
        Fecha hoy=Fecha.hoy();
        Empleado v1=ge.obtenerPorUsuario("vend");
        Empleado v2=ge.obtenerPorUsuario("mvega");
        Empleado a1=ge.obtenerPorUsuario("alma");
        Empleado a2=ge.obtenerPorUsuario("rdiaz");
        //1: boleta finalizada
        LineaOrden[] l1={new LineaOrden(gj.obtener("CON-05"),1),new LineaOrden(gs.obtener("SER-01"),1)};
        Orden o=nueva("70123456",v1,"Venta","Tienda",hoy.sumarDias(-20),hoy.sumarDias(-18),"Boleta","","",l1);
        avanzar(o,v1,a1,hoy.sumarDias(-20),hoy.sumarDias(-19),hoy.sumarDias(-18));
        //2: factura finalizada con delivery y cliente frecuente
        LineaOrden[] l2={new LineaOrden(gj.obtener("FIG-01"),1),new LineaOrden(gj.obtener("JUE-02"),1),new LineaOrden(gs.obtener("SER-02"),1)};
        o=nueva("72345678",v2,"Venta","Delivery",hoy.sumarDias(-12),hoy.sumarDias(-10),"Factura","20123456789","Coleccionables del Sur S.A.C.",l2);
        avanzar(o,v2,a2,hoy.sumarDias(-12),hoy.sumarDias(-11),hoy.sumarDias(-10));
        //3: paquete apartado finalizado
        LineaOrden[] l3={new LineaOrden(gp.obtener("PAQ-01"),1)};
        o=nueva("71234567",v1,"Apartado","Tienda",hoy.sumarDias(-8),hoy.sumarDias(-6),"Boleta","","",l3);
        avanzar(o,v1,a1,hoy.sumarDias(-8),hoy.sumarDias(-7),hoy.sumarDias(-6));
        //4: finalizada de cliente frecuente
        LineaOrden[] l4={new LineaOrden(gj.obtener("FIG-03"),1),new LineaOrden(gs.obtener("SER-04"),1)};
        o=nueva("73456789",v2,"Venta","Tienda",hoy.sumarDias(-4),hoy.sumarDias(-3),"Boleta","","",l4);
        avanzar(o,v2,a2,hoy.sumarDias(-4),hoy.sumarDias(-4),hoy.sumarDias(-3));
        //5: pendiente
        LineaOrden[] l5={new LineaOrden(gj.obtener("CON-02"),1)};
        nueva("70123456",v1,"Venta","Tienda",hoy.sumarDias(-1),hoy.sumarDias(10),"Boleta","","",l5);
        //6: confirmada (deja apartado FIG-05)
        LineaOrden[] l6={new LineaOrden(gj.obtener("FIG-05"),1)};
        o=nueva("71234567",v2,"Venta","Delivery",hoy.sumarDias(-1),hoy.sumarDias(7),"Boleta","","",l6);
        go.confirmar(o.getNumero(),v2,hoy.sumarDias(-1));
        //7: en preparación
        LineaOrden[] l7={new LineaOrden(gj.obtener("JUE-01"),1),new LineaOrden(gs.obtener("SER-03"),1)};
        o=nueva("74567890",v1,"Apartado","Tienda",hoy.sumarDias(-2),hoy.sumarDias(3),"Boleta","","",l7);
        go.confirmar(o.getNumero(),v1,hoy.sumarDias(-2));
        go.preparar(o.getNumero(),a1,hoy.sumarDias(-1));
        //8: cancelada con 24 horas o más (adelanto devuelto)
        LineaOrden[] l8={new LineaOrden(gj.obtener("CON-04"),1)};
        o=nueva("73456789",v2,"Venta","Tienda",hoy.sumarDias(-5),hoy.sumarDias(15),"Boleta","","",l8);
        go.confirmar(o.getNumero(),v2,hoy.sumarDias(-5));
        go.cancelar(o.getNumero(),v2,hoy.sumarDias(-2));
        //9: cancelada el mismo día de la entrega (adelanto retenido)
        LineaOrden[] l9={new LineaOrden(gj.obtener("JUE-04"),1)};
        o=nueva("70123456",v1,"Venta","Tienda",hoy.sumarDias(-3),hoy.sumarDias(-1),"Boleta","","",l9);
        go.confirmar(o.getNumero(),v1,hoy.sumarDias(-3));
        go.cancelar(o.getNumero(),v1,hoy.sumarDias(-1));
    }

    private Orden nueva(String dni, Empleado vend, String modalidad, String entrega, Fecha f, Fecha fe,
                        String comp, String ruc, String razon, LineaOrden[] lineas)
    {
        return go.crear(gc.obtener(dni),vend,modalidad,entrega,f,fe,comp,ruc,razon,lineas,lineas.length);
    }

    //lleva la orden hasta Finalizada
    private void avanzar(Orden o, Empleado v, Empleado a, Fecha f1, Fecha f2, Fecha f3)
    {
        go.confirmar(o.getNumero(),v,f1);
        go.preparar(o.getNumero(),a,f2);
        go.finalizar(o.getNumero(),a,f3);
    }

    //métodos de acceso:
    public GestionEmpleados getGe()
    {
        return ge;
    }

    public GestionJuguetes getGj()
    {
        return gj;
    }

    public GestionClientes getGc()
    {
        return gc;
    }

    public GestionServicios getGs()
    {
        return gs;
    }

    public GestionPaquetes getGp()
    {
        return gp;
    }

    public GestionComprobantes getGcomp()
    {
        return gcomp;
    }

    public GestionOrdenes getGo()
    {
        return go;
    }

    public GestionReportes getGr()
    {
        return gr;
    }
}
