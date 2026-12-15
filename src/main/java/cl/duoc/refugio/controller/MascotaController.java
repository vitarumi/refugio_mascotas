package cl.duoc.refugio.controller;

import cl.duoc.refugio.model.Gato;
import cl.duoc.refugio.model.Mascota;
import cl.duoc.refugio.model.Perro;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;

public class MascotaController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<Mascota> tblMascotas;
    @FXML private TableColumn<Mascota, String> colCodigo;
    @FXML private TableColumn<Mascota, String> colNombre;
    @FXML private TableColumn<Mascota, String> colTipo;
    @FXML private TableColumn<Mascota, String> colResultado;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cmbTipo;

    @FXML private VBox boxPerro;
    @FXML private TextField txtPesoPerro;

    @FXML private VBox boxGato;
    @FXML private TextField txtPesoGato;

    @FXML private Label lblMensaje;

    private final ObservableList<Mascota> listaMascotas = FXCollections.observableArrayList();
    private FilteredList<Mascota> listaFiltrada;
    private Mascota mascotaSeleccionada = null;
    private long siguienteId = 1;
    private boolean confirmandoEliminacion = false;

    @FXML
    public void initialize() {
        // 1. Cargar opciones del ComboBox y mostrar campos dinámicos según el tipo
        cmbTipo.setItems(FXCollections.observableArrayList("Perro", "Gato"));
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarCamposPorTipo(nuevo));

        // 2. Configurar columnas de la tabla
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colNombre.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNombre()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipo_Mascota()));
        colResultado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().obtenerPlazoSeguimiento()));

        // 3. Datos iniciales de prueba
        listaMascotas.add(new Perro(siguienteId++, "A-01", "Firulais", new BigDecimal("12.5")));
        listaMascotas.add(new Gato(siguienteId++, "B-02", "Mimi", new BigDecimal("4.2")));

        // 4. Filtro en tiempo real por código o nombre
        listaFiltrada = new FilteredList<>(listaMascotas, m -> true);
        tblMascotas.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, anterior, texto) -> {
            String filtro = (texto == null) ? "" : texto.trim().toLowerCase();
            listaFiltrada.setPredicate(m -> {
                if (filtro.isEmpty()) return true;
                return m.getCodigo().toLowerCase().contains(filtro)
                        || m.getNombre().toLowerCase().contains(filtro);
            });
        });

        // 5. Al seleccionar una fila de la tabla, cargar sus datos en el formulario
        tblMascotas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccion) -> {
            confirmandoEliminacion = false;
            if (seleccion != null) {
                cargarEnFormulario(seleccion);
            }
        });
    }

    @FXML
    private void onNuevo() {
        limpiarFormulario();
        mostrarMensaje("Listo para registrar una nueva mascota.", false);
        txtCodigo.requestFocus();
    }

    @FXML
    private void onGuardar() {
        confirmandoEliminacion = false;
        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText();
        String tipo = cmbTipo.getValue();

        if (tipo == null) {
            mostrarMensaje("Debe seleccionar un tipo (Perro o Gato).", true);
            return;
        }

        try {
            String textoPeso = tipo.equals("Perro") ? txtPesoPerro.getText() : txtPesoGato.getText();
            if (textoPeso == null || textoPeso.isBlank()) {
                mostrarMensaje("Debe ingresar el peso en kg.", true);
                return;
            }
            BigDecimal peso = new BigDecimal(textoPeso.trim());

            if (mascotaSeleccionada == null) {
                // Crear nuevo registro
                Mascota nueva = tipo.equals("Perro")
                        ? new Perro(siguienteId++, codigo, nombre, peso)
                        : new Gato(siguienteId++, codigo, nombre, peso);
                listaMascotas.add(nueva);
                mostrarMensaje("Mascota registrada correctamente.", false);
            } else {
                // Editar registro existente
                int indice = listaMascotas.indexOf(mascotaSeleccionada);
                Mascota actualizada = tipo.equals("Perro")
                        ? new Perro(mascotaSeleccionada.getId(), codigo, nombre, peso)
                        : new Gato(mascotaSeleccionada.getId(), codigo, nombre, peso);
                listaMascotas.set(indice, actualizada);
                mostrarMensaje("Mascota actualizada correctamente.", false);
            }

            limpiarFormulario();
            tblMascotas.refresh();

        } catch (NumberFormatException e) {
            mostrarMensaje("El peso debe ser un número válido (ej: 12.5).", true);
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarMensaje("Operación cancelada.", false);
    }

    @FXML
    private void onEliminar() {
        Mascota seleccion = tblMascotas.getSelectionModel().getSelectedItem();
        if (seleccion == null) {
            mostrarMensaje("Seleccione una mascota de la tabla para eliminar.", true);
            return;
        }

        if (!confirmandoEliminacion) {
            confirmandoEliminacion = true;
            mostrarMensaje("¿Eliminar a " + seleccion.getNombre() + "? Presione Eliminar otra vez para confirmar.", true);
            return;
        }

        listaMascotas.remove(seleccion);
        limpiarFormulario();
        mostrarMensaje("Mascota eliminada correctamente.", false);
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esPerro = "Perro".equals(tipo);
        boolean esGato = "Gato".equals(tipo);

        boxPerro.setVisible(esPerro);
        boxPerro.setManaged(esPerro);

        boxGato.setVisible(esGato);
        boxGato.setManaged(esGato);
    }

    private void cargarEnFormulario(Mascota m) {
        mascotaSeleccionada = m;
        txtCodigo.setText(m.getCodigo());
        txtNombre.setText(m.getNombre());

        if (m instanceof Perro p) {
            cmbTipo.setValue("Perro");
            txtPesoPerro.setText(p.getPesoKg().toString());
            txtPesoGato.clear();
        } else if (m instanceof Gato g) {
            cmbTipo.setValue("Gato");
            txtPesoGato.setText(g.getPesoKg().toString());
            txtPesoPerro.clear();
        }
        lblMensaje.setText("");
    }

    private void limpiarFormulario() {
        mascotaSeleccionada = null;
        confirmandoEliminacion = false;
        txtCodigo.clear();
        txtNombre.clear();
        cmbTipo.setValue(null);
        txtPesoPerro.clear();
        txtPesoGato.clear();
        actualizarCamposPorTipo(null);
        tblMascotas.getSelectionModel().clearSelection();
    }

    private void mostrarMensaje(String texto, boolean esError) {
        lblMensaje.setText(texto);
        lblMensaje.setStyle(esError ? "-fx-text-fill: #c0392b;" : "-fx-text-fill: #27ae60;");
    }
}

