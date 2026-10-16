package campeonato.servicio;

import campeonato.modelo.Equipo;
import campeonato.modelo.Partido;
import campeonato.modelo.Posicion;
import campeonato.modelo.Resultado;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reglas del campeonato: inscripción de equipos, calendario, resultados y
 * tabla de posiciones.
 */
public class Campeonato {

    private final Repositorio<Equipo> equipos = new Repositorio<>("un equipo", Equipo::codigo);
    private final Repositorio<Partido> partidos = new Repositorio<>("un partido", Partido::numero);
    private final Clock reloj;

    public Campeonato(Clock reloj) {
        this.reloj = reloj;
    }

    public LocalDateTime ahora() {
        return LocalDateTime.now(reloj);
    }

    // Equipos

    public Equipo inscribir(Equipo datos) {
        exigirNombreLibre(datos);
        return equipos.crear(datos.conCodigo(equipos.siguienteCodigo()));
    }

    public Equipo modificarEquipo(Equipo equipo) {
        exigirNombreLibre(equipo);
        return equipos.actualizar(equipo);
    }

    public Equipo eliminarEquipo(int codigo) {
        if (partidos.listar().stream().anyMatch(p -> p.participa(codigo))) {
            throw new IllegalStateException("No se puede eliminar: el equipo tiene partidos en el calendario.");
        }
        return equipos.eliminar(codigo);
    }

    public List<Equipo> equipos() {
        return equipos.listar();
    }

    public Equipo equipo(int codigo) {
        return equipos.obtener(codigo);
    }

    // Partidos

    /** Programa un partido; ningún equipo puede jugar dos partidos el mismo día. */
    public Partido programar(int local, int visitante, LocalDateTime fecha, String estadio) {
        equipos.obtener(local);
        equipos.obtener(visitante);
        Partido nuevo = Partido.programado(partidos.siguienteCodigo(), local, visitante, fecha, estadio);
        for (int codigo : new int[] {local, visitante}) {
            boolean ocupado = partidos.listar().stream().anyMatch(p ->
                    p.participa(codigo) && p.fecha().toLocalDate().equals(fecha.toLocalDate()));
            if (ocupado) {
                throw new IllegalStateException(equipos.obtener(codigo).nombre() + " ya juega el "
                        + fecha.toLocalDate() + ".");
            }
        }
        return partidos.crear(nuevo);
    }

    /** Registra o corrige el marcador; solo para partidos cuya hora ya pasó. */
    public Partido registrarResultado(int numero, int golesLocal, int golesVisitante) {
        Partido partido = partidos.obtener(numero);
        if (partido.fecha().isAfter(ahora())) {
            throw new IllegalStateException("El partido " + numero + " todavía no se juega.");
        }
        return partidos.actualizar(partido.conResultado(new Resultado(golesLocal, golesVisitante)));
    }

    public Partido eliminarPartido(int numero) {
        return partidos.eliminar(numero);
    }

    public List<Partido> partidos() {
        return partidos.listar();
    }

    /** Tabla con todos los equipos inscritos, aunque aún no hayan jugado. */
    public List<Posicion> tablaPosiciones() {
        Map<Integer, Posicion> tabla = new LinkedHashMap<>();
        equipos.listar().forEach(e -> tabla.put(e.codigo(), Posicion.vacia(e)));
        for (Partido p : partidos.listar()) {
            if (p.jugado()) {
                Resultado r = p.resultado();
                tabla.computeIfPresent(p.codigoLocal(), (k, pos) -> pos.sumar(r.golesLocal(), r.golesVisitante()));
                tabla.computeIfPresent(p.codigoVisitante(), (k, pos) -> pos.sumar(r.golesVisitante(), r.golesLocal()));
            }
        }
        return tabla.values().stream().sorted(Posicion.ORDEN).toList();
    }

    private void exigirNombreLibre(Equipo equipo) {
        boolean repetido = equipos.listar().stream().anyMatch(e ->
                e.nombre().equalsIgnoreCase(equipo.nombre()) && e.codigo() != equipo.codigo());
        if (repetido) {
            throw new IllegalArgumentException("Ya hay un equipo llamado " + equipo.nombre());
        }
    }
}
