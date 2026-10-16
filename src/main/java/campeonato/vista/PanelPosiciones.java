package campeonato.vista;

import campeonato.controlador.PartidoControl;
import campeonato.modelo.Posicion;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Tabla de posiciones, calculada a partir de los resultados registrados.
 */
class PanelPosiciones extends JPanel {

    /** Posición en la tabla junto con los datos del equipo. */
    record Fila(int lugar, Posicion posicion) {
    }

    final ModeloTabla<Fila> modelo;
    private final PartidoControl control;

    PanelPosiciones(PartidoControl control) {
        super(new BorderLayout(0, 8));
        this.control = control;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        modelo = new ModeloTabla<Fila>()
                .numero("#", Fila::lugar)
                .columna("Equipo", f -> f.posicion().equipo().nombre())
                .numero("PJ", f -> f.posicion().jugados())
                .numero("PG", f -> f.posicion().ganados())
                .numero("PE", f -> f.posicion().empatados())
                .numero("PP", f -> f.posicion().perdidos())
                .numero("GF", f -> f.posicion().golesFavor())
                .numero("GC", f -> f.posicion().golesContra())
                .numero("DG", f -> String.format("%+d", f.posicion().diferencia()))
                .numero("Pts", f -> f.posicion().puntos());
        JTable tabla = modelo.crearTabla();
        for (int i = 0; i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(i == 1 ? 220 : 45);
        }
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(new JLabel("Victoria 3 puntos, empate 1. Desempate: diferencia de gol y luego goles a favor."),
                BorderLayout.PAGE_END);
        refrescar();
    }

    void refrescar() {
        List<Posicion> tabla = control.posiciones();
        modelo.mostrar(IntStream.range(0, tabla.size()).mapToObj(i -> new Fila(i + 1, tabla.get(i))).toList());
    }
}
