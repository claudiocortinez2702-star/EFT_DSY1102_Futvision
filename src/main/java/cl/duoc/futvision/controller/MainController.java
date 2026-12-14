package cl.duoc.futvision.controller;

import cl.duoc.futvision.model.BalonFutbol;
import cl.duoc.futvision.model.Cliente;
import cl.duoc.futvision.model.VentaArticulo;
import cl.duoc.futvision.model.ZapatillaFutbol;
import cl.duoc.futvision.service.ReglaNegocioException;
import cl.duoc.futvision.service.VentaService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class MainController {
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private ComboBox<String> cbTipoArticulo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtMarca;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<String> cbEstado;

    @FXML private Label lblExtra1;
    @FXML private TextField txtExtra1;
    @FXML private Label lblExtra2;
    @FXML private ComboBox<String> cbSuela;
    @FXML private TextField txtMaterial;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private ComboBox<String> cbFiltroEstado;
    @FXML private TableView<VentaArticulo> tablaVentas;
    @FXML private TableColumn<VentaArticulo, String> colId;
    @FXML private TableColumn<VentaArticulo, String> colFecha;
    @FXML private TableColumn<VentaArticulo, String> colCliente;
    @FXML private TableColumn<VentaArticulo, String> colTipo;
    @FXML private TableColumn<VentaArticulo, String> colArticulo;
    @FXML private TableColumn<VentaArticulo, String> colDetalle;
    @FXML private TableColumn<VentaArticulo, String> colCant;
    @FXML private TableColumn<VentaArticulo, String> colTotal;
    @FXML private TableColumn<VentaArticulo, String> colEstado;
    @FXML private TextArea txtBoleta;
    @FXML private Label lblTotalRecaudado;

    private final VentaService ventaService = new VentaService();
    private final ObservableList<VentaArticulo> listaVentas = FXCollections.observableArrayList();
    private final ObservableList<Cliente> listaClientes = FXCollections.observableArrayList();
    private VentaArticulo ventaSeleccionada;

    @FXML
    public void initialize() {
        cbCliente.setItems(listaClientes);
        cbTipoArticulo.setItems(FXCollections.observableArrayList("ZAPATILLA", "BALON"));
        cbTipoArticulo.setValue("ZAPATILLA");

        cbEstado.setItems(FXCollections.observableArrayList("ACTIVA", "ANULADA"));
        cbEstado.setValue("ACTIVA");

        cbSuela.setItems(FXCollections.observableArrayList("FG", "TF", "IC"));
        cbSuela.setValue("FG");

        cbFiltroTipo.setItems(FXCollections.observableArrayList("TODOS", "ZAPATILLA", "BALON"));
        cbFiltroTipo.setValue("TODOS");

        cbFiltroEstado.setItems(FXCollections.observableArrayList("TODOS", "ACTIVA", "ANULADA"));
        cbFiltroEstado.setValue("TODOS");

        configurarColumnasTabla();

        tablaVentas.setItems(listaVentas);
        tablaVentas.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                seleccionarVentaEnFormulario(newSel);
            }
        });

        alCambiarTipoArticulo();
        cargarClientes();
        filtrarVentas();
    }

    private void configurarColumnasTabla() {
        colId.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getIdVenta())));
        colFecha.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFechaVenta().toString()));
        colCliente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCliente().toString()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipoArticulo()));
        colArticulo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getCodigoArticulo() + " - " + d.getValue().getNombreArticulo() + " (" + d.getValue().getMarca() + ")"
        ));
        colDetalle.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDetalleEspecifico()));
        colCant.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getCantidad())));
        colTotal.setCellValueFactory(d -> new SimpleStringProperty(String.format("$%,.0f", d.getValue().calcularTotal())));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
    }

    @FXML
    private void alCambiarTipoArticulo() {
        boolean esZapatilla = "ZAPATILLA".equals(cbTipoArticulo.getValue());
        if (esZapatilla) {
            lblExtra1.setText("Talla (34 - 47):");
            txtExtra1.setPromptText("Ej: 41.5");
            lblExtra2.setText("Tipo de Suela:");
            cbSuela.setVisible(true);
            cbSuela.setManaged(true);
            txtMaterial.setVisible(false);
            txtMaterial.setManaged(false);
        } else {
            lblExtra1.setText("N° Balón (3 - 5):");
            txtExtra1.setPromptText("Ej: 5");
            lblExtra2.setText("Material:");
            cbSuela.setVisible(false);
            cbSuela.setManaged(false);
            txtMaterial.setVisible(true);
            txtMaterial.setManaged(true);
        }
    }

    @FXML
    private void filtrarVentas() {
        try {
            List<VentaArticulo> ventas = ventaService.buscarVentas(
                    txtBuscar.getText(),
                    cbFiltroTipo.getValue(),
                    cbFiltroEstado.getValue()
            );
            listaVentas.setAll(ventas);
            double totalActivo = ventaService.calcularTotalRecaudadoActivo(ventas);
            lblTotalRecaudado.setText(String.format("Total Ventas Activas: $%,.0f", totalActivo));
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Consulta", "No se pudieron obtener las ventas:\n" + e.getMessage());
        }
    }

    @FXML
    private void guardarVenta() {
        try {
            VentaArticulo nuevaVenta = construirVentaDesdeFormulario(0, LocalDate.now());
            if (ventaService.registrarVenta(nuevaVenta)) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Venta Registrada", "La venta se guardó correctamente en Oracle Cloud.");
                limpiarFormulario();
                filtrarVentas();
            }
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Formato Inválido", "Verifique que precio, cantidad y talla/número sean valores numéricos válidos.");
        } catch (IllegalArgumentException | ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de Negocio", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error SQL", "No se pudo registrar la venta:\n" + e.getMessage());
        }
    }

    @FXML
    private void actualizarVentaSeleccionada() {
        if (ventaSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin Selección", "Seleccione primero una venta de la tabla para editarla.");
            return;
        }
        try {
            String estadoAnterior = ventaSeleccionada.getEstado();
            VentaArticulo editada = construirVentaDesdeFormulario(ventaSeleccionada.getIdVenta(), ventaSeleccionada.getFechaVenta());
            if (ventaService.actualizarVenta(editada, estadoAnterior)) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Venta Actualizada", "Los cambios se guardaron en Oracle Cloud.");
                limpiarFormulario();
                filtrarVentas();
            }
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Formato Inválido", "Verifique los campos numéricos ingresados.");
        } catch (IllegalArgumentException | ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de Negocio", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error SQL", "No se pudo actualizar la venta:\n" + e.getMessage());
        }
    }

    @FXML
    private void anularVentaSeleccionada() {
        VentaArticulo sel = tablaVentas.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin Selección", "Seleccione una venta para anular.");
            return;
        }
        if ("ANULADA".equalsIgnoreCase(sel.getEstado())) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Ya Anulada", "La venta seleccionada ya se encuentra anulada.");
            return;
        }
        try {
            if (ventaService.anularVenta(sel.getIdVenta())) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Venta Anulada", "La venta #" + sel.getIdVenta() + " pasó a estado ANULADA.");
                limpiarFormulario();
                filtrarVentas();
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error SQL", e.getMessage());
        }
    }

    @FXML
    private void eliminarVentaSeleccionada() {
        VentaArticulo sel = tablaVentas.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin Selección", "Seleccione una venta para eliminar.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar definitivamente la venta #" + sel.getIdVenta() + "?", ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.YES) {
            try {
                if (ventaService.eliminarVenta(sel.getIdVenta())) {
                    limpiarFormulario();
                    filtrarVentas();
                }
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error SQL", e.getMessage());
            }
        }
    }

    @FXML
    private void limpiarFormulario() {
        ventaSeleccionada = null;
        cbCliente.setDisable(false);
        cbTipoArticulo.setDisable(false);
        txtCodigo.clear();
        txtNombre.clear();
        txtMarca.clear();
        txtPrecio.clear();
        txtCantidad.setText("1");
        txtExtra1.clear();
        txtMaterial.clear();
        cbEstado.setValue("ACTIVA");
        tablaVentas.getSelectionModel().clearSelection();
    }

    @FXML
    private void abrirDialogoNuevoCliente() {
        Dialog<Cliente> dialog = new Dialog<>();
        dialog.setTitle("Nuevo Cliente Futvision");
        dialog.setHeaderText("Registrar cliente en Oracle Cloud");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField rut = new TextField();
        rut.setPromptText("Ej: 17.654.321-8");
        TextField nombre = new TextField();
        nombre.setPromptText("Nombre completo");
        TextField correo = new TextField();
        correo.setPromptText("correo@dominio.cl");
        TextField telefono = new TextField();
        telefono.setPromptText("+569...");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.add(new Label("RUT:"), 0, 0);
        grid.add(rut, 1, 0);
        grid.add(new Label("Nombre:"), 0, 1);
        grid.add(nombre, 1, 1);
        grid.add(new Label("Correo:"), 0, 2);
        grid.add(correo, 1, 2);
        grid.add(new Label("Teléfono:"), 0, 3);
        grid.add(telefono, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                return new Cliente(rut.getText(), nombre.getText(), correo.getText(), telefono.getText());
            }
            return null;
        });

        try {
            Optional<Cliente> resultado = dialog.showAndWait();
            if (resultado.isPresent() && ventaService.registrarCliente(resultado.get())) {
                cargarClientes();
                cbCliente.setValue(resultado.get());
                mostrarAlerta(Alert.AlertType.INFORMATION, "Cliente Creado", "Cliente registrado correctamente.");
            }
        } catch (IllegalArgumentException | ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos Inválidos", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error SQL", e.getMessage());
        }
    }

    private void cargarClientes() {
        try {
            List<Cliente> clientes = ventaService.obtenerClientes();
            listaClientes.setAll(clientes);
            if (!clientes.isEmpty() && cbCliente.getValue() == null) {
                cbCliente.setValue(clientes.get(0));
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", "No se pudieron cargar los clientes:\n" + e.getMessage());
        }
    }

    private VentaArticulo construirVentaDesdeFormulario(int idExistente, LocalDate fechaExistente) {
        Cliente cliente = cbCliente.getValue();
        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText();
        String marca = txtMarca.getText();
        double precio = Double.parseDouble(txtPrecio.getText().trim());
        int cantidad = Integer.parseInt(txtCantidad.getText().trim());
        String estado = cbEstado.getValue();

        if ("ZAPATILLA".equals(cbTipoArticulo.getValue())) {
            double talla = Double.parseDouble(txtExtra1.getText().trim());
            String suela = cbSuela.getValue();
            return new ZapatillaFutbol(idExistente, codigo, nombre, marca, precio, cantidad, fechaExistente, estado, cliente, talla, suela);
        } else {
            int numero = Integer.parseInt(txtExtra1.getText().trim());
            String material = txtMaterial.getText();
            return new BalonFutbol(idExistente, codigo, nombre, marca, precio, cantidad, fechaExistente, estado, cliente, numero, material);
        }
    }

    private void seleccionarVentaEnFormulario(VentaArticulo venta) {
        this.ventaSeleccionada = venta;
        for (Cliente c : listaClientes) {
            if (c.getRut().equalsIgnoreCase(venta.getCliente().getRut())) {
                cbCliente.setValue(c);
                break;
            }
        }
        cbCliente.setDisable(true);
        cbTipoArticulo.setValue(venta.getTipoArticulo());
        cbTipoArticulo.setDisable(true);
        alCambiarTipoArticulo();

        txtCodigo.setText(venta.getCodigoArticulo());
        txtNombre.setText(venta.getNombreArticulo());
        txtMarca.setText(venta.getMarca());
        txtPrecio.setText(String.valueOf((int) venta.getPrecioUnitario()));
        txtCantidad.setText(String.valueOf(venta.getCantidad()));
        cbEstado.setValue(venta.getEstado());

        if (venta instanceof ZapatillaFutbol zap) {
            txtExtra1.setText(String.valueOf(zap.getTalla()));
            cbSuela.setValue(zap.getTipoSuela());
        } else if (venta instanceof BalonFutbol bal) {
            txtExtra1.setText(String.valueOf(bal.getNumeroBalon()));
            txtMaterial.setText(bal.getMaterial());
        }

        txtBoleta.setText(venta.generarDetalleBoleta());
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}