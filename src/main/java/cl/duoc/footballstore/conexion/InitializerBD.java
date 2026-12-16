package cl.duoc.footballstore.conexion;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class InitializerBD {

    public static void inicializar() throws SQLException {

        try (Connection conexion = ConexionBD.obtenerConexion();
             Statement sentencia = conexion.createStatement()) {

            // Tabla de clientes
            sentencia.executeUpdate("""
                CREATE TABLE IF NOT EXISTS clientes (
                    id_cliente INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre TEXT NOT NULL,
                    correo TEXT NOT NULL,
                    telefono TEXT
                )
            """);

            // Tabla principal de cotizaciones
            sentencia.executeUpdate("""
                CREATE TABLE IF NOT EXISTS cotizaciones (
                    id_cotizacion INTEGER PRIMARY KEY AUTOINCREMENT,
                    codigo TEXT NOT NULL UNIQUE,
                    id_cliente INTEGER NOT NULL,
                    fecha TEXT NOT NULL,
                    estado TEXT NOT NULL CHECK (
                        estado IN (
                            'COTIZADA',
                            'ACEPTADA',
                            'EN_PREPARACION',
                            'LISTA_PARA_ENTREGA',
                            'ENTREGADA'
                        )
                    ),
                    tipo TEXT NOT NULL CHECK (
                        tipo IN ('CATALOGO', 'PERSONALIZADA')
                    ),
                    equipo TEXT NOT NULL,
                    temporada TEXT NOT NULL,
                    talla TEXT NOT NULL,
                    cantidad INTEGER NOT NULL CHECK (cantidad > 0),
                    ruta_imagen TEXT,
                    total INTEGER NOT NULL CHECK (total >= 0),

                    FOREIGN KEY (id_cliente)
                    REFERENCES clientes(id_cliente)
                    ON UPDATE CASCADE
                    ON DELETE RESTRICT
                )
            """);

            // Tabla de cotizaciones de catálogo
            sentencia.executeUpdate("""
                CREATE TABLE IF NOT EXISTS cotizaciones_catalogo (
                    id_cotizacion INTEGER PRIMARY KEY,
                    version TEXT NOT NULL,
                    edicion TEXT NOT NULL,

                    FOREIGN KEY (id_cotizacion)
                    REFERENCES cotizaciones(id_cotizacion)
                    ON DELETE CASCADE
                )
            """);

            // Tabla de cotizaciones personalizadas
            sentencia.executeUpdate("""
                CREATE TABLE IF NOT EXISTS cotizaciones_personalizadas (
                    id_cotizacion INTEGER PRIMARY KEY,
                    nombre_jugador TEXT NOT NULL,
                    numero_jugador INTEGER NOT NULL
                        CHECK (numero_jugador BETWEEN 0 AND 99),
                    cantidad_parches INTEGER NOT NULL DEFAULT 0
                        CHECK (cantidad_parches >= 0),

                    FOREIGN KEY (id_cotizacion)
                    REFERENCES cotizaciones(id_cotizacion)
                    ON DELETE CASCADE
                )
            """);

            System.out.println("¡TABLAS CREADAS CORRECTAMENTE!");
        }
    }
}