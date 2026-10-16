package campeonato.vista;

import campeonato.modelo.Equipo;
import campeonato.servicio.Campeonato;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Un campeonato de barrio a mitad de temporada: tres fechas jugadas y una por jugar.
 * Equipos y entrenadores son ficticios; el primer estadio es el de Cuenca.
 */
final class DatosEjemplo {

    private DatosEjemplo() {
    }

    static void cargar(Campeonato c) {
        int papitas = c.inscribir(new Equipo(0, "PapitasCrew", "Hugo Sarmiento", "Cuenca")).codigo();
        int condores = c.inscribir(new Equipo(0, "Los Cóndores", "Felipe Andrade", "Azogues")).codigo();
        int vecino = c.inscribir(new Equipo(0, "Deportivo El Vecino", "Martín Ochoa", "Cuenca")).codigo();
        int giron = c.inscribir(new Equipo(0, "Atlético Girón", "Lucas Peralta", "Girón")).codigo();

        // Tres fechas jugadas (hace 20, 13 y 6 días) y la cuarta mañana.
        LocalDateTime base = c.ahora().toLocalDate().minusDays(20).atTime(LocalTime.of(15, 0));
        int[][] fechas = {{papitas, condores, vecino, giron}, {papitas, vecino, condores, giron},
                {giron, papitas, vecino, condores}, {papitas, condores, giron, vecino}};
        int[][] goles = {{2, 1, 0, 0}, {1, 1, 3, 2}, {0, 3, 1, 2}};
        String[] estadios = {"Estadio Alejandro Serrano Aguilar", "Cancha sintética del barrio"};

        for (int f = 0; f < fechas.length; f++) {
            for (int m = 0; m < 2; m++) {
                int local = fechas[f][m * 2];
                int visitante = fechas[f][m * 2 + 1];
                var partido = c.programar(local, visitante, base.plusWeeks(f).plusHours(m * 2L), estadios[m]);
                if (f < goles.length) {
                    c.registrarResultado(partido.numero(), goles[f][m * 2], goles[f][m * 2 + 1]);
                }
            }
        }
    }
}
