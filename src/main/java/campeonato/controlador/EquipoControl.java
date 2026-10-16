package campeonato.controlador;

import campeonato.modelo.Equipo;
import campeonato.servicio.Campeonato;

import java.util.List;

public class EquipoControl {

    private final Campeonato campeonato;

    public EquipoControl(Campeonato campeonato) {
        this.campeonato = campeonato;
    }

    /** Inscribe un equipo nuevo si el código es 0; si no, modifica el existente. */
    public Equipo guardar(int codigo, String nombre, String entrenador, String ciudad) {
        Equipo datos = new Equipo(codigo, nombre, entrenador, ciudad);
        return codigo == 0 ? campeonato.inscribir(datos) : campeonato.modificarEquipo(datos);
    }

    public Equipo eliminar(int codigo) {
        return campeonato.eliminarEquipo(codigo);
    }

    public List<Equipo> listar() {
        return campeonato.equipos();
    }
}
