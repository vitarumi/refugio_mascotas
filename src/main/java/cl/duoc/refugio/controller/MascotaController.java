package cl.duoc.refugio.controller;

import cl.duoc.refugio.dao.MascotaDaoImpl;
import cl.duoc.refugio.model.Gato;
import cl.duoc.refugio.model.Mascota;
import cl.duoc.refugio.model.Perro;
import cl.duoc.refugio.repository.MascotaRepository;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.sql.SQLException;

public class MascotaController {

    @FXML private TextField txtBuscar;

    @FXML private TableView<Mascota> tblMascotas;
    @FXML private TableColumn<Mascota, String> colCodigo;
    @FXML private TableColumn<Mascota, String> colNombre;
    @FXML private TableColumn<Mascota, String> colTipo;
    @FXML private TableColumn<Mascota, String> colPeso;
    @FXML private TableColumn<Mascota, String> colPlazo;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtPeso;
    @FXML private Label lblMensaje;

    private final MascotaRepository repository = new MascotaRepository(new MascotaDaoImpl());
    private final ObservableList<Mascota> masterList = FXCollections.observableArrayList();
    private FilteredList<Mascota> filteredList;
    private Mascota mascotaSeleccionada = null;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Perro", "Gato"));

        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colNombre.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNombre()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipo_Mascota()));
        colPlazo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().obtenerPlazoSeguimiento()));
        colPeso.setCellValueFactory(data -> {
            Mascota m = data.getValue();
            if (m instanceof Perro p) return new SimpleStringProperty(p.getPesoKg() + " kg");
            if (m instanceof Gato g) return new SimpleStringProperty(g.getPesoKg() + " kg");
            return new SimpleStringProperty("-");
        });

        filteredList = new FilteredList<>(masterList, p -> true);
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = (newVal == null) ? "" : newVal.toLowerCase().trim();
            filteredList.setPredicate(mascota -> {
                if (filtro.isEmpty()) return true;
                return mascota.getCodigo().toLowerCase().contains(filtro)
                        || mascota.getNombre().toLowerCase().contains(filtro);
            });
        });
        tblMascotas.setItems(filteredList);

        tblMascotas.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                cargarEnFormulario(newSel);
            }
        });

        cargarDatosDesdeBD();
    }

    private void cargarDatosDesdeBD() {
        try {
            masterList.setAll(repository.obtenerTodas());
            limpiarMensaje();
        } catch (SQLException e) {
            mostrarError("Error al conectar con Oracle: " + e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        try {
            String codigo = txtCodigo.getText();
            String nombre = txtNombre.getText();
            String tipo = cmbTipo.getValue();
            String pesoStr = txtPeso.getText();

            if (tipo == null) {
                mostrarError("Debe seleccionar el tipo de mascota (Perro o Gato).");
                return;
            }
            if (pesoStr == null || pesoStr.isBlank()) {
                mostrarError("El peso es obligatorio.");
                return;
            }

            BigDecimal peso;
            try {
                peso = new BigDecimal(pesoStr.trim().replace(",", "."));
            } catch (NumberFormatException ex) {
                mostrarError("El peso debe ser un número válido (ej: 12.5).");
                return;
            }

            long idActual = (mascotaSeleccionada != null) ? mascotaSeleccionada.getId() : 0L;

            Mascota mascota = "Perro".equals(tipo)
                    ? new Perro(idActual, codigo, nombre, peso)
                    : new Gato(idActual, codigo, nombre, peso);

            repository.guardar(mascota);
            cargarDatosDesdeBD();
            onLimpiar();
            mostrarExito(idActual == 0 ? "Mascota registrada correctamente." : "Mascota actualizada correctamente.");

        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (SQLException e) {
            if (e.getErrorCode() == 1) {
                mostrarError("Ya existe una mascota con ese código.");
            } else {
                mostrarError("Error de base de datos: " + e.getMessage());
            }
        }
    }

    @FXML
    private void onEliminar() {
        if (mascotaSeleccionada == null) {
            mostrarError("Seleccione una mascota de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar a " + mascotaSeleccionada.getNombre() + "?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                repository.eliminar(mascotaSeleccionada.getId());
                cargarDatosDesdeBD();
                onLimpiar();
                mostrarExito("Mascota eliminada.");
            } catch (SQLException e) {
                mostrarError("No se pudo eliminar: " + e.getMessage());
            }
        }
    }

    @FXML
    private void onLimpiar() {
        mascotaSeleccionada = null;
        txtCodigo.clear();
        txtNombre.clear();
        cmbTipo.setValue(null);
        cmbTipo.setDisable(false);
        txtPeso.clear();
        tblMascotas.getSelectionModel().clearSelection();
        limpiarMensaje();
    }

    private void cargarEnFormulario(Mascota m) {
        mascotaSeleccionada = m;
        txtCodigo.setText(m.getCodigo());
        txtNombre.setText(m.getNombre());
        cmbTipo.setValue(m.getTipo_Mascota());
        cmbTipo.setDisable(true);

        if (m instanceof Perro p) txtPeso.setText(p.getPesoKg().toString());
        if (m instanceof Gato g) txtPeso.setText(g.getPesoKg().toString());
        limpiarMensaje();
    }

    private void mostrarError(String msg) {
        lblMensaje.setStyle("-fx-text-fill: #d32f2f; -fx-font-weight: bold;");
        lblMensaje.setText(msg);
    }

    private void mostrarExito(String msg) {
        lblMensaje.setStyle("-fx-text-fill: #2e7d32; -fx-font-weight: bold;");
        lblMensaje.setText(msg);
    }

    private void limpiarMensaje() {
        lblMensaje.setText("");
    }
}