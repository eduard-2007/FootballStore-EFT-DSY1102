package cl.duoc.footballstore.dao;

import cl.duoc.footballstore.model.Cotizacion;

import java.sql.SQLException;
import java.util.List;

public interface CotizacionDAO {

    // Registrar una cotización
    void guardar(Cotizacion cotizacion) throws SQLException;

    // Obtener todas las cotizaciones
    List<Cotizacion> listar() throws SQLException;

    // Buscar una cotización por su código
    Cotizacion buscarPorCodigo(String codigo) throws SQLException;

    // Actualizar una cotización
    boolean actualizar(Cotizacion cotizacion) throws SQLException;

    // Eliminar una cotización
    boolean eliminar(String codigo) throws SQLException;
}