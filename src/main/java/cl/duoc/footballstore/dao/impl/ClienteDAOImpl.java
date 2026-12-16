package cl.duoc.footballstore.dao.impl;

import cl.duoc.footballstore.conexion.ConexionBD;
import cl.duoc.footballstore.dao.ClienteDAO;
import cl.duoc.footballstore.model.Cliente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {

    // Registrar cliente
    @Override
    public void guardar(Cliente cliente) throws SQLException {

        String sql = """
            INSERT INTO clientes (nombre, correo, telefono)
            VALUES (?, ?, ?)
        """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, cliente.getNombre());
            sentencia.setString(2, cliente.getCorreo());
            sentencia.setString(3, cliente.getTelefono());

            sentencia.executeUpdate();
        }
    }

    // Listar todos los clientes
    @Override
    public List<Cliente> listar() throws SQLException {

        List<Cliente> clientes = new ArrayList<>();

        String sql = "SELECT * FROM clientes ORDER BY id_cliente";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                clientes.add(mapearCliente(resultado));
            }
        }

        return clientes;
    }

    // Buscar cliente por ID
    @Override
    public Cliente buscarPorId(int idCliente) throws SQLException {

        String sql = "SELECT * FROM clientes WHERE id_cliente = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idCliente);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    return mapearCliente(resultado);
                }
            }
        }

        return null;
    }

    // Actualizar cliente
    @Override
    public boolean actualizar(Cliente cliente) throws SQLException {

        String sql = """
            UPDATE clientes
            SET nombre = ?, correo = ?, telefono = ?
            WHERE id_cliente = ?
        """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, cliente.getNombre());
            sentencia.setString(2, cliente.getCorreo());
            sentencia.setString(3, cliente.getTelefono());
            sentencia.setInt(4, cliente.getIdCliente());

            return sentencia.executeUpdate() > 0;
        }
    }

    // Eliminar cliente
    @Override
    public boolean eliminar(int idCliente) throws SQLException {

        String sql = "DELETE FROM clientes WHERE id_cliente = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idCliente);

            return sentencia.executeUpdate() > 0;
        }
    }

    // Convertir resultado SQL en objeto Cliente
    private Cliente mapearCliente(ResultSet resultado) throws SQLException {

        return new Cliente(
                resultado.getInt("id_cliente"),
                resultado.getString("nombre"),
                resultado.getString("correo"),
                resultado.getString("telefono")
        );
    }
}