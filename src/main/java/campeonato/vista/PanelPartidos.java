package campeonato.vista;

import campeonato.controlador.PartidoControl;
import campeonato.modelo.Equipo;
import campeonato.modelo.Partido;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/**
 * Calendario: programar partidos y registrar sus resultados.
 */
class PanelPartidos extends JPanel {

    final JComboBox<Equipo> local = new JComboBox<>();
    final JComboBox<Equipo> visitante = new JComboBox<>();
    final JTextField fecha = new JTextField(9);
    final JTextField hora = new JTextField("15:00", 5);
    final JTextField estadio = new JTextField(14);
    final JButton programar = new JButton("Programar");

    final JSpinner golesLocal = new JSpinner(new SpinnerNumberModel(0, 0, 99, 1));
    final JSpinner golesVisitante = new JSpinner(new SpinnerNumberModel(0, 0, 99, 1));
    final JButton guardarResultado = new JButton("Guardar resultado");
    final JButton eliminar = new JButton("Eliminar partido");
    final JLabel seleccionado = new JLabel("Seleccione un partido");

    final ModeloTabla<Partido> modelo;
    final JTable tabla;

    private final PartidoControl control;
    private final Mensajes mensajes;

    PanelPartidos(PartidoControl control, Mensajes mensajes) {
        super(new BorderLayout(0, 8));
        this.control = control;
        this.mensajes = mensajes;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        modelo = new ModeloTabla<Partido>()
                .numero("N.º", Partido::numero)
                .columna("Fecha", p -> p.fecha().format(PartidoControl.FECHA) + " " + p.fecha().format(PartidoControl.HORA))
                .columna("Local", p -> control.equipo(p.codigoLocal()).nombre())
                .columna("Resultado", p -> p.jugado() ? p.resultado().toString() : "vs")
                .columna("Visitante", p -> control.equipo(p.codigoVisitante()).nombre())
                .columna("Estadio", Partido::estadio);
        tabla = modelo.crearTabla();
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarSeleccion();
            }
        });

        JPanel nuevo = new JPanel(new FlowLayout(FlowLayout.LEADING));
        nuevo.setBorder(BorderFactory.createTitledBorder("Programar partido"));
        nuevo.add(local);
        nuevo.add(new JLabel("vs"));
        nuevo.add(visitante);
        nuevo.add(new JLabel("Fecha"));
        nuevo.add(fecha);
        nuevo.add(new JLabel("Hora"));
        nuevo.add(hora);
        nuevo.add(new JLabel("Estadio"));
        nuevo.add(estadio);
        nuevo.add(programar);
        programar.addActionListener(e -> programar());
        fecha.setText(control.ahora().toLocalDate().plusDays(7).format(PartidoControl.FECHA));

        JPanel resultado = new JPanel(new FlowLayout(FlowLayout.LEADING));
        resultado.setBorder(BorderFactory.createTitledBorder("Resultado"));
        resultado.add(seleccionado);
        resultado.add(golesLocal);
        resultado.add(new JLabel("-"));
        resultado.add(golesVisitante);
        resultado.add(guardarResultado);
        resultado.add(eliminar);
        guardarResultado.addActionListener(e -> guardarResultado());
        eliminar.addActionListener(e -> eliminar());

        add(nuevo, BorderLayout.PAGE_START);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(resultado, BorderLayout.PAGE_END);
        refrescar();
    }

    void refrescar() {
        local.setModel(new DefaultComboBoxModel<>(control.equipos().toArray(Equipo[]::new)));
        visitante.setModel(new DefaultComboBoxModel<>(control.equipos().toArray(Equipo[]::new)));
        if (visitante.getItemCount() > 1) {
            visitante.setSelectedIndex(1);
        }
        modelo.mostrar(control.listar());
        mostrarSeleccion();
    }

    private Partido partidoSeleccionado() {
        int fila = tabla.getSelectedRow();
        return fila < 0 ? null : modelo.fila(fila);
    }

    private void mostrarSeleccion() {
        Partido p = partidoSeleccionado();
        guardarResultado.setEnabled(p != null);
        eliminar.setEnabled(p != null);
        if (p == null) {
            seleccionado.setText("Seleccione un partido");
            return;
        }
        seleccionado.setText(control.equipo(p.codigoLocal()).nombre() + " vs "
                + control.equipo(p.codigoVisitante()).nombre());
        golesLocal.setValue(p.jugado() ? p.resultado().golesLocal() : 0);
        golesVisitante.setValue(p.jugado() ? p.resultado().golesVisitante() : 0);
    }

    private void programar() {
        try {
            control.programar((Equipo) local.getSelectedItem(), (Equipo) visitante.getSelectedItem(),
                    fecha.getText(), hora.getText(), estadio.getText());
            refrescar();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            mensajes.error(ex.getMessage());
        }
    }

    private void guardarResultado() {
        Partido p = partidoSeleccionado();
        if (p == null) {
            return;
        }
        try {
            control.registrarResultado(p.numero(), (Integer) golesLocal.getValue(), (Integer) golesVisitante.getValue());
            int fila = tabla.getSelectedRow();
            refrescar();
            tabla.setRowSelectionInterval(fila, fila);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            mensajes.error(ex.getMessage());
        }
    }

    private void eliminar() {
        Partido p = partidoSeleccionado();
        if (p != null && mensajes.confirmar("¿Eliminar el partido " + p.numero() + "?")) {
            control.eliminar(p.numero());
            refrescar();
        }
    }
}
