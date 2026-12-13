package cl.duoc.herramientas;

import cl.duoc.herramientas.model.Herramienta;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.TableColumn;
import javafx.fxml.FXML;
import javafx.scene.control.TableView;
import javafx.beans.property.SimpleLongProperty;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import javafx.scene.control.TextField;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import cl.duoc.herramientas.model.Manual;
import cl.duoc.herramientas.model.Electrica;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;


public class HelloController {

    @FXML
    private TableView<Herramienta>
    tablaHerramientas;

    @FXML
    private TableColumn<Herramienta, String> colCodigo;
    @FXML
    private TableColumn<Herramienta, String> colNombre;
    @FXML
    private TableColumn<Herramienta, String> colTipo;
    @FXML
    private TableColumn<Herramienta, String> colGarantia;
    @FXML
    private TextField txtBuscar;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtNombre;
    @FXML
    private ComboBox<String>  cmbTipo;
    @FXML
    private TextField txtGarantia;
    @FXML
    private Label lblGarantia;

    private final ObservableList<Herramienta> herramientas = FXCollections.observableArrayList();
    private final FilteredList<Herramienta> filtradas = new FilteredList<>(herramientas);
    private long siguienteId = 1;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(datos -> new SimpleStringProperty(datos.getValue().getCodigo()));
        colNombre.setCellValueFactory(datos -> new SimpleStringProperty(datos.getValue().getNombre()));
        colTipo.setCellValueFactory(datos -> new SimpleStringProperty(datos.getValue().getClass().getSimpleName()));
        colGarantia.setCellValueFactory(datos -> new SimpleStringProperty("$" + NumberFormat.getNumberInstance(
                Locale.forLanguageTag("es-CL")).format(datos.getValue().calcularGarantia()))
        );

        cmbTipo.getItems().addAll("Manual", "Electrica");
        cmbTipo.valueProperty().addListener((observable, oldValue, newValue) -> {
            if ("Electrica".equals(newValue)) {
                lblGarantia.setText("Valor de reposicion:");
            } else {
                lblGarantia.setText("Garantia fija:");
            }
            txtGarantia.clear();
        });

        tablaHerramientas.setItems(filtradas);

        txtBuscar.textProperty().addListener((observable, oldValue, newValue) -> {
            String buscar = newValue == null ? "" : newValue.trim().toLowerCase();
            filtradas.setPredicate(herramienta -> herramienta.getCodigo().toLowerCase().contains(buscar) ||
                    herramienta.getNombre().toLowerCase().contains(buscar));
        });
        tablaHerramientas.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, herramienta) -> {
            if (herramienta == null) {
                return;
            }

            txtCodigo.setText(herramienta.getCodigo());
            txtNombre.setText(herramienta.getNombre());
            if (herramienta instanceof Manual) {
                cmbTipo.setValue("Manual");
                txtGarantia.setText(herramienta.calcularGarantia().toPlainString());
            } else {
                cmbTipo.setValue("Electrica");
                txtGarantia.setText(herramienta.calcularGarantia().multiply(
                        new BigDecimal("5")).toPlainString());
            }
        });
    }

    @FXML
    private void onNuevo() {
        txtCodigo.clear();
        txtNombre.clear();

        cmbTipo.getSelectionModel().clearSelection();
        txtGarantia.clear();

        tablaHerramientas.getSelectionModel().clearSelection();
        txtBuscar.requestFocus();
    }
    @FXML
    private void onCancelar(){
        onNuevo();

    }
    @FXML
    private void onGuardar() {
        String codigo = txtCodigo.getText().trim();
        String nombre = txtNombre.getText().trim();
        String tipo = cmbTipo.getValue();
        String textoMonto = txtGarantia.getText().trim();

        if (codigo.isEmpty() || nombre.isEmpty() || tipo == null || textoMonto.isEmpty()) {
            mostrarError("Debes completar todos los campos.");
            return;
        }
        BigDecimal monto;
        try {
            monto = new BigDecimal(textoMonto.replace(",",","));
        } catch (NumberFormatException e) { mostrarError("Ingresa un monto valido");
            return;
            }
        if (monto.compareTo(BigDecimal.ZERO) <= 0) {
        mostrarError("El monto debe ser mayor que cero.");
        return;
        }
        Herramienta seleccionada = tablaHerramientas.getSelectionModel().getSelectedItem();
        boolean repetido = herramientas.stream().anyMatch(herramienta ->
                herramienta != seleccionada && herramienta.getCodigo().equalsIgnoreCase(codigo)
        );
        if (repetido) {
            mostrarError("Ya existe una herramienta con ese codigo.");
            return;
        }
        long id = seleccionada == null ? siguienteId : seleccionada.getId();
        Herramienta nueva;
        if ("Manual". equals(tipo)) {
            nueva = new Manual(id, codigo, nombre, monto);
        } else {
            nueva = new Electrica(id, codigo, nombre, monto);
        }
        if (seleccionada == null) {
            herramientas.add(nueva);
            siguienteId++;
        } else {
            int posicion = herramientas.indexOf(seleccionada);
            herramientas.set(posicion, nueva);
        }
        onNuevo();

    }

    @FXML
    private void onEliminar() {
        Herramienta seleccionada = tablaHerramientas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una Herramienta para eliminar.");
            return;
        }
        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION,"¿Seguro segurito que quieres eliminar esta herramienta?",
                ButtonType.YES,
                ButtonType.NO
        );
        confirmacion.setTitle("Confirmar Eliminacion");
        confirmacion.setHeaderText(null);
        if (confirmacion.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            herramientas.remove(seleccionada);
            onNuevo();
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
