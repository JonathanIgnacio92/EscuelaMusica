package cl.duoc.escuelamusica.controller;

import cl.duoc.escuelamusica.dao.PersistenciaException;
import cl.duoc.escuelamusica.model.Curso;
import cl.duoc.escuelamusica.model.CursoBateria;
import cl.duoc.escuelamusica.model.CursoGuitarra;
import cl.duoc.escuelamusica.model.CursoPiano;
import cl.duoc.escuelamusica.repository.CursoRepository;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.text.NumberFormat;
import java.util.Locale;

public class MainController {

    private final CursoRepository repository = new CursoRepository();

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreAlumno;
    @FXML private TextField txtProfesor;
    @FXML private ComboBox<String> cbJornada;
    @FXML private ComboBox<String> cbNivelTeoria;
    @FXML private CheckBox chkContratoAnual;

    @FXML private VBox panelGuitarra;
    @FXML private ComboBox<String> cbTipoGuitarra;
    @FXML private CheckBox chkGuitarraZurdo;

    @FXML private VBox panelPiano;
    @FXML private ComboBox<String> cbTipoPiano;
    @FXML private CheckBox chkModalidadCompartida;

    @FXML private VBox panelBateria;
    @FXML private ComboBox<String> cbTipoBateria;
    @FXML private CheckBox chkUsoBaquetasPropias;

    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;
    @FXML private TextField txtBuscar;

    @FXML private TableView<Curso> tabla;
    @FXML private TableColumn<Curso, Integer> colId;
    @FXML private TableColumn<Curso, String> colRut;
    @FXML private TableColumn<Curso, String> colNombreAlumno;
    @FXML private TableColumn<Curso, String> colTipo;
    @FXML private TableColumn<Curso, String> colProfesor;
    @FXML private TableColumn<Curso, String> colJornada;
    @FXML private TableColumn<Curso, String> colNivelTeoria;
    @FXML private TableColumn<Curso, String> colContrato;
    @FXML private TableColumn<Curso, String> colTotal;

    @FXML private Label lblMensaje;

    private final ObservableList<Curso> listaTabla = FXCollections.observableArrayList();
    private Curso cursoEnEdicion = null;

    @FXML
    public void initialize() {
        cbTipo.getItems().addAll("Curso Guitarra", "Curso Piano", "Curso Batería");
        cbJornada.getItems().addAll(
                "AM (09:00 - 12:00)",
                "PM (15:00 - 18:00)",
                "PM Vespertino (19:00 - 21:00)"
        );
        cbNivelTeoria.getItems().addAll("Básico", "Intermedio", "Avanzado");

        cbTipoGuitarra.getItems().addAll("Acústica", "Eléctrica");
        cbTipoPiano.getItems().addAll("Clásico", "Digital");
        cbTipoBateria.getItems().addAll("Acústica", "Electrónica");

        cbTipo.valueProperty().addListener((obs, ant, nuevo) -> actualizarFormulario());

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombreAlumno.setCellValueFactory(new PropertyValueFactory<>("nombreAlumno"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colProfesor.setCellValueFactory(new PropertyValueFactory<>("profesor"));
        colJornada.setCellValueFactory(new PropertyValueFactory<>("jornada"));
        colNivelTeoria.setCellValueFactory(new PropertyValueFactory<>("nivelTeoria"));
        colContrato.setCellValueFactory(new PropertyValueFactory<>("modalidadContrato"));

        colTotal.setCellValueFactory(datos -> {
            double total = datos.getValue().calcularCostoTotal();
            NumberFormat formato = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));
            return new SimpleStringProperty(formato.format(total));
        });

        tabla.setPlaceholder(new Label("No hay inscripciones para mostrar."));
        tabla.setItems(listaTabla);

        txtBuscar.textProperty().addListener((obs, ant, texto) -> filtrarTabla(texto));

        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void onGuardar() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            mostrarMensaje("Debe seleccionar un tipo de curso.", true);
            return;
        }

        try {
            Curso curso;
            if ("Curso Guitarra".equals(tipo)) {
                curso = new CursoGuitarra(
                        txtRut.getText(),
                        txtNombreAlumno.getText(),
                        txtProfesor.getText(),
                        cbJornada.getValue(),
                        cbNivelTeoria.getValue(),
                        chkContratoAnual.isSelected(),
                        cbTipoGuitarra.getValue(),
                        chkGuitarraZurdo.isSelected()
                );
            } else if ("Curso Piano".equals(tipo)) {
                curso = new CursoPiano(
                        txtRut.getText(),
                        txtNombreAlumno.getText(),
                        txtProfesor.getText(),
                        cbJornada.getValue(),
                        cbNivelTeoria.getValue(),
                        chkContratoAnual.isSelected(),
                        cbTipoPiano.getValue(),
                        chkModalidadCompartida.isSelected()
                );
            } else {
                curso = new CursoBateria(
                        txtRut.getText(),
                        txtNombreAlumno.getText(),
                        txtProfesor.getText(),
                        cbJornada.getValue(),
                        cbNivelTeoria.getValue(),
                        chkContratoAnual.isSelected(),
                        cbTipoBateria.getValue(),
                        chkUsoBaquetasPropias.isSelected()
                );
            }

            if (cursoEnEdicion == null) {
                repository.agregar(curso);
                mostrarMensaje("Inscripción registrada correctamente.", false);
            } else {
                curso.setId(cursoEnEdicion.getId());
                repository.actualizar(curso);
                mostrarMensaje("Inscripción actualizada correctamente.", false);
            }
            filtrarTabla(txtBuscar.getText());
            limpiarFormulario();

        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    @FXML
    private void onEditar() {
        Curso seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione una inscripción de la tabla para editar.", true);
            return;
        }

        cursoEnEdicion = seleccionado;
        btnGuardar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtRut.setText(seleccionado.getRut());
        txtNombreAlumno.setText(seleccionado.getNombreAlumno());
        txtProfesor.setText(seleccionado.getProfesor());
        cbJornada.setValue(seleccionado.getJornada());
        cbNivelTeoria.setValue(seleccionado.getNivelTeoria());
        chkContratoAnual.setSelected(seleccionado.isContratoAnual());

        if (seleccionado instanceof CursoGuitarra) {
            CursoGuitarra g = (CursoGuitarra) seleccionado;
            cbTipoGuitarra.setValue(g.getTipoGuitarra());
            chkGuitarraZurdo.setSelected(g.isGuitarraZurdo());
        } else if (seleccionado instanceof CursoPiano) {
            CursoPiano p = (CursoPiano) seleccionado;
            cbTipoPiano.setValue(p.getTipoPiano());
            chkModalidadCompartida.setSelected(p.isModalidadCompartida());
        } else if (seleccionado instanceof CursoBateria) {
            CursoBateria b = (CursoBateria) seleccionado;
            cbTipoBateria.setValue(b.getTipoBateria());
            chkUsoBaquetasPropias.setSelected(b.isUsoBaquetasPropias());
        }

        mostrarMensaje("Editando inscripción ID " + seleccionado.getId(), false);
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarMensaje("Edición cancelada.", false);
    }

    @FXML
    private void onEliminar() {
        Curso seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione una inscripción de la tabla para eliminar.", true);
            return;
        }

        try {
            repository.eliminar(seleccionado);
            filtrarTabla(txtBuscar.getText());
            mostrarMensaje("Inscripción eliminada correctamente.", false);
            if (cursoEnEdicion != null && cursoEnEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
        } catch (PersistenciaException | IllegalArgumentException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    private void cargarTabla() {
        try {
            repository.cargar();
            filtrarTabla("");
            int cantidad = repository.obtenerTodos().size();
            mostrarMensaje("Se cargaron " + cantidad + " inscripciones registradas.", false);
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    private void filtrarTabla(String texto) {
        String filtro = "";
        if (texto != null) {
            filtro = texto.trim().toLowerCase();
        }
        listaTabla.clear();

        for (Curso c : repository.obtenerTodos()) {
            if (filtro.isEmpty()
                    || c.getRut().toLowerCase().contains(filtro)
                    || c.getNombreAlumno().toLowerCase().contains(filtro)
                    || c.getProfesor().toLowerCase().contains(filtro)
                    || c.getTipo().toLowerCase().contains(filtro)
                    || c.getNivelTeoria().toLowerCase().contains(filtro)) {
                listaTabla.add(c);
            }
        }
    }

    private void actualizarFormulario() {
        String tipo = cbTipo.getValue();
        boolean esGuitarra = "Curso Guitarra".equals(tipo);
        boolean esPiano = "Curso Piano".equals(tipo);
        boolean esBateria = "Curso Batería".equals(tipo);

        panelGuitarra.setDisable(!esGuitarra);
        panelPiano.setDisable(!esPiano);
        panelBateria.setDisable(!esBateria);

        if (esGuitarra) {
            txtProfesor.setText("Profesor Guitarra");
        } else if (esPiano) {
            txtProfesor.setText("Profesor Piano");
        } else if (esBateria) {
            txtProfesor.setText("Profesor Batería");
        } else {
            txtProfesor.clear();
        }
    }

    private void limpiarFormulario() {
        cursoEnEdicion = null;
        btnGuardar.setText("Registrar");
        btnCancelar.setDisable(true);
        cbTipo.setDisable(false);
        cbTipo.getSelectionModel().clearSelection();
        txtRut.clear();
        txtNombreAlumno.clear();
        txtProfesor.clear();
        cbJornada.getSelectionModel().clearSelection();
        cbNivelTeoria.getSelectionModel().clearSelection();
        chkContratoAnual.setSelected(false);

        cbTipoGuitarra.getSelectionModel().clearSelection();
        chkGuitarraZurdo.setSelected(false);

        cbTipoPiano.getSelectionModel().clearSelection();
        chkModalidadCompartida.setSelected(false);

        cbTipoBateria.getSelectionModel().clearSelection();
        chkUsoBaquetasPropias.setSelected(false);

        actualizarFormulario();
        tabla.getSelectionModel().clearSelection();
    }

    private void mostrarMensaje(String mensaje, boolean error) {
        lblMensaje.setText(mensaje);
        if (error) {
            lblMensaje.setStyle("-fx-text-fill: #b91c1c; -fx-font-weight: bold;");
        } else {
            lblMensaje.setStyle("-fx-text-fill: #15803d; -fx-font-weight: bold;");
        }
    }
}