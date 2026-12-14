package cl.duoc.futvision.service;

import cl.duoc.futvision.dao.ClienteDAO;
import cl.duoc.futvision.dao.VentaDAO;
import cl.duoc.futvision.model.Cliente;
import cl.duoc.futvision.model.VentaArticulo;

import java.sql.SQLException;
import java.util.List;

public class VentaService {
    public static final int MAX_VENTAS_ACTIVAS_POR_CLIENTE = 3;

    private final ClienteDAO clienteDAO;
    private final VentaDAO ventaDAO;

    public VentaService() {
        this.clienteDAO = new ClienteDAO();
        this.ventaDAO = new VentaDAO();
    }

    public List<Cliente> obtenerClientes() throws SQLException {
        return clienteDAO.listarTodos();
    }

    public boolean registrarCliente(Cliente cliente) throws SQLException, ReglaNegocioException {
        if (clienteDAO.buscarPorRut(cliente.getRut()) != null) {
            throw new ReglaNegocioException("Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".");
        }
        return clienteDAO.insertar(cliente);
    }

    public boolean registrarVenta(VentaArticulo venta) throws SQLException, ReglaNegocioException {
        if ("ACTIVA".equalsIgnoreCase(venta.getEstado())) {
            int activas = ventaDAO.contarVentasActivasPorCliente(venta.getCliente().getRut());
            if (activas >= MAX_VENTAS_ACTIVAS_POR_CLIENTE) {
                throw new ReglaNegocioException(
                        "El cliente " + venta.getCliente().getNombre() + " ya alcanzó el límite de " +
                                MAX_VENTAS_ACTIVAS_POR_CLIENTE + " ventas activas simultáneas."
                );
            }
        }
        return ventaDAO.registrarVenta(venta);
    }

    public List<VentaArticulo> buscarVentas(String texto, String tipo, String estado) throws SQLException {
        return ventaDAO.listarVentas(texto, tipo, estado);
    }

    public boolean actualizarVenta(VentaArticulo venta, String estadoAnterior) throws SQLException, ReglaNegocioException {
        if ("ANULADA".equalsIgnoreCase(estadoAnterior) && "ACTIVA".equalsIgnoreCase(venta.getEstado())) {
            int activas = ventaDAO.contarVentasActivasPorCliente(venta.getCliente().getRut());
            if (activas >= MAX_VENTAS_ACTIVAS_POR_CLIENTE) {
                throw new ReglaNegocioException(
                        "No se puede reactivar la venta: el cliente ya tiene " +
                                MAX_VENTAS_ACTIVAS_POR_CLIENTE + " ventas activas."
                );
            }
        }
        return ventaDAO.actualizarVenta(venta);
    }

    public boolean anularVenta(int idVenta) throws SQLException {
        return ventaDAO.anularVenta(idVenta);
    }

    public boolean eliminarVenta(int idVenta) throws SQLException {
        return ventaDAO.eliminarVenta(idVenta);
    }

    public double calcularTotalRecaudadoActivo(List<VentaArticulo> ventas) {
        double total = 0;
        for (VentaArticulo v : ventas) {
            if ("ACTIVA".equalsIgnoreCase(v.getEstado())) {
                total += v.calcularTotal();
            }
        }
        return total;
    }
}