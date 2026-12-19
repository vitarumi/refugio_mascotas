package cl.duoc.refugio.controller;

import cl.duoc.refugio.dao.MascotaRepository;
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
import cl.duoc.refugio.model.ValidacionException;

import java.math.BigDecimal;
import java.sql.SQLException;

public class MascotaController {

    // =========================================================================
    // 1. VÍNCULOS CON LA VISTA (FXML)
    // Puse @FXML en cada variable para conectar el código Java con los elementos
    // que tienen el mismo fx:id en mi archivo main-view.fxml.
    // =========================================================================
    @FXML private TextField txtBuscar;
    @FXML private TableView<Mascota> tblMascotas;
    @FXML private TableColumn<Mascota, String> colCodigo;
    @FXML private TableColumn<Mascota, String> colNombre;
    @FXML private TableColumn<Mascota, String> colTipo;
    @FXML private TableColumn<Mascota, String> colResultado;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cmbTipo;

    // Contenedores que muestro u oculto según si elijo Perro o Gato
    @FXML private VBox boxPerro;
    @FXML private TextField txtPesoPerro;

    @FXML private VBox boxGato;
    @FXML private TextField txtPesoGato;

    @FXML private Label lblMensaje;

    // =========================================================================
    // 2. CONEXIÓN A LA BASE DE DATOS Y ESTADO DE LA PANTALLA
    // =========================================================================

    // Conecté el repositorio de la EA3 para que el controlador nunca hable
    // directo con la base de datos, manteniendo el patrón DAO/Repository.
    private final MascotaRepository repository;

    public MascotaController(MascotaRepository repository) {
        this.repository = repository;
    }

    // Uso ObservableList porque avisa automáticamente a la tabla cuando algo cambia.
    private final ObservableList<Mascota> listaMascotas = FXCollections.observableArrayList();

    // Uso FilteredList como un "colador" encima de listaMascotas para el buscador.
    private FilteredList<Mascota> listaFiltrada;

    // Si es null estoy creando una mascota nueva; si tiene un objeto, la estoy editando.
    private Mascota mascotaSeleccionada = null;

    // Interruptor de seguridad para pedir confirmación antes de borrar en la misma vista.
    private boolean confirmandoEliminacion = false;

    // =========================================================================
    // 3. INITIALIZE: LO QUE SE EJECUTA AUTOMÁTICAMENTE AL ABRIR LA VENTANA
    // =========================================================================
    @FXML
    public void initialize() {
        // Cargo las opciones del ComboBox y pongo un listener para mostrar
        // solo el campo de peso que corresponde a Perro o Gato.
        cmbTipo.setItems(FXCollections.observableArrayList("Perro", "Gato"));
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarCamposPorTipo(nuevo));

        // Le indico a cada columna de la tabla qué dato del modelo debe mostrar.
        // En colResultado se ve el polimorfismo: Perro devuelve 7 días y Gato 14 días.
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo_Mascota()));
        colResultado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().obtenerPlazoSeguimiento()));

        // Envuelvo la lista principal en la lista filtrada y la conecto a la tabla.
        listaFiltrada = new FilteredList<>(listaMascotas, p -> true);
        tblMascotas.setItems(listaFiltrada);

        // Pongo un listener en el buscador para filtrar por código o nombre en tiempo real.
        txtBuscar.textProperty().addListener((obs, anterior, texto) -> {
            String filtro = (texto == null) ? "" : texto.trim().toLowerCase();
            listaFiltrada.setPredicate(m -> {
                if (filtro.isEmpty()) return true;
                return m.getCodigo().toLowerCase().contains(filtro)
                        || m.getNombre().toLowerCase().contains(filtro);
            });
        });

        // Pongo un listener en la tabla: al hacer clic en una fila, cargo sus datos en el formulario.
        tblMascotas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            if (seleccionada != null) {
                cargarEnFormulario(seleccionada);
            }
        });

        // Oculto los campos específicos al iniciar y traigo los datos reales desde la BD.
        actualizarCamposPorTipo(null);
        recargarTabla();
    }

    // =========================================================================
    // 4. EVENTOS DE LOS BOTONES (onAction en main-view.fxml)
    // =========================================================================

    @FXML
    private void onNuevo() {
        // Limpio el formulario y dejo mascotaSeleccionada en null para crear un registro nuevo.
        limpiarFormulario();
        mostrarMensaje("Listo para registrar una nueva mascota.", false);
    }

    @FXML
    private void onCancelar() {
        // Descarto cualquier cambio o selección actual sin tocar la base de datos.
        limpiarFormulario();
        mostrarMensaje("Operación cancelada.", false);
    }

    @FXML
    private void onGuardar() {
        confirmandoEliminacion = false;

        // Primero valido que los campos obligatorios no vengan vacíos.
        String codigo = txtCodigo.getText().trim();
        String nombre = txtNombre.getText().trim();
        String tipo = cmbTipo.getValue();

        if (codigo.isEmpty() || nombre.isEmpty() || tipo == null) {
            mostrarMensaje("Debe completar código, nombre y tipo de mascota.", true);
            return;
        }

        // Leo el campo de peso según el tipo seleccionado y valido que sea un número válido.
        String pesoTexto = tipo.equals("Perro") ? txtPesoPerro.getText().trim() : txtPesoGato.getText().trim();
        BigDecimal peso;
        try {
            peso = new BigDecimal(pesoTexto);
        } catch (NumberFormatException e) {
            mostrarMensaje("El peso debe ser un número válido (ej: 12.5).", true);
            return;
        }

        try {
            if (mascotaSeleccionada == null) {
                // CREAR: Instancio Perro o Gato con id 0 (la BD genera el ID) y llamo a repository.guardar().
                Mascota nueva = tipo.equals("Perro")
                        ? new Perro(0L, codigo, nombre, peso)
                        : new Gato(0L, codigo, nombre, peso);

                if (repository.guardar(nueva)) {
                    mostrarMensaje("Mascota guardada correctamente en la base de datos.", false);
                }
            } else {
                // EDITAR: Mantengo el ID original de la mascota seleccionada y llamo a repository.modificar().
                Mascota actualizada = tipo.equals("Perro")
                        ? new Perro(mascotaSeleccionada.getId(), codigo, nombre, peso)
                        : new Gato(mascotaSeleccionada.getId(), codigo, nombre, peso);

                if (repository.modificar(actualizada)) {
                    mostrarMensaje("Mascota actualizada correctamente.", false);
                }
            }

            // Vuelvo a consultar la BD para que la tabla refleje el cambio real y limpio el formulario.
            recargarTabla();
            limpiarFormulario();

        } catch (ValidacionException e) {
            // Capturo las validaciones del modelo (por ejemplo, peso negativo o cero).
            mostrarMensaje(e.getMessage(), true);
        } catch (SQLException e) {
            // Capturo errores de base de datos sin que la aplicación se caiga.
            mostrarMensaje("Error de base de datos al guardar: " + e.getMessage(), true);
        }
    }

    @FXML
    private void onEliminar() {
        Mascota seleccion = tblMascotas.getSelectionModel().getSelectedItem();
        if (seleccion == null) {
            mostrarMensaje("Seleccione una mascota de la tabla para eliminar.", true);
            return;
        }

        // Doble paso de confirmación en la misma vista para evitar borrados accidentales.
        if (!confirmandoEliminacion) {
            confirmandoEliminacion = true;
            mostrarMensaje("¿Seguro que desea eliminar a " + seleccion.getNombre() + "? Presione Eliminar otra vez para confirmar.", true);
            return;
        }

        try {
            // Llamo a repository.borrar() pasando el ID y recargo la tabla desde la BD.
            if (repository.borrar(seleccion.getId())) {
                recargarTabla();
                limpiarFormulario();
                mostrarMensaje("Mascota eliminada correctamente.", false);
            }
        } catch (SQLException e) {
            mostrarMensaje("Error al eliminar en la base de datos: " + e.getMessage(), true);
        }
    }

    // =========================================================================
    // 5. MÉTODOS AUXILIARES (PARA MANTENER EL CÓDIGO ORDENADO)
    // =========================================================================

    // Pide todas las mascotas al repositorio y refresca la lista observable de la tabla.
    private void recargarTabla() {
        try {
            listaMascotas.setAll(repository.obtenerTodas());
        } catch (SQLException e) {
            mostrarMensaje("No se pudieron cargar los datos de la BD: " + e.getMessage(), true);
        }
    }

    // Muestra solo el bloque de Perro o el de Gato, y oculta el otro sin dejar espacios vacíos.
    private void actualizarCamposPorTipo(String tipo) {
        boolean esPerro = "Perro".equals(tipo);
        boolean esGato = "Gato".equals(tipo);

        boxPerro.setVisible(esPerro);
        boxPerro.setManaged(esPerro);

        boxGato.setVisible(esGato);
        boxGato.setManaged(esGato);
    }

    // Rellena los campos de texto del formulario con los datos de la fila seleccionada.
    private void cargarEnFormulario(Mascota m) {
        mascotaSeleccionada = m;
        confirmandoEliminacion = false;

        txtCodigo.setText(m.getCodigo());
        txtNombre.setText(m.getNombre());

        if (m instanceof Perro perro) {
            cmbTipo.setValue("Perro");
            txtPesoPerro.setText(perro.getPesoKg().toString());
            txtPesoGato.clear();
        } else if (m instanceof Gato gato) {
            cmbTipo.setValue("Gato");
            txtPesoGato.setText(gato.getPesoKg().toString());
            txtPesoPerro.clear();
        }
        mostrarMensaje("Editando a: " + m.getNombre(), false);
    }

    // Resetea el formulario y la selección de la tabla.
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

    // Muestra avisos en rojo si es error, o en verde si salió bien.
    private void mostrarMensaje(String texto, boolean esError) {
        lblMensaje.setText(texto);
        lblMensaje.setStyle(esError ? "-fx-text-fill: #c0392b;" : "-fx-text-fill: #27ae60;");
    }
}

