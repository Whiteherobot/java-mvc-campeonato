package campeonato.modelo;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PosicionTest {

    private final Equipo a = new Equipo(1, "A", "Entrenador", "");
    private final Equipo b = new Equipo(2, "B", "Entrenador", "");
    private final Equipo c = new Equipo(3, "C", "Entrenador", "");

    @Test
    void sumaPartidosYCalculaPuntos() {
        Posicion p = Posicion.vacia(a).sumar(2, 1).sumar(0, 0).sumar(1, 3);
        assertEquals(3, p.jugados());
        assertEquals(1, p.ganados());
        assertEquals(1, p.empatados());
        assertEquals(1, p.perdidos());
        assertEquals(4, p.puntos());
        assertEquals(-1, p.diferencia());
    }

    @Test
    void desempataPorDiferenciaYLuegoPorGolesAFavor() {
        Posicion conMasDiferencia = Posicion.vacia(a).sumar(3, 0);   // 3 pts, +3
        Posicion conMasGoles = Posicion.vacia(b).sumar(5, 3);        // 3 pts, +2, 5 GF
        Posicion conMenosGoles = Posicion.vacia(c).sumar(2, 0);      // 3 pts, +2, 2 GF
        List<Posicion> orden = List.of(conMenosGoles, conMasGoles, conMasDiferencia).stream()
                .sorted(Posicion.ORDEN).toList();
        assertEquals(List.of("A", "B", "C"), orden.stream().map(p -> p.equipo().nombre()).toList());
    }

    @Test
    void validaPartidoYResultado() {
        assertThrows(IllegalArgumentException.class,
                () -> Partido.programado(1, 1, 1, java.time.LocalDateTime.now(), "Estadio"));
        assertThrows(IllegalArgumentException.class, () -> new Resultado(-1, 0));
    }
}
