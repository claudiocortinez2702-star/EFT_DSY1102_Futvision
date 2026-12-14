package cl.duoc.futvision.repository;

import cl.duoc.futvision.dao.ClienteDAO;
import cl.duoc.futvision.dao.ClienteDAOImpl;
import cl.duoc.futvision.dao.VentaDAO;
import cl.duoc.futvision.dao.VentaDAOImpl;
import cl.duoc.futvision.model.Cliente;
import cl.duoc.futvision.model.VentaArticulo;
import cl.duoc.futvision.service.ReglaNegocioException;

import java.sql.SQLException;
import java.util.List;

public class VentaRepository {
    public static final int MAX_VENTAS_ACTIVAS_POR_CLIENTE = 3;

    private final ClienteDAO clienteDAO;
    private final VentaDAO ventaDAO;

    public VentaRepository() {
        this(new ClienteDAOImpl(), new VentaDAOImpl());
    }

    public VentaRepository(ClienteDAO clienteDAO, VentaDAO ventaDAO) {
        this.clienteDAO = clienteDAO;
        this.ventaDAO = ventaDAO;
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
        venta.setEstado("REGISTRADA");
        int activas = ventaDAO.contarVentasNoEntregadasPorCliente(venta.getCliente().getRut());
        if (activas >= MAX_VENTAS_ACTIVAS_POR_CLIENTE) {
            throw new ReglaNegocioException(
                    "El cliente " + venta.getCliente().getNombre() + " ya alcanzó el límite de " +
                            MAX_VENTAS_ACTIVAS_POR_CLIENTE + " ventas en curso (REGISTRADA o PAGADA)."
            );
        }
        return ventaDAO.registrarVenta(venta);
    }

    public List<VentaArticulo> buscarVentas(String texto) throws SQLException {
        return buscarVentas(texto, "TODOS", "TODOS");
    }

    public List<VentaArticulo> buscarVentas(String texto, String tipo, String estado) throws SQLException {
        return ventaDAO.listarVentas(texto, tipo, estado);
    }

    public boolean actualizarVenta(VentaArticulo venta, String estadoAnterior) throws SQLException, ReglaNegocioException {
        if ("ENTREGADA".equalsIgnoreCase(estadoAnterior) && !"ENTREGADA".equalsIgnoreCase(venta.getEstado())) {
            int activas = ventaDAO.contarVentasNoEntregadasPorCliente(venta.getCliente().getRut());
            if (activas >= MAX_VENTAS_ACTIVAS_POR_CLIENTE) {
                throw new ReglaNegocioException(
                        "No se puede reabrir la venta: el cliente ya tiene " +
                                MAX_VENTAS_ACTIVAS_POR_CLIENTE + " ventas en curso."
                );
            }
        }
        return ventaDAO.actualizarVenta(venta);
    }

    public boolean avanzarEstado(VentaArticulo venta) throws SQLException, ReglaNegocioException {
        String actual = venta.getEstado();
        String siguiente;
        if ("REGISTRADA".equalsIgnoreCase(actual)) {
            siguiente = "PAGADA";
        } else if ("PAGADA".equalsIgnoreCase(actual)) {
            siguiente = "ENTREGADA";
        } else {
            throw new ReglaNegocioException("La venta ya se encuentra en su estado final (ENTREGADA).");
        }
        return ventaDAO.actualizarEstadoVenta(venta.getIdVenta(), siguiente);
    }

    public boolean eliminarVenta(int idVenta) throws SQLException {
        return ventaDAO.eliminarVenta(idVenta);
    }

    public double calcularSumaTotal(List<VentaArticulo> ventas) {
        double total = 0;
        for (VentaArticulo v : ventas) {
            total += v.calcularTotal();
        }
        return total;
    }
}