package campeonato.modelo;

import java.util.Comparator;

/**
 * Fila de la tabla de posiciones de un equipo.
 */
public record Posicion(Equipo equipo, int ganados, int empatados, int perdidos, int golesFavor, int golesContra) {

    public static final int PUNTOS_VICTORIA = 3;
    public static final int PUNTOS_EMPATE = 1;

    /** Más puntos, luego mejor diferencia de gol, luego más goles a favor y por último el nombre. */
    public static final Comparator<Posicion> ORDEN = Comparator
            .comparingInt(Posicion::puntos).reversed()
            .thenComparing(Comparator.comparingInt(Posicion::diferencia).reversed())
            .thenComparing(Comparator.comparingInt(Posicion::golesFavor).reversed())
            .thenComparing(p -> p.equipo().nombre());

    public static Posicion vacia(Equipo equipo) {
        return new Posicion(equipo, 0, 0, 0, 0, 0);
    }

    /** Suma un partido jugado con los goles a favor y en contra de este equipo. */
    public Posicion sumar(int favor, int contra) {
        return new Posicion(equipo,
                ganados + (favor > contra ? 1 : 0),
                empatados + (favor == contra ? 1 : 0),
                perdidos + (favor < contra ? 1 : 0),
                golesFavor + favor, golesContra + contra);
    }

    public int jugados() {
        return ganados + empatados + perdidos;
    }

    public int diferencia() {
        return golesFavor - golesContra;
    }

    public int puntos() {
        return ganados * PUNTOS_VICTORIA + empatados * PUNTOS_EMPATE;
    }
}
