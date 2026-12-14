package cl.duoc.futvision.dao;

import cl.duoc.futvision.model.VentaArticulo;
import java.sql.SQLException;
import java.util.List;

public interface VentaDAO {
    int contarVentasNoEntregadasPorCliente(String rutCliente) throws SQLException;
    boolean registrarVenta(VentaArticulo venta) throws SQLException;
    List<VentaArticulo> listarVentas(String filtroBusqueda, String filtroTipo, String filtroEstado) throws SQLException;
    boolean actualizarVenta(VentaArticulo venta) throws SQLException;
    boolean actualizarEstadoVenta(int idVenta, String nuevoEstado) throws SQLException;
    boolean eliminarVenta(int idVenta) throws SQLException;
}