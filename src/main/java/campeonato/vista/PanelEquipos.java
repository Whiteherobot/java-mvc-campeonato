package campeonato.vista;

import campeonato.controlador.EquipoControl;
import campeonato.modelo.Equipo;

import javax.swing.JTextField;
import java.util.List;

class PanelEquipos extends PanelCrud<Equipo> {

    final JTextField nombre = new JTextField(16);
    final JTextField entrenador = new JTextField(16);
    final JTextField ciudad = new JTextField(12);

    private final EquipoControl control;

    PanelEquipos(EquipoControl control, Mensajes mensajes) {
        super("Equipo", new ModeloTabla<Equipo>()
                .numero("Código", Equipo::codigo)
                .columna("Equipo", Equipo::nombre)
                .columna("Entrenador", Equipo::entrenador)
                .columna("Ciudad", Equipo::ciudad), mensajes);
        this.control = control;
        agregarCampo("Nombre *", nombre);
        agregarCampo("Entrenador *", entrenador);
        agregarCampo("Ciudad", ciudad);
        refrescar();
        limpiar();
    }

    @Override
    protected List<Equipo> listar() {
        return control.listar();
    }

    @Override
    protected int codigo(Equipo e) {
        return e.codigo();
    }

    @Override
    protected void mostrarEnFormulario(Equipo e) {
        nombre.setText(e.nombre());
        entrenador.setText(e.entrenador());
        ciudad.setText(e.ciudad());
    }

    @Override
    protected void vaciarFormulario() {
        nombre.setText("");
        entrenador.setText("");
        ciudad.setText("");
    }

    @Override
    protected Equipo guardar(int codigo) {
        return control.guardar(codigo, nombre.getText(), entrenador.getText(), ciudad.getText());
    }

    @Override
    protected void eliminar(int codigo) {
        control.eliminar(codigo);
    }

    @Override
    protected String descripcion(Equipo e) {
        return "el equipo " + e.nombre();
    }
}
