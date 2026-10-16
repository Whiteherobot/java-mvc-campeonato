package campeonato.vista;

import campeonato.controlador.EquipoControl;
import campeonato.controlador.PartidoControl;
import campeonato.servicio.Campeonato;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.time.Clock;

/**
 * Ventana principal: posiciones, calendario y equipos.
 */
public class VentanaCampeonato extends JFrame implements Mensajes {

    public VentanaCampeonato() {
        super("Campeonato");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Campeonato campeonato = new Campeonato(Clock.systemDefaultZone());
        DatosEjemplo.cargar(campeonato);
        PartidoControl partidos = new PartidoControl(campeonato);
        EquipoControl equipos = new EquipoControl(campeonato);

        PanelPosiciones panelPosiciones = new PanelPosiciones(partidos);
        PanelPartidos panelPartidos = new PanelPartidos(partidos, this);
        PanelEquipos panelEquipos = new PanelEquipos(equipos, this);

        JTabbedPane pestanias = new JTabbedPane();
        pestanias.addTab("Posiciones", panelPosiciones);
        pestanias.addTab("Partidos", panelPartidos);
        pestanias.addTab("Equipos", panelEquipos);
        pestanias.addChangeListener(e -> {
            panelPosiciones.refrescar();
            panelPartidos.refrescar();
            panelEquipos.refrescar();
        });
        setContentPane(pestanias);
        setSize(980, 520);
        setLocationRelativeTo(null);
    }

    @Override
    public void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "No se pudo completar", JOptionPane.WARNING_MESSAGE);
    }

    @Override
    public void informacion(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Campeonato", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public boolean confirmar(String pregunta) {
        return JOptionPane.showConfirmDialog(this, pregunta, "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ignorada) {
                // Se usa el look and feel de Java.
            }
            new VentanaCampeonato().setVisible(true);
        });
    }
}
