package cl.duoc.footballstore.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionBD {

    private static final String URL_PREDETERMINADA =
            "jdbc:sqlite:football_store.db";

    public static Connection obtenerConexion() throws SQLException {

        String url = System.getProperty(
                "footballstore.db.url",
                URL_PREDETERMINADA
        );

        Connection conexion = DriverManager.getConnection(url);

        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute("PRAGMA foreign_keys = ON");
            return conexion;

        } catch (SQLException e) {
            conexion.close();
            throw e;
        }
    }
}