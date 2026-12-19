package bicicletas.controller;

import bicicletas.dao.BicicletaDAOImpl;
import bicicletas.model.Bicicleta;
import bicicletas.model.Convencional;
import bicicletas.model.DatoBicicletaInvalidoException;
import bicicletas.model.Electrica;
import bicicletas.repository.BicicletaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private Label lblEstado;

    @FXML private TableView<Bicicleta> tablaBicicletas;
    @FXML private TableColumn<Bicicleta, String> colCodigo;
    @FXML private TableColumn<Bicicleta, String> colModelo;
    @FXML private TableColumn<Bicicleta, String> colTipo;
    @FXML private TableColumn<Bicicleta, String> colResultado;

    @FXML private Label lblFormTitulo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtModelo;
    @FXML private DatePicker dpFechaRegistro;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private VBox boxConvencional;
    @FXML private TextField txtMarchas;
    @FXML private VBox boxElectrica;
    @FXML private TextField txtAutonomia;
    @FXML private Label lblMensaje;

    @FXML private Button btnNuevo;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;
    @FXML private Button btnEliminar;

    private final BicicletaRepository repository = new BicicletaRepository(new BicicletaDAOImpl());
    private final ObservableList<Bicicleta> bicicletasObs = FXCollections.observableArrayList();
    private Bicicleta seleccionada;

    @FXML
    public void initialize() {
        configurarTabla();
        configurarCombos();
        configurarEventos();
        limpiarFormulario();
        refrescarTabla();
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colModelo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getModelo()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipo()));
        colResultado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getResultadoVisible()));
        tablaBicicletas.setItems(bicicletasObs);
    }

    private void configurarCombos() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "Convencional", "Electrica"));
        cmbFiltroTipo.setValue("Todos");

        cmbTipo.setItems(FXCollections.observableArrayList("Convencional", "Electrica"));
        cmbTipo.valueProperty().addListener((obs, oldVal, newVal) -> actualizarCamposTipo(newVal));
    }

    private void configurarEventos() {
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltro());
        cmbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltro());

        tablaBicicletas.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                cargarEnFormulario(newSel);
            }
        });
    }

    private void actualizarCamposTipo(String tipo) {
        boolean esConvencional = "Convencional".equals(tipo);
        boolean esElectrica = "Electrica".equals(tipo);

        boxConvencional.setVisible(esConvencional);
        boxConvencional.setManaged(esConvencional);

        boxElectrica.setVisible(esElectrica);
        boxElectrica.setManaged(esElectrica);
    }

    private void cargarEnFormulario(Bicicleta bici) {
        seleccionada = bici;
        lblFormTitulo.setText("Editando #" + bici.getId());
        txtCodigo.setText(bici.getCodigo());
        txtModelo.setText(bici.getModelo());
        dpFechaRegistro.setValue(bici.getFechaRegistro());
        cmbTipo.setValue(bici.getTipo());

        txtMarchas.clear();
        txtAutonomia.clear();

        if (bici instanceof Convencional conv) {
            txtMarchas.setText(String.valueOf(conv.getMarchas()));
        } else if (bici instanceof Electrica elec) {
            txtAutonomia.setText(String.valueOf(elec.getAutonomiaKm()));
        }

        btnEliminar.setDisable(false);
        lblMensaje.setText("");
    }

    @FXML
    private void onNuevo() {
        limpiarFormulario();
        txtCodigo.requestFocus();
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
    }

    @FXML
    private void onGuardar() {
        try {
            String tipo = cmbTipo.getValue();
            if (tipo == null || tipo.isBlank()) {
                throw new DatoBicicletaInvalidoException("Debe seleccionar el tipo de bicicleta.");
            }

            LocalDate fecha = dpFechaRegistro.getValue();
            if (fecha == null) {
                throw new DatoBicicletaInvalidoException("Debe ingresar una fecha de registro.");
            }

            Bicicleta biciConstruida = construirBicicletaDesdeFormulario(
                    seleccionada != null ? seleccionada.getId() : 0L,
                    tipo,
                    fecha
            );

            if (seleccionada == null) {
                repository.guardar(biciConstruida);
                lblEstado.setText("Registrada");
            } else {
                repository.actualizar(biciConstruida);
                lblEstado.setText("Actualizada");
            }

            refrescarTabla();
            limpiarFormulario();
            mostrarInfo("Operación realizada con éxito.");
        } catch (DatoBicicletaInvalidoException e) {
            lblMensaje.setText(e.getMessage());
        } catch (Exception e) {
            lblMensaje.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        if (seleccionada == null || seleccionada.getId() <= 0) {
            lblMensaje.setText("Seleccione una bicicleta de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar bicicleta " + seleccionada.getCodigo());
        confirmacion.setContentText("¿Seguro que deseas eliminar '" + seleccionada.getModelo() + "'?");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminar(seleccionada.getId());
                lblEstado.setText("Eliminada");
                refrescarTabla();
                limpiarFormulario();
            } catch (Exception e) {
                lblMensaje.setText("No se pudo eliminar: " + e.getMessage());
            }
        }
    }

    private Bicicleta construirBicicletaDesdeFormulario(long id, String tipo, LocalDate fecha) {
        String codigo = txtCodigo.getText();
        String modelo = txtModelo.getText();

        if ("Convencional".equals(tipo)) {
            int marchas = parsearEnteroPositivo(txtMarchas.getText(), "La cantidad de marchas debe ser un número entero positivo.");
            return id > 0
                    ? new Convencional(id, codigo, modelo, fecha, marchas)
                    : new Convencional(codigo, modelo, fecha, marchas);
        } else if ("Electrica".equals(tipo)) {
            int autonomia = parsearEnteroPositivo(txtAutonomia.getText(), "La autonomía debe ser un número entero positivo.");
            return id > 0
                    ? new Electrica(id, codigo, modelo, fecha, autonomia)
                    : new Electrica(codigo, modelo, fecha, autonomia);
        }
        throw new DatoBicicletaInvalidoException("Tipo no válido.");
    }

    private int parsearEnteroPositivo(String texto, String mensajeError) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new DatoBicicletaInvalidoException(mensajeError);
        }
        try {
            int valor = Integer.parseInt(texto.trim());
            if (valor <= 0) {
                throw new DatoBicicletaInvalidoException(mensajeError);
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new DatoBicicletaInvalidoException(mensajeError);
        }
    }

    private void aplicarFiltro() {
        try {
            List<Bicicleta> filtradas = repository.buscar(txtBuscar.getText(), cmbFiltroTipo.getValue());
            bicicletasObs.setAll(filtradas);
            lblEstado.setText(filtradas.size() + " registro(s)");
        } catch (IllegalStateException e) {
            // La interfaz puede utilizarse aunque MySQL todavía no esté disponible.
            bicicletasObs.clear();
            lblEstado.setText("Base de datos no conectada");
            lblMensaje.setText("La aplicación está funcionando sin conexión a la base de datos.");
        }
    }

    private void refrescarTabla() {
        aplicarFiltro();
    }

    private void limpiarFormulario() {
        seleccionada = null;
        tablaBicicletas.getSelectionModel().clearSelection();
        lblFormTitulo.setText("Nueva Bicicleta");
        txtCodigo.clear();
        txtModelo.clear();
        dpFechaRegistro.setValue(LocalDate.now());
        cmbTipo.setValue("Convencional");
        actualizarCamposTipo("Convencional");
        txtMarchas.clear();
        txtAutonomia.clear();
        lblMensaje.setText("");
        btnEliminar.setDisable(true);
    }

    private void mostrarInfo(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Inventario de Bicicletas");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
