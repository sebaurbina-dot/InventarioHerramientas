
package cl.duoc.herramientas;

import cl.duoc.herramientas.model.*;
import cl.duoc.herramientas.persistence.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.sql.SQLException;

public class HelloController {

    @FXML private TableView<Herramienta> tablaHerramientas;
    @FXML private TableColumn<Herramienta, String> colCodigo;
    @FXML private TableColumn<Herramienta, String> colNombre;
    @FXML private TableColumn<Herramienta, String> colTipo;
    @FXML private TableColumn<Herramienta, String> colGarantia;

    @FXML private TextField txtBuscar;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtGarantia;
    @FXML private Label lblGarantia;

    private final ObservableList<Herramienta> herramientas =
            FXCollections.observableArrayList();

    private final FilteredList<Herramienta> filtradas =
            new FilteredList<>(herramientas);

    private final HerramientaRepository repositorio =
            new HerramientaRepository(new HerramientaDAOImpl());

    private final Inventario inventario = new Inventario();

    @FXML
    private void initialize() {

        colCodigo.setCellValueFactory(datos ->
                new SimpleStringProperty(datos.getValue().getCodigo()));

        colNombre.setCellValueFactory(datos ->
                new SimpleStringProperty(datos.getValue().getNombre()));

        colTipo.setCellValueFactory(datos ->
                new SimpleStringProperty(datos.getValue().getClass().getSimpleName()));

        colGarantia.setCellValueFactory(datos ->
                new SimpleStringProperty("$" +
                        NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CL"))
                                .format(datos.getValue().calcularGarantia())));

        cmbTipo.getItems().addAll("Manual", "Electrica");

        cmbTipo.valueProperty().addListener((observable, anterior, nuevo) -> {
            if ("Electrica".equals(nuevo)) {
                lblGarantia.setText("Valor de reposicion:");
            } else {
                lblGarantia.setText("Garantia fija:");
            }
            txtGarantia.clear();
        });

        tablaHerramientas.setItems(filtradas);

        txtBuscar.textProperty().addListener((observable, anterior, nuevo) -> {
            String buscar = nuevo.trim().toLowerCase();

            filtradas.setPredicate(h ->
                    h.getCodigo().toLowerCase().contains(buscar) ||
                            h.getNombre().toLowerCase().contains(buscar));
        });

        tablaHerramientas.getSelectionModel()
                .selectedItemProperty().addListener((observable, anterior, h) -> {

                    if (h == null) {
                        return;
                    }

                    txtCodigo.setText(h.getCodigo());
                    txtNombre.setText(h.getNombre());

                    if (h instanceof Manual manual) {
                        cmbTipo.setValue("Manual");
                        txtGarantia.setText(manual.getGarantiaFija().toPlainString());
                    } else if (h instanceof Electrica electrica) {
                        cmbTipo.setValue("Electrica");
                        txtGarantia.setText(electrica.getValorReposicion().toPlainString());
                    }
                });

        cargarHerramientas();
    }

    private void cargarHerramientas() {
        try {
            herramientas.setAll(repositorio.listar());
        } catch (SQLException e) {
            mostrarError("Error al cargar: " + e.getMessage());
        }
    }

    @FXML
    private void onNuevo() {
        tablaHerramientas.getSelectionModel().clearSelection();
        txtCodigo.clear();
        txtNombre.clear();
        cmbTipo.getSelectionModel().clearSelection();
        txtGarantia.clear();
        txtBuscar.requestFocus();
    }

    @FXML
    private void onCancelar() {
        onNuevo();
    }

    @FXML
    private void onGuardar() {

        String codigo = txtCodigo.getText().trim();
        String nombre = txtNombre.getText().trim();
        String tipo = cmbTipo.getValue();

        try {

            if (tipo == null) {
                mostrarError("Seleccione un tipo de herramienta.");
                return;
            }

            BigDecimal monto = new BigDecimal(
                    txtGarantia.getText().trim().replace(",", "."));

            inventario.validar(codigo, nombre, monto);

            Herramienta seleccionada =
                    tablaHerramientas.getSelectionModel().getSelectedItem();

            for (Herramienta h : herramientas) {
                if (h != seleccionada &&
                        h.getCodigo().equalsIgnoreCase(codigo)) {
                    mostrarError("El codigo ya existe.");
                    return;
                }
            }

            long id = seleccionada == null ? 0 : seleccionada.getId();

            Herramienta nueva;

            if ("Manual".equals(tipo)) {
                nueva = new Manual(id, codigo, nombre, monto);
            } else {
                nueva = new Electrica(id, codigo, nombre, monto);
            }

            if (seleccionada == null) {
                repositorio.guardar(nueva);
            } else {
                if (!repositorio.actualizar(nueva)) {
                    mostrarError("No se pudo actualizar.");
                    return;
                }
            }

            cargarHerramientas();
            onNuevo();

        } catch (NumberFormatException e) {
            mostrarError("Ingrese un monto valido.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error al guardar: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {

        Herramienta seleccionada =
                tablaHerramientas.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarError("Seleccione una herramienta.");
            return;
        }

        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION,
                "¿Desea eliminar esta herramienta?",
                ButtonType.YES,
                ButtonType.NO);

        if (confirmacion.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {

            try {
                if (repositorio.eliminar(seleccionada.getId())) {
                    cargarHerramientas();
                    onNuevo();
                } else {
                    mostrarError("No se pudo eliminar.");
                }
            } catch (SQLException e) {
                mostrarError("Error al eliminar: " + e.getMessage());
            }
        }
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
