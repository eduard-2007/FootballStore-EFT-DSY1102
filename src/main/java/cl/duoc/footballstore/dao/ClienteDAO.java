package cl.duoc.footballstore.dao;

import cl.duoc.footballstore.model.Cliente;

import java.sql.SQLException;
import java.util.List;

public interface ClienteDAO {

    void guardar(Cliente cliente) throws SQLException;

    List<Cliente> listar() throws SQLException;

    Cliente buscarPorId(int idCliente) throws SQLException;

    boolean actualizar(Cliente cliente) throws SQLException;

    boolean eliminar(int idCliente) throws SQLException;
}