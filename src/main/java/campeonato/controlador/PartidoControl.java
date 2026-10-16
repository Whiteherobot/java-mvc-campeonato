package campeonato.controlador;

import campeonato.modelo.Equipo;
import campeonato.modelo.Partido;
import campeonato.modelo.Posicion;
import campeonato.servicio.Campeonato;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;

public class PartidoControl {

    public static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final Campeonato campeonato;

    public PartidoControl(Campeonato campeonato) {
        this.campeonato = campeonato;
    }

    public Partido programar(Equipo local, Equipo visitante, String fecha, String hora, String estadio) {
        if (local == null || visitante == null) {
            throw new IllegalArgumentException("Seleccione los dos equipos");
        }
        return campeonato.programar(local.codigo(), visitante.codigo(), leer(fecha, hora), estadio);
    }

    public Partido registrarResultado(int numero, int golesLocal, int golesVisitante) {
        return campeonato.registrarResultado(numero, golesLocal, golesVisitante);
    }

    public Partido eliminar(int numero) {
        return campeonato.eliminarPartido(numero);
    }

    public List<Partido> listar() {
        return campeonato.partidos();
    }

    public List<Equipo> equipos() {
        return campeonato.equipos();
    }

    public Equipo equipo(int codigo) {
        return campeonato.equipo(codigo);
    }

    public List<Posicion> posiciones() {
        return campeonato.tablaPosiciones();
    }

    public LocalDateTime ahora() {
        return campeonato.ahora();
    }

    private static LocalDateTime leer(String fecha, String hora) {
        try {
            return LocalDateTime.of(LocalDate.parse(fecha.strip(), FECHA), LocalTime.parse(hora.strip(), HORA));
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Fecha u hora no válidas (use dd/mm/aaaa y hh:mm)");
        }
    }
}
