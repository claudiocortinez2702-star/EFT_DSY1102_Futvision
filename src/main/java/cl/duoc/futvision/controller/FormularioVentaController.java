package cl.duoc.futvision.controller;

import cl.duoc.futvision.model.BalonFutbol;
import cl.duoc.futvision.model.Cliente;
import cl.duoc.futvision.model.VentaArticulo;
import cl.duoc.futvision.model.ZapatillaFutbol;
import cl.duoc.futvision.repository.VentaRepository;
import cl.duoc.futvision.service.ReglaNegocioException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class FormularioVentaController {
    @FXML private Label lblTituloFormulario;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private ComboBox<String> cbTipoArticulo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtMarca;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<String> cbEstado;

    @FXML private TextField txtTalla;
    @FXML private ComboBox<String> cbSuela;
    @FXML private TextField txtNumeroBalon;
    @FXML private TextField txtMaterial;

    private VentaRepository ventaRepository;
    private VentaArticulo ventaEnEdicion;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cbTipoArticulo.setItems(FXCollections.observableArrayList("ZAPATILLA", "BALON"));
        cbTipoArticulo.setValue("ZAPATILLA");

        cbEstado.setItems(FXCollections.observableArrayList("REGISTRADA", "PAGADA", "ENTREGADA"));
        cbEstado.setValue("REGISTRADA");

        cbSuela.setItems(FXCollections.observableArrayList("FG", "TF", "IC"));
        cbSuela.setValue("FG");

        alCambiarTipoArticulo();
    }

    public void inicializarDatos(VentaRepository repository, VentaArticulo ventaAEditar) {
        this.ventaRepository = repository;
        this.ventaEnEdicion = ventaAEditar;
        cargarClientes();

        if (ventaAEditar == null) {
            lblTituloFormulario.setText("Registrar Nueva Venta");
            cbEstado.setValue("REGISTRADA");
            cbEstado.setDisable(true);
        } else {
            lblTituloFormulario.setText("Editar Venta #" + ventaAEditar.getIdVenta());
            for (Cliente c : cbCliente.getItems()) {
                if (c.getRut().equalsIgnoreCase(ventaAEditar.getCliente().getRut())) {
                    cbCliente.setValue(c);
                    break;
                }
            }
            cbCliente.setDisable(true);
            cbTipoArticulo.setValue(ventaAEditar.getTipoArticulo());
            cbTipoArticulo.setDisable(true);
            alCambiarTipoArticulo();

            txtCodigo.setText(ventaAEditar.getCodigoArticulo());
            txtCodigo.setDisable(true);
            txtNombre.setText(ventaAEditar.getNombreArticulo());
            txtMarca.setText(ventaAEditar.getMarca());
            txtPrecio.setText(String.valueOf((int) ventaAEditar.getPrecioUnitario()));
            txtCantidad.setText(String.valueOf(ventaAEditar.getCantidad()));
            cbEstado.setValue(ventaAEditar.getEstado());
            cbEstado.setDisable(false);

            if (ventaAEditar instanceof ZapatillaFutbol zap) {
                txtTalla.setText(String.valueOf(zap.getTalla()));
                cbSuela.setValue(zap.getTipoSuela());
            } else if (ventaAEditar instanceof BalonFutbol bal) {
                txtNumeroBalon.setText(String.valueOf(bal.getNumeroBalon()));
                txtMaterial.setText(bal.getMaterial());
            }
        }
    }

    @FXML
    private void alCambiarTipoArticulo() {
        boolean esZapatilla = "ZAPATILLA".equals(cbTipoArticulo.getValue());
        txtTalla.setDisable(!esZapatilla);
        cbSuela.setDisable(!esZapatilla);
        txtNumeroBalon.setDisable(esZapatilla);
        txtMaterial.setDisable(esZapatilla);
    }

    @FXML
    private void guardarVenta() {
        try {
            Cliente cliente = cbCliente.getValue();
            String codigo = txtCodigo.getText();
            String nombre = txtNombre.getText();
            String marca = txtMarca.getText();
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            String estado = cbEstado.getValue();

            int id = (ventaEnEdicion != null) ? ventaEnEdicion.getIdVenta() : 0;
            LocalDate fecha = (ventaEnEdicion != null) ? ventaEnEdicion.getFechaVenta() : LocalDate.now();

            VentaArticulo venta;
            if ("ZAPATILLA".equals(cbTipoArticulo.getValue())) {
                double talla = Double.parseDouble(txtTalla.getText().trim());
                String suela = cbSuela.getValue();
                venta = new ZapatillaFutbol(id, codigo, nombre, marca, precio, cantidad, fecha, estado, cliente, talla, suela);
            } else {
                int numero = Integer.parseInt(txtNumeroBalon.getText().trim());
                String material = txtMaterial.getText();
                venta = new BalonFutbol(id, codigo, nombre, marca, precio, cantidad, fecha, estado, cliente, numero, material);
            }

            boolean ok;
            if (ventaEnEdicion == null) {
                ok = ventaRepository.registrarVenta(venta);
            } else {
                ok = ventaRepository.actualizarVenta(venta, ventaEnEdicion.getEstado());
            }

            if (ok) {
                guardadoExitoso = true;
                cerrarVentana();
            }
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato Numérico Inválido", "Revise que precio, cantidad y talla/número de balón sean números válidos.");
        } catch (IllegalArgumentException | ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de Negocio", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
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
        telefono.setPromptText("+56912345678");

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
        dialog.setResultConverter(btn -> btn == ButtonType.OK
                ? new Cliente(rut.getText(), nombre.getText(), correo.getText(), telefono.getText())
                : null);

        try {
            Optional<Cliente> resultado = dialog.showAndWait();
            if (resultado.isPresent() && ventaRepository.registrarCliente(resultado.get())) {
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

    @FXML
    private void cerrarVentana() {
        Stage stage = (Stage) cbCliente.getScene().getWindow();
        stage.close();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void cargarClientes() {
        try {
            List<Cliente> clientes = ventaRepository.obtenerClientes();
            cbCliente.setItems(FXCollections.observableArrayList(clientes));
            if (!clientes.isEmpty() && cbCliente.getValue() == null) {
                cbCliente.setValue(clientes.get(0));
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error SQL", "No se pudieron cargar los clientes: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}