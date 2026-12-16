package cl.duoc.footballstore.conexion;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionBD {

    public static Connection obtenerConexion() throws SQLException {

        String url = System.getProperty("footballstore.db.url");

        if (url == null || url.isBlank()) {
            url = obtenerUrlBaseDatos();
        }

        Connection conexion = DriverManager.getConnection(url);

        try (Statement sentencia = conexion.createStatement()) {

            sentencia.execute("PRAGMA foreign_keys = ON");

            return conexion;

        } catch (SQLException e) {

            conexion.close();
            throw e;
        }
    }

    private static String obtenerUrlBaseDatos() throws SQLException {

        String localAppData = System.getenv("LOCALAPPDATA");

        if (localAppData == null || localAppData.isBlank()) {
            localAppData = System.getProperty("user.home");
        }

        Path directorio = Paths.get(localAppData)
                .resolve("FootballStore");

        Path archivoBD = directorio.resolve("football_store.db");

        try {

            Files.createDirectories(directorio);

            if (Files.notExists(archivoBD)) {

                try (InputStream recurso =
                             ConexionBD.class.getResourceAsStream(
                                     "/football_store.db")) {

                    if (recurso == null) {
                        throw new SQLException(
                                "No se encontró la base de datos inicial."
                        );
                    }

                    Files.copy(recurso, archivoBD);
                }
            }

        } catch (IOException e) {

            throw new SQLException(
                    "No se pudo preparar la base de datos.",
                    e
            );
        }

        return "jdbc:sqlite:" + archivoBD.toAbsolutePath();
    }
}