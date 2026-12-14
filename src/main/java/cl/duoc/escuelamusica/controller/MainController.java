package cl.duoc.escuelamusica.controller;

import cl.duoc.escuelamusica.dao.PersistenciaException;
import cl.duoc.escuelamusica.model.Curso;
import cl.duoc.escuelamusica.model.CursoBateria;
import cl.duoc.escuelamusica.model.CursoGuitarra;
import cl.duoc.escuelamusica.model.CursoPiano;
import cl.duoc.escuelamusica.repository.CursoRepository;
import javafx.beans.property.SimpleStringProperty;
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

            repository.agregar(curso);
            mostrarMensaje("Inscripción registrada correctamente.", false);
            limpiarFormulario();

        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    private void cargarTabla() {
        try {
            repository.cargar();
            tabla.setItems(repository.obtenerTodos());
            int cantidad = repository.obtenerTodos().size();
            mostrarMensaje("Se cargaron " + cantidad + " inscripciones registradas.", false);
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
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