package cl.duoc.futvision.dao;

import cl.duoc.futvision.model.BalonFutbol;
import cl.duoc.futvision.model.Cliente;
import cl.duoc.futvision.model.VentaArticulo;
import cl.duoc.futvision.model.ZapatillaFutbol;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VentaDAOImpl implements VentaDAO {

    @Override
    public int contarVentasNoEntregadasPorCliente(String rutCliente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM VENTA_FUTVISION WHERE UPPER(RUT_CLIENTE) = UPPER(?) AND ESTADO IN ('REGISTRADA', 'PAGADA')";

        try (Connection conn = ConexionOracle.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rutCliente.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    @Override
    public boolean registrarVenta(VentaArticulo venta) throws SQLException {
        String sql = "INSERT INTO VENTA_FUTVISION (CODIGO_ARTICULO, NOMBRE_ARTICULO, MARCA, TIPO_ARTICULO, " +
                "PRECIO_UNITARIO, CANTIDAD, FECHA_VENTA, ESTADO, TALLA, TIPO_SUELA, NUMERO_BALON, MATERIAL, RUT_CLIENTE) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionOracle.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, venta.getCodigoArticulo());
            ps.setString(2, venta.getNombreArticulo());
            ps.setString(3, venta.getMarca());
            ps.setString(4, venta.getTipoArticulo());
            ps.setDouble(5, venta.getPrecioUnitario());
            ps.setInt(6, venta.getCantidad());
            ps.setDate(7, Date.valueOf(venta.getFechaVenta()));
            ps.setString(8, venta.getEstado());

            if (venta instanceof ZapatillaFutbol zap) {
                ps.setDouble(9, zap.getTalla());
                ps.setString(10, zap.getTipoSuela());
                ps.setNull(11, Types.INTEGER);
                ps.setNull(12, Types.VARCHAR);
            } else if (venta instanceof BalonFutbol bal) {
                ps.setNull(9, Types.DOUBLE);
                ps.setNull(10, Types.VARCHAR);
                ps.setInt(11, bal.getNumeroBalon());
                ps.setString(12, bal.getMaterial());
            }

            ps.setString(13, venta.getCliente().getRut());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<VentaArticulo> listarVentas(String filtroBusqueda, String filtroTipo, String filtroEstado) throws SQLException {
        List<VentaArticulo> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT v.ID_VENTA, v.CODIGO_ARTICULO, v.NOMBRE_ARTICULO, v.MARCA, v.TIPO_ARTICULO, " +
                        "v.PRECIO_UNITARIO, v.CANTIDAD, v.FECHA_VENTA, v.ESTADO, " +
                        "v.TALLA, v.TIPO_SUELA, v.NUMERO_BALON, v.MATERIAL, " +
                        "c.RUT, c.NOMBRE, c.CORREO, c.TELEFONO " +
                        "FROM VENTA_FUTVISION v " +
                        "INNER JOIN CLIENTE_FUTVISION c ON v.RUT_CLIENTE = c.RUT " +
                        "WHERE 1=1 "
        );

        List<Object> parametros = new ArrayList<>();

        if (filtroBusqueda != null && !filtroBusqueda.trim().isEmpty()) {
            sql.append("AND (UPPER(v.CODIGO_ARTICULO) LIKE ? OR UPPER(v.NOMBRE_ARTICULO) LIKE ? OR UPPER(c.RUT) LIKE ? OR UPPER(c.NOMBRE) LIKE ?) ");
            String patron = "%" + filtroBusqueda.trim().toUpperCase() + "%";
            parametros.add(patron);
            parametros.add(patron);
            parametros.add(patron);
            parametros.add(patron);
        }

        if (filtroTipo != null && !filtroTipo.equalsIgnoreCase("TODOS")) {
            sql.append("AND v.TIPO_ARTICULO = ? ");
            parametros.add(filtroTipo.toUpperCase());
        }

        if (filtroEstado != null && !filtroEstado.equalsIgnoreCase("TODOS")) {
            sql.append("AND v.ESTADO = ? ");
            parametros.add(filtroEstado.toUpperCase());
        }

        sql.append("ORDER BY v.ID_VENTA DESC");

        try (Connection conn = ConexionOracle.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearVenta(rs));
                }
            }
        }
        return lista;
    }

    @Override
    public boolean actualizarVenta(VentaArticulo venta) throws SQLException {
        String sql = "UPDATE VENTA_FUTVISION SET CODIGO_ARTICULO = ?, NOMBRE_ARTICULO = ?, MARCA = ?, " +
                "PRECIO_UNITARIO = ?, CANTIDAD = ?, ESTADO = ?, TALLA = ?, TIPO_SUELA = ?, " +
                "NUMERO_BALON = ?, MATERIAL = ? WHERE ID_VENTA = ?";

        try (Connection conn = ConexionOracle.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, venta.getCodigoArticulo());
            ps.setString(2, venta.getNombreArticulo());
            ps.setString(3, venta.getMarca());
            ps.setDouble(4, venta.getPrecioUnitario());
            ps.setInt(5, venta.getCantidad());
            ps.setString(6, venta.getEstado());

            if (venta instanceof ZapatillaFutbol zap) {
                ps.setDouble(7, zap.getTalla());
                ps.setString(8, zap.getTipoSuela());
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.VARCHAR);
            } else if (venta instanceof BalonFutbol bal) {
                ps.setNull(7, Types.DOUBLE);
                ps.setNull(8, Types.VARCHAR);
                ps.setInt(9, bal.getNumeroBalon());
                ps.setString(10, bal.getMaterial());
            }

            ps.setInt(11, venta.getIdVenta());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean actualizarEstadoVenta(int idVenta, String nuevoEstado) throws SQLException {
        String sql = "UPDATE VENTA_FUTVISION SET ESTADO = ? WHERE ID_VENTA = ?";

        try (Connection conn = ConexionOracle.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado.toUpperCase());
            ps.setInt(2, idVenta);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminarVenta(int idVenta) throws SQLException {
        String sql = "DELETE FROM VENTA_FUTVISION WHERE ID_VENTA = ?";

        try (Connection conn = ConexionOracle.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            return ps.executeUpdate() > 0;
        }
    }

    private VentaArticulo mapearVenta(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("RUT"),
                rs.getString("NOMBRE"),
                rs.getString("CORREO"),
                rs.getString("TELEFONO")
        );

        int idVenta = rs.getInt("ID_VENTA");
        String codigo = rs.getString("CODIGO_ARTICULO");
        String nombre = rs.getString("NOMBRE_ARTICULO");
        String marca = rs.getString("MARCA");
        String tipo = rs.getString("TIPO_ARTICULO");
        double precio = rs.getDouble("PRECIO_UNITARIO");
        int cantidad = rs.getInt("CANTIDAD");
        Date sqlDate = rs.getDate("FECHA_VENTA");
        LocalDate fecha = (sqlDate != null) ? sqlDate.toLocalDate() : LocalDate.now();
        String estado = rs.getString("ESTADO");

        if ("ZAPATILLA".equalsIgnoreCase(tipo)) {
            double talla = rs.getDouble("TALLA");
            String suela = rs.getString("TIPO_SUELA");
            return new ZapatillaFutbol(idVenta, codigo, nombre, marca, precio, cantidad, fecha, estado, cliente, talla, suela);
        } else {
            int numero = rs.getInt("NUMERO_BALON");
            String material = rs.getString("MATERIAL");
            return new BalonFutbol(idVenta, codigo, nombre, marca, precio, cantidad, fecha, estado, cliente, numero, material);
        }
    }
}