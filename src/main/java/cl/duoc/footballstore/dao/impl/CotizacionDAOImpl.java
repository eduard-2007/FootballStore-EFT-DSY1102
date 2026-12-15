package cl.duoc.footballstore.dao.impl;

import cl.duoc.footballstore.model.Cliente;
import cl.duoc.footballstore.model.EstadoCotizacion;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import cl.duoc.footballstore.conexion.ConexionBD;
import cl.duoc.footballstore.model.Cotizacion;
import cl.duoc.footballstore.model.CotizacionCatalogo;
import cl.duoc.footballstore.model.CotizacionPersonalizada;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import cl.duoc.footballstore.dao.CotizacionDAO;

public class CotizacionDAOImpl implements CotizacionDAO {

    // Guardar una cotización en SQLite
    public void guardar(Cotizacion cotizacion) throws SQLException {

        if (cotizacion == null || cotizacion.getCliente() == null) {
            throw new IllegalArgumentException(
                    "La cotización y su cliente son obligatorios."
            );
        }

        // Identificar el tipo de cotización
        String tipo;

        if (cotizacion instanceof CotizacionCatalogo) {
            tipo = "CATALOGO";

        } else if (cotizacion instanceof CotizacionPersonalizada) {
            tipo = "PERSONALIZADA";

        } else {
            throw new IllegalArgumentException(
                    "Tipo de cotización no válido."
            );
        }

        String sql = """
                INSERT INTO cotizaciones
                (codigo, id_cliente, fecha, estado, tipo,
                 equipo, temporada, talla, cantidad, ruta_imagen, total)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        int total = cotizacion.calcularTotal();

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            boolean autoCommitAnterior = conexion.getAutoCommit();
            conexion.setAutoCommit(false);

            try {

                // Insertar datos generales
                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sql)) {

                    sentencia.setString(1, cotizacion.getCodigo());
                    sentencia.setInt(2, cotizacion.getCliente().getIdCliente());
                    sentencia.setString(3, cotizacion.getFecha().toString());
                    sentencia.setString(4, cotizacion.getEstado().name());
                    sentencia.setString(5, tipo);
                    sentencia.setString(6, cotizacion.getEquipo());
                    sentencia.setString(7, cotizacion.getTemporada());
                    sentencia.setString(8, cotizacion.getTalla());
                    sentencia.setInt(9, cotizacion.getCantidad());
                    sentencia.setString(10, cotizacion.getRutaImagen());
                    sentencia.setInt(11, total);

                    sentencia.executeUpdate();
                }

                // Obtener el ID generado por SQLite
                long idCotizacion;

                try (Statement sentencia = conexion.createStatement();
                     ResultSet resultado =
                             sentencia.executeQuery("SELECT last_insert_rowid()")) {

                    if (!resultado.next()) {
                        throw new SQLException(
                                "No se pudo obtener el ID de la cotización."
                        );
                    }

                    idCotizacion = resultado.getLong(1);
                }

                // Guardar información específica del tipo
                if (cotizacion instanceof CotizacionCatalogo catalogo) {

                    String sqlCatalogo = """
                            INSERT INTO cotizaciones_catalogo
                            (id_cotizacion, version, edicion)
                            VALUES (?, ?, ?)
                            """;

                    try (PreparedStatement sentencia =
                                 conexion.prepareStatement(sqlCatalogo)) {

                        sentencia.setLong(1, idCotizacion);
                        sentencia.setString(2, catalogo.getVersion());
                        sentencia.setString(3, catalogo.getEdicion());

                        sentencia.executeUpdate();
                    }

                } else if (cotizacion instanceof CotizacionPersonalizada personalizada) {

                    String sqlPersonalizada = """
                            INSERT INTO cotizaciones_personalizadas
                            (id_cotizacion, nombre_jugador,
                             numero_jugador, cantidad_parches)
                            VALUES (?, ?, ?, ?)
                            """;

                    try (PreparedStatement sentencia =
                                 conexion.prepareStatement(sqlPersonalizada)) {

                        sentencia.setLong(1, idCotizacion);
                        sentencia.setString(2, personalizada.getNombreJugador());
                        sentencia.setInt(3, personalizada.getNumeroJugador());
                        sentencia.setInt(4, personalizada.getCantidadParches());

                        sentencia.executeUpdate();
                    }
                }

                // Confirmar transacción
                conexion.commit();

            } catch (SQLException | RuntimeException e) {

                conexion.rollback();
                throw e;

            } finally {
                conexion.setAutoCommit(autoCommitAnterior);
            }
        }
    }


    // Listar todas las cotizaciones
    public List<Cotizacion> listar() throws SQLException {

        List<Cotizacion> cotizaciones = new ArrayList<>();

        String sql = """
            SELECT c.*, 
                   cl.nombre AS nombre_cliente,
                   cl.correo AS correo_cliente,
                   cl.telefono AS telefono_cliente,
                   cc.version,
                   cc.edicion,
                   cp.nombre_jugador,
                   cp.numero_jugador,
                   cp.cantidad_parches
            FROM cotizaciones c
            INNER JOIN clientes cl
                ON c.id_cliente = cl.id_cliente
            LEFT JOIN cotizaciones_catalogo cc
                ON c.id_cotizacion = cc.id_cotizacion
            LEFT JOIN cotizaciones_personalizadas cp
                ON c.id_cotizacion = cp.id_cotizacion
            ORDER BY c.id_cotizacion DESC
            """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                cotizaciones.add(mapearCotizacion(resultado));
            }
        }

        return cotizaciones;
    }

    @Override
    public Cotizacion buscarPorCodigo(String codigo) throws SQLException {

        String sql = """
            SELECT c.*,
                   cl.nombre AS nombre_cliente,
                   cl.correo AS correo_cliente,
                   cl.telefono AS telefono_cliente,
                   cc.version,
                   cc.edicion,
                   cp.nombre_jugador,
                   cp.numero_jugador,
                   cp.cantidad_parches
            FROM cotizaciones c
            INNER JOIN clientes cl
                ON c.id_cliente = cl.id_cliente
            LEFT JOIN cotizaciones_catalogo cc
                ON c.id_cotizacion = cc.id_cotizacion
            LEFT JOIN cotizaciones_personalizadas cp
                ON c.id_cotizacion = cp.id_cotizacion
            WHERE c.codigo = ?
            """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, codigo);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    return mapearCotizacion(resultado);
                }
            }
        }

        return null;
    }

    @Override
    public boolean actualizar(Cotizacion cotizacion) throws SQLException {

        if (cotizacion == null || cotizacion.getCliente() == null) {
            throw new IllegalArgumentException(
                    "La cotización y su cliente son obligatorios."
            );
        }

        String tipo;

        if (cotizacion instanceof CotizacionCatalogo) {
            tipo = "CATALOGO";

        } else if (cotizacion instanceof CotizacionPersonalizada) {
            tipo = "PERSONALIZADA";

        } else {
            throw new IllegalArgumentException("Tipo de cotización no válido.");
        }

        String sql = """
            UPDATE cotizaciones
            SET id_cliente = ?,
                estado = ?,
                tipo = ?,
                equipo = ?,
                temporada = ?,
                talla = ?,
                cantidad = ?,
                ruta_imagen = ?,
                total = ?
            WHERE codigo = ?
            """;

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            boolean autoCommitAnterior = conexion.getAutoCommit();
            conexion.setAutoCommit(false);

            try {

                long idCotizacion;
                EstadoCotizacion estadoActual;

                // Consultar cotización existente
                String sqlBuscar = """
                    SELECT id_cotizacion, estado
                    FROM cotizaciones
                    WHERE codigo = ?
                    """;

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlBuscar)) {

                    sentencia.setString(1, cotizacion.getCodigo());

                    try (ResultSet resultado = sentencia.executeQuery()) {

                        if (!resultado.next()) {
                            conexion.rollback();
                            return false;
                        }

                        idCotizacion = resultado.getLong("id_cotizacion");

                        estadoActual = EstadoCotizacion.valueOf(
                                resultado.getString("estado")
                        );
                    }
                }

                // No permitir modificar cotizaciones entregadas
                if (estadoActual == EstadoCotizacion.ENTREGADA) {
                    throw new IllegalStateException(
                            "No se puede modificar una cotización entregada."
                    );
                }

                // Impedir retroceder o saltar estados
                if (cotizacion.getEstado().ordinal() < estadoActual.ordinal()
                        || cotizacion.getEstado().ordinal() > estadoActual.ordinal() + 1) {

                    throw new IllegalStateException(
                            "No se puede retroceder ni saltar estados."
                    );
                }

                // Actualizar datos generales
                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sql)) {

                    sentencia.setInt(1, cotizacion.getCliente().getIdCliente());
                    sentencia.setString(2, cotizacion.getEstado().name());
                    sentencia.setString(3, tipo);
                    sentencia.setString(4, cotizacion.getEquipo());
                    sentencia.setString(5, cotizacion.getTemporada());
                    sentencia.setString(6, cotizacion.getTalla());
                    sentencia.setInt(7, cotizacion.getCantidad());
                    sentencia.setString(8, cotizacion.getRutaImagen());
                    sentencia.setInt(9, cotizacion.calcularTotal());
                    sentencia.setString(10, cotizacion.getCodigo());

                    sentencia.executeUpdate();
                }

                // Eliminar datos específicos anteriores
                try (PreparedStatement sentencia =
                             conexion.prepareStatement(
                                     "DELETE FROM cotizaciones_catalogo WHERE id_cotizacion = ?")) {

                    sentencia.setLong(1, idCotizacion);
                    sentencia.executeUpdate();
                }

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(
                                     "DELETE FROM cotizaciones_personalizadas WHERE id_cotizacion = ?")) {

                    sentencia.setLong(1, idCotizacion);
                    sentencia.executeUpdate();
                }

                // Guardar los datos específicos actualizados
                if (cotizacion instanceof CotizacionCatalogo catalogo) {

                    String sqlCatalogo = """
                        INSERT INTO cotizaciones_catalogo
                        (id_cotizacion, version, edicion)
                        VALUES (?, ?, ?)
                        """;

                    try (PreparedStatement sentencia =
                                 conexion.prepareStatement(sqlCatalogo)) {

                        sentencia.setLong(1, idCotizacion);
                        sentencia.setString(2, catalogo.getVersion());
                        sentencia.setString(3, catalogo.getEdicion());

                        sentencia.executeUpdate();
                    }

                } else if (cotizacion instanceof CotizacionPersonalizada personalizada) {

                    String sqlPersonalizada = """
                        INSERT INTO cotizaciones_personalizadas
                        (id_cotizacion, nombre_jugador,
                         numero_jugador, cantidad_parches)
                        VALUES (?, ?, ?, ?)
                        """;

                    try (PreparedStatement sentencia =
                                 conexion.prepareStatement(sqlPersonalizada)) {

                        sentencia.setLong(1, idCotizacion);
                        sentencia.setString(2, personalizada.getNombreJugador());
                        sentencia.setInt(3, personalizada.getNumeroJugador());
                        sentencia.setInt(4, personalizada.getCantidadParches());

                        sentencia.executeUpdate();
                    }
                }

                conexion.commit();
                return true;

            } catch (SQLException | RuntimeException e) {

                conexion.rollback();
                throw e;

            } finally {
                conexion.setAutoCommit(autoCommitAnterior);
            }
        }
    }


    @Override
    public boolean eliminar(String codigo) throws SQLException {

        String sqlBuscar = """
            SELECT estado
            FROM cotizaciones
            WHERE codigo = ?
            """;

        String sqlEliminar = """
            DELETE FROM cotizaciones
            WHERE codigo = ?
            """;

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            boolean autoCommitAnterior = conexion.getAutoCommit();
            conexion.setAutoCommit(false);

            try {

                EstadoCotizacion estado;

                // Comprobar que existe la cotización
                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlBuscar)) {

                    sentencia.setString(1, codigo);

                    try (ResultSet resultado = sentencia.executeQuery()) {

                        if (!resultado.next()) {
                            conexion.rollback();
                            return false;
                        }

                        estado = EstadoCotizacion.valueOf(
                                resultado.getString("estado")
                        );
                    }
                }

                // No permitir eliminar cotizaciones entregadas
                if (estado == EstadoCotizacion.ENTREGADA) {
                    throw new IllegalStateException(
                            "No se puede eliminar una cotización entregada."
                    );
                }

                // Eliminar cotización
                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlEliminar)) {

                    sentencia.setString(1, codigo);

                    int filas = sentencia.executeUpdate();

                    conexion.commit();

                    return filas > 0;
                }

            } catch (SQLException | RuntimeException e) {

                conexion.rollback();
                throw e;

            } finally {
                conexion.setAutoCommit(autoCommitAnterior);
            }
        }
    }


    // Convertir un registro de SQLite en un objeto Cotizacion
    private Cotizacion mapearCotizacion(ResultSet resultado)
            throws SQLException {

        // Recuperar el cliente asociado
        Cliente cliente = new Cliente(
                resultado.getInt("id_cliente"),
                resultado.getString("nombre_cliente"),
                resultado.getString("correo_cliente"),
                resultado.getString("telefono_cliente")
        );

        // Recuperar datos generales
        String codigo = resultado.getString("codigo");

        LocalDate fecha = LocalDate.parse(
                resultado.getString("fecha")
        );

        EstadoCotizacion estado = EstadoCotizacion.valueOf(
                resultado.getString("estado")
        );

        String equipo = resultado.getString("equipo");
        String temporada = resultado.getString("temporada");
        String talla = resultado.getString("talla");
        int cantidad = resultado.getInt("cantidad");
        String rutaImagen = resultado.getString("ruta_imagen");

        String tipo = resultado.getString("tipo");

        // Identificar el tipo de camiseta
        if ("CATALOGO".equals(tipo)) {

            return new CotizacionCatalogo(
                    codigo,
                    cliente,
                    fecha,
                    estado,
                    equipo,
                    temporada,
                    talla,
                    cantidad,
                    rutaImagen,
                    resultado.getString("version"),
                    resultado.getString("edicion")
            );

        } else if ("PERSONALIZADA".equals(tipo)) {

            return new CotizacionPersonalizada(
                    codigo,
                    cliente,
                    fecha,
                    estado,
                    equipo,
                    temporada,
                    talla,
                    cantidad,
                    rutaImagen,
                    resultado.getString("nombre_jugador"),
                    resultado.getInt("numero_jugador"),
                    resultado.getInt("cantidad_parches")
            );
        }

        throw new SQLException("Tipo de cotización desconocido: " + tipo);
    }


}