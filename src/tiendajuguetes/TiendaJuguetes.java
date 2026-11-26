package tiendajuguetes;

import vista.VentanaLogin;

public class TiendaJuguetes
{
    public static void main(String[] args)
    {
        //look and feel Nimbus
        try
        {
            for(javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels())
            {
                if("Nimbus".equals(info.getName()))
                {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        }
        catch(Exception ex)
        {
        }
        //se muestra la ventana de inicio de sesión
        java.awt.EventQueue.invokeLater(new Runnable()
        {
            @Override
            public void run()
            {
                new VentanaLogin().setVisible(true);
            }
        });
    }
}
