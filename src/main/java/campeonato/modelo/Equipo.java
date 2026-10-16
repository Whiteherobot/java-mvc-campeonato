package campeonato.modelo;

/**
 * Equipo inscrito en el campeonato. El código lo asigna el sistema.
 */
public record Equipo(int codigo, String nombre, String entrenador, String ciudad) {

    public Equipo {
        nombre = Validar.requerido(nombre, "Ingrese el nombre del equipo");
        entrenador = Validar.requerido(entrenador, "Ingrese el entrenador");
        ciudad = Validar.opcional(ciudad);
    }

    public Equipo conCodigo(int nuevoCodigo) {
        return new Equipo(nuevoCodigo, nombre, entrenador, ciudad);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
