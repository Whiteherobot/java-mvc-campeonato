package campeonato.modelo;

/**
 * Marcador final de un partido.
 */
public record Resultado(int golesLocal, int golesVisitante) {

    public Resultado {
        if (golesLocal < 0 || golesVisitante < 0) {
            throw new IllegalArgumentException("Los goles no pueden ser negativos");
        }
    }

    @Override
    public String toString() {
        return golesLocal + " - " + golesVisitante;
    }
}
