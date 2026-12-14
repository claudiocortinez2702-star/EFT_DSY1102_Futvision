package cl.duoc.futvision.controller;

import cl.duoc.futvision.model.VentaArticulo;
import cl.duoc.futvision.repository.VentaRepository;
import cl.duoc.futvision.service.ReglaNegocioException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MainController {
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
    @FXML private Label lblCantidadVentas;
    @FXML private Label lblTotalRecaudado;

    private final VentaRepository ventaRepository = new VentaRepository();
    private final ObservableList<VentaArticulo> listaVentas = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cbFiltroTipo.setItems(FXCollections.observableArrayList("TODOS", "ZAPATILLA", "BALON"));
        cbFiltroTipo.setValue("TODOS");

        cbFiltroEstado.setItems(FXCollections.observableArrayList("TODOS", "REGISTRADA", "PAGADA", "ENTREGADA"));
        cbFiltroEstado.setValue("TODOS");

        configurarColumnasTabla();
        tablaVentas.setItems(listaVentas);

        tablaVentas.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtBoleta.setText(newSel.generarDetalleBoleta());
            } else {
                txtBoleta.clear();
            }
        });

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
    private void filtrarVentas() {
        try {
            List<VentaArticulo> ventas = ventaRepository.buscarVentas(
                    txtBuscar.getText(),
                    cbFiltroTipo.getValue(),
                    cbFiltroEstado.getValue()
            );
            listaVentas.setAll(ventas);
            lblCantidadVentas.setText(String.valueOf(ventas.size()));
            double sumaTotal = ventaRepository.calcularSumaTotal(ventas);
            lblTotalRecaudado.setText(String.format("$%,.0f", sumaTotal));
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Consulta", "No se pudieron obtener las ventas:\n" + e.getMessage());
        }
    }

    @FXML
    private void abrirFormularioNuevaVenta() {
        abrirModalFormulario(null);
    }

    @FXML
    private void abrirFormularioEditarVenta() {
        VentaArticulo sel = tablaVentas.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin Selección", "Seleccione una venta de la tabla para editar.");
            return;
        }
        abrirModalFormulario(sel);
    }

    private void abrirModalFormulario(VentaArticulo ventaAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/formulario-venta.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(getClass().getResource("/futvision.css").toExternalForm());

            FormularioVentaController controller = loader.getController();
            controller.inicializarDatos(ventaRepository, ventaAEditar);

            Stage modal = new Stage();
            modal.setTitle(ventaAEditar == null ? "Nueva Venta - Futvision" : "Editar Venta - Futvision");
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tablaVentas.getScene().getWindow());
            modal.setScene(scene);
            modal.showAndWait();

            if (controller.isGuardadoExitoso()) {
                filtrarVentas();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Vista", "No se pudo abrir el formulario:\n" + e.getMessage());
        }
    }

    @FXML
    private void avanzarEstadoVenta() {
        VentaArticulo sel = tablaVentas.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin Selección", "Seleccione una venta para avanzar su estado.");
            return;
        }
        try {
            if (ventaRepository.avanzarEstado(sel)) {
                filtrarVentas();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Estado Actualizado", "El estado de la venta #" + sel.getIdVenta() + " avanzó correctamente.");
            }
        } catch (ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Estado Final", e.getMessage());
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
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar definitivamente la venta #" + sel.getIdVenta() + " (" + sel.getCodigoArticulo() + ")?",
                ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.YES) {
            try {
                if (ventaRepository.eliminarVenta(sel.getIdVenta())) {
                    filtrarVentas();
                }
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error SQL", e.getMessage());
            }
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