package campeonato.vista;

import campeonato.controlador.PartidoControl;
import campeonato.servicio.Campeonato;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PanelesTest {

    private final List<String> errores = new ArrayList<>();
    private final Mensajes mensajes = new Mensajes() {
        @Override
        public void error(String m) {
            errores.add(m);
        }

        @Override
        public void informacion(String m) {
        }

        @Override
        public boolean confirmar(String p) {
            return true;
        }
    };

    private PartidoControl control;

    @BeforeEach
    void preparar() {
        Campeonato campeonato = new Campeonato(Clock.systemDefaultZone());
        DatosEjemplo.cargar(campeonato);
        control = new PartidoControl(campeonato);
    }

    @Test
    void tablaDeLosDatosDeEjemplo() {
        PanelPosiciones panel = new PanelPosiciones(control);
        assertEquals("PapitasCrew", panel.modelo.getValueAt(0, 1));
        assertEquals(7, panel.modelo.getValueAt(0, 9));
        assertEquals("+4", panel.modelo.getValueAt(0, 8));
        assertEquals("Los Cóndores", panel.modelo.getValueAt(1, 1));
        assertEquals("Deportivo El Vecino", panel.modelo.getValueAt(2, 1));
        assertEquals(1, panel.modelo.getValueAt(3, 9));
    }

    @Test
    void registrarResultadoCambiaLaTabla() {
        PanelPartidos partidos = new PanelPartidos(control, mensajes);
        partidos.tabla.setRowSelectionInterval(6, 6);   // fecha 4: aún no se juega
        partidos.golesLocal.setValue(1);
        partidos.guardarResultado.doClick();
        assertTrue(errores.get(0).contains("todavía no se juega"));

        partidos.tabla.setRowSelectionInterval(1, 1);   // Deportivo El Vecino 0-0 Atlético Girón
        partidos.golesLocal.setValue(2);
        partidos.guardarResultado.doClick();
        assertEquals("2 - 0", partidos.modelo.getValueAt(1, 3));
        assertEquals(4, new PanelPosiciones(control).modelo.getValueAt(2, 9));   // El Vecino: empate → victoria, de 2 a 4 puntos
    }

    @Test
    void programarValidaLaFecha() {
        PanelPartidos partidos = new PanelPartidos(control, mensajes);
        partidos.estadio.setText("Cancha");
        partidos.fecha.setText("31/02/2027");
        partidos.programar.doClick();
        assertTrue(errores.get(0).startsWith("Fecha u hora no válidas"));
    }
}
