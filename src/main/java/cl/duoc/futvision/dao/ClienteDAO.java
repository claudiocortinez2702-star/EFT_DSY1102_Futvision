package cl.duoc.futvision.dao;

import cl.duoc.futvision.model.Cliente;
import java.sql.SQLException;
import java.util.List;

public interface ClienteDAO {
    List<Cliente> listarTodos() throws SQLException;
    Cliente buscarPorRut(String rut) throws SQLException;
    boolean insertar(Cliente cliente) throws SQLException;
}