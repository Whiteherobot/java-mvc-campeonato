package campeonato.servicio;

import campeonato.modelo.Equipo;
import campeonato.modelo.Partido;
import campeonato.modelo.Posicion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CampeonatoTest {

    private RelojManual reloj;
    private Campeonato c;
    private int a;
    private int b;
    private int d;

    @BeforeEach
    void preparar() {
        reloj = new RelojManual();
        c = new Campeonato(reloj);
        a = c.inscribir(new Equipo(0, "PapitasCrew", "Hugo", "Cuenca")).codigo();
        b = c.inscribir(new Equipo(0, "Los Cóndores", "Felipe", "Azogues")).codigo();
        d = c.inscribir(new Equipo(0, "Atlético Girón", "Lucas", "Girón")).codigo();
    }

    private LocalDateTime enDias(int dias) {
        return c.ahora().plusDays(dias);
    }

    @Test
    void noRepiteNombresAunqueCambienMayusculas() {
        assertThrows(IllegalArgumentException.class, () -> c.inscribir(new Equipo(0, "papitascrew", "X", "")));
    }

    @Test
    void unEquipoNoJuegaDosVecesElMismoDia() {
        c.programar(a, b, enDias(1), "Estadio");
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> c.programar(d, a, enDias(1).plusHours(3), "Cancha"));
        assertEquals(true, ex.getMessage().startsWith("PapitasCrew ya juega"));
        c.programar(d, a, enDias(2), "Cancha");
    }

    @Test
    void soloSeRegistraElResultadoDePartidosJugados() {
        Partido p = c.programar(a, b, enDias(1), "Estadio");
        assertThrows(IllegalStateException.class, () -> c.registrarResultado(p.numero(), 1, 0));
        reloj.avanzar(Duration.ofDays(2));
        c.registrarResultado(p.numero(), 1, 0);
        c.registrarResultado(p.numero(), 2, 2);   // corrección del marcador
        assertEquals("2 - 2", c.partidos().get(0).resultado().toString());
    }

    @Test
    void tablaDePosicionesConTodosLosEquipos() {
        Partido p1 = c.programar(a, b, enDias(-7), "Estadio");
        Partido p2 = c.programar(b, d, enDias(-1), "Estadio");
        c.programar(a, d, enDias(5), "Estadio");                // aún sin jugar
        c.registrarResultado(p1.numero(), 2, 1);
        c.registrarResultado(p2.numero(), 1, 1);

        List<Posicion> tabla = c.tablaPosiciones();
        assertEquals(List.of("PapitasCrew", "Atlético Girón", "Los Cóndores"),
                tabla.stream().map(p -> p.equipo().nombre()).toList());
        Posicion condores = tabla.get(2);
        assertEquals(2, condores.jugados());
        assertEquals(1, condores.puntos());
        assertEquals(-1, condores.diferencia());
    }

    @Test
    void noSeEliminaUnEquipoConPartidos() {
        c.programar(a, b, enDias(1), "Estadio");
        assertThrows(IllegalStateException.class, () -> c.eliminarEquipo(a));
        c.eliminarEquipo(d);
        assertEquals(2, c.equipos().size());
    }
}
