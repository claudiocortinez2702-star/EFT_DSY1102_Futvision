package cl.duoc.futvision.dao;

import cl.duoc.futvision.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public List<Cliente> listarTodos() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT RUT, NOMBRE, CORREO, TELEFONO FROM CLIENTE_FUTVISION ORDER BY NOMBRE";

        try (Connection conn = ConexionOracle.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Cliente(
                        rs.getString("RUT"),
                        rs.getString("NOMBRE"),
                        rs.getString("CORREO"),
                        rs.getString("TELEFONO")
                ));
            }
        }
        return lista;
    }

    @Override
    public Cliente buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT RUT, NOMBRE, CORREO, TELEFONO FROM CLIENTE_FUTVISION WHERE UPPER(RUT) = UPPER(?)";

        try (Connection conn = ConexionOracle.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                            rs.getString("RUT"),
                            rs.getString("NOMBRE"),
                            rs.getString("CORREO"),
                            rs.getString("TELEFONO")
                    );
                }
            }
        }
        return null;
    }

    @Override
    public boolean insertar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO CLIENTE_FUTVISION (RUT, NOMBRE, CORREO, TELEFONO) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexionOracle.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getCorreo());
            ps.setString(4, cliente.getTelefono());
            return ps.executeUpdate() > 0;
        }
    }
}