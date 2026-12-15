package cl.duoc.footballstore.conexion;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {

    public static void main(String[] args) {

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            System.out.println("¡CONEXIÓN EXITOSA!");
            System.out.println("Motor de base de datos: "
                    + conexion.getMetaData().getDatabaseProductName());
            System.out.println("URL: "
                    + conexion.getMetaData().getURL());

        } catch (SQLException e) {

            System.out.println("ERROR AL CONECTAR CON SQLITE");
            e.printStackTrace();

        }
    }
}