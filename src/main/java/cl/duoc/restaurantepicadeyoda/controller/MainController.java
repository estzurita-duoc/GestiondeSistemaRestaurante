package cl.duoc.restaurantepicadeyoda.controller;

import cl.duoc.restaurantepicadeyoda.App;
import cl.duoc.restaurantepicadeyoda.dao.MenuRepository;
import cl.duoc.restaurantepicadeyoda.dao.PersistenciaException;
import cl.duoc.restaurantepicadeyoda.modelo.Almuerzo;
import cl.duoc.restaurantepicadeyoda.modelo.Desayuno;
import cl.duoc.restaurantepicadeyoda.modelo.Menu;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;

public class MainController {

    private MenuRepository repository;

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtCantidad;
    @FXML private CheckBox chkAgregadoDesayuno;
    @FXML private CheckBox chkParaLlevar;
    @FXML private CheckBox chkAgregadoAlmuerzo;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TextField txtBuscar;

    @FXML private TableView<Menu> tabla;
    @FXML private TableColumn<Menu, Integer> colId;
    @FXML private TableColumn<Menu, String> colTipo;
    @FXML private TableColumn<Menu, String> colDescripcion;
    @FXML private TableColumn<Menu, Integer> colCantidad;
    @FXML private TableColumn<Menu, String> colDetalle;
    @FXML private TableColumn<Menu, String> colCosto;

    @FXML private Label lblMensaje;

    private final ObservableList<Menu> listaMenus = FXCollections.observableArrayList();
    private FilteredList<Menu> listaFiltrada;
    private Menu enEdicion;

    public void setRepository(MenuRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("El repositorio no puede ser nulo.");
        }
        this.repository = repository;
        cargarTabla();
    }

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Desayuno.TIPO, Almuerzo.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colDescripcion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));
        colCantidad.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCantidad()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(obtenerDetalle(c.getValue())));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoMenu())));
        tabla.setPlaceholder(new Label("No hay menús para mostrar."));

        listaFiltrada = new FilteredList<>(listaMenus, m -> true);
        SortedList<Menu> listaOrdenada = new SortedList<>(listaFiltrada);
        listaOrdenada.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(listaOrdenada);

        txtBuscar.textProperty().addListener((obs, anterior, texto) -> {
            String filtro = (texto == null) ? "" : texto.trim().toLowerCase();
            listaFiltrada.setPredicate(menu -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                return menu.getDescripcion().toLowerCase().contains(filtro)
                        || menu.getTipo().toLowerCase().contains(filtro);
            });
        });

        limpiarFormulario();
    }

    @FXML
    private void onRegistrar() {
        Menu menu;
        try {
            menu = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                repository.insertar(menu);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(menu) + " registrado correctamente.");
            } else {
                menu.setId(enEdicion.getId());
                repository.actualizar(menu);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(menu) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onVerDetalle() {
        Menu seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona un menú de la tabla para ver su detalle.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("detalle-view.fxml"));
            Scene scene = new Scene(loader.load());

            DetalleController detalleController = loader.getController();
            detalleController.setMenu(
                    seleccionada,
                    obtenerDetalle(seleccionada),
                    formatearCosto(seleccionada.calcularCostoMenu())
            );

            Stage stage = new Stage();
            stage.setTitle("Detalle — " + seleccionada.getDescripcion());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tabla.getScene().getWindow());
            stage.setScene(scene);
            stage.showAndWait();
        } catch (IOException e) {
            mostrarError("No fue posible abrir la ventana de detalle.");
        }
    }

    @FXML
    private void onEditar() {
        Menu seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona un menú de la tabla para editar.");
            return;
        }
        enEdicion = seleccionada;
        cbTipo.setValue(seleccionada.getTipo());
        cbTipo.setDisable(true);
        txtDescripcion.setText(seleccionada.getDescripcion());
        txtCantidad.setText(String.valueOf(seleccionada.getCantidad()));
        if (seleccionada instanceof Desayuno desayuno) {
            chkAgregadoDesayuno.setSelected(desayuno.isAgregadoDesayuno());
            chkParaLlevar.setSelected(desayuno.isParaLlevar());
        } else if (seleccionada instanceof Almuerzo almuerzo) {
            chkAgregadoAlmuerzo.setSelected(almuerzo.isAgregadoAlmuerzo());
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtDescripcion.requestFocus();
        mostrarInfo("Editando " + describir(seleccionada)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Menu seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona un menú de la tabla para eliminar.");
            return;
        }
        try {
            repository.eliminar(seleccionada.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionada.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionada) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            listaMenus.setAll(repository.obtenerTodos());
        } catch (PersistenciaException e) {
            listaMenus.clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private Menu crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo.");
        }
        String descripcion = txtDescripcion.getText();
        int cantidad = leerEntero(txtCantidad.getText(), "Cantidad: debe ser un número entero.");

        if (Desayuno.TIPO.equals(tipo)) {
            return new Desayuno(descripcion, cantidad, chkAgregadoDesayuno.isSelected(), chkParaLlevar.isSelected());
        }
        return new Almuerzo(descripcion, cantidad, chkAgregadoAlmuerzo.isSelected());
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private String obtenerDetalle(Menu m) {
        if (m instanceof Desayuno d) {
            return (d.isAgregadoDesayuno() ? "Con agregado (+$1.000 c/u)" : "Sin agregado") +
                    (d.isParaLlevar() ? " | Para llevar (+$500)" : " | En local");
        } else if (m instanceof Almuerzo a) {
            return a.isAgregadoAlmuerzo() ? "Con postre y jugo (+$1.500 c/u)" : "Solo plato fondo";
        }
        return "";
    }

    private void actualizarCamposPorTipo() {
        boolean esTipo1 = Desayuno.TIPO.equals(cbTipo.getValue());
        boolean esTipo2 = Almuerzo.TIPO.equals(cbTipo.getValue());
        chkAgregadoDesayuno.setDisable(!esTipo1);
        chkParaLlevar.setDisable(!esTipo1);
        chkAgregadoAlmuerzo.setDisable(!esTipo2);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtDescripcion.clear();
        txtCantidad.clear();
        chkAgregadoDesayuno.setSelected(false);
        chkParaLlevar.setSelected(false);
        chkAgregadoAlmuerzo.setSelected(false);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Menu registro) {
        return registro.getDescripcion() + " (" + registro.getTipo() + ")";
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}