package campeonato.modelo;

import java.time.LocalDateTime;

/**
 * Partido programado entre dos equipos. Sin resultado mientras no se juegue.
 */
public record Partido(int numero, int codigoLocal, int codigoVisitante, LocalDateTime fecha,
                      String estadio, Resultado resultado) {

    public Partido {
        if (codigoLocal == codigoVisitante) {
            throw new IllegalArgumentException("Un equipo no puede jugar contra sí mismo");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("Ingrese la fecha del partido");
        }
        estadio = Validar.requerido(estadio, "Ingrese el estadio");
    }

    public static Partido programado(int numero, int local, int visitante, LocalDateTime fecha, String estadio) {
        return new Partido(numero, local, visitante, fecha, estadio, null);
    }

    public Partido conResultado(Resultado nuevo) {
        return new Partido(numero, codigoLocal, codigoVisitante, fecha, estadio, nuevo);
    }

    public boolean jugado() {
        return resultado != null;
    }

    public boolean participa(int codigoEquipo) {
        return codigoLocal == codigoEquipo || codigoVisitante == codigoEquipo;
    }
}
