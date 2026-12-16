package cl.duoc.footballstore.conexion;

import cl.duoc.footballstore.dao.CotizacionDAO;
import cl.duoc.footballstore.dao.impl.ClienteDAOImpl;
import cl.duoc.footballstore.dao.impl.CotizacionDAOImpl;
import cl.duoc.footballstore.model.*;

import java.util.List;
import java.util.UUID;

public class PruebaCotizacionDAO {

    public static void main(String[] args) {

        try {

            // Inicializar base de datos
            InitializerBD.inicializar();

            // Buscar clientes registrados
            ClienteDAOImpl clienteDAO = new ClienteDAOImpl();

            List<Cliente> clientes = clienteDAO.listar();

            if (clientes.isEmpty()) {
                System.out.println("No hay clientes registrados.");
                return;
            }

            Cliente cliente = clientes.get(0);

            System.out.println("Cliente seleccionado: " + cliente.getNombre());

            // Crear DAO de cotizaciones
            CotizacionDAO cotizacionDAO = new CotizacionDAOImpl();

            String codigoPrueba = UUID.randomUUID()
                    .toString().substring(0, 8).toUpperCase();

            // Crear cotización de catálogo
            CotizacionCatalogo catalogo = new CotizacionCatalogo(
                    "TEST-CAT-" + codigoPrueba,
                    cliente,
                    "Real Madrid",
                    "2025/2026",
                    "M",
                    1,
                    null,
                    "Local",
                    "Aficionado"
            );

            // Crear cotización personalizada
            CotizacionPersonalizada personalizada =
                    new CotizacionPersonalizada(
                            "TEST-PER-" + codigoPrueba,
                            cliente,
                            "Barcelona",
                            "2025/2026",
                            "L",
                            1,
                            null,
                            "MESSI",
                            10,
                            2
                    );

            // Guardar ambas cotizaciones
            cotizacionDAO.guardar(catalogo);
            cotizacionDAO.guardar(personalizada);

            System.out.println("\n¡COTIZACIONES GUARDADAS!");

            // Recuperar cotizaciones
            Cotizacion recuperadaCatalogo =
                    cotizacionDAO.buscarPorCodigo(catalogo.getCodigo());

            Cotizacion recuperadaPersonalizada =
                    cotizacionDAO.buscarPorCodigo(personalizada.getCodigo());

            System.out.println("\n--- RESULTADOS ---");

            mostrarCotizacion(recuperadaCatalogo);
            mostrarCotizacion(recuperadaPersonalizada);

            // Probar avance de estado
            System.out.println("\n--- PRUEBA DE AVANCE DE ESTADO ---");

            recuperadaCatalogo.avanzarEstado();

            boolean actualizado = cotizacionDAO.actualizar(recuperadaCatalogo);

            System.out.println("Actualización realizada: " + actualizado);

            Cotizacion catalogoActualizada =
                    cotizacionDAO.buscarPorCodigo(recuperadaCatalogo.getCodigo());

            System.out.println("Estado guardado en SQLite: "
                    + catalogoActualizada.getEstado());

            // Probar eliminación de cotización personalizada
            System.out.println("\n--- PRUEBA DE ELIMINACIÓN ---");

            boolean eliminada = cotizacionDAO.eliminar(
                    recuperadaPersonalizada.getCodigo()
            );

            System.out.println("Eliminación realizada: " + eliminada);

            Cotizacion busquedaEliminada =
                    cotizacionDAO.buscarPorCodigo(
                            recuperadaPersonalizada.getCodigo()
                    );

            System.out.println("¿Sigue existiendo? " + (busquedaEliminada != null));

            // Comprobar listado
            List<Cotizacion> todas = cotizacionDAO.listar();

            System.out.println("\nCotizaciones registradas en SQLite: "
                    + todas.size());

        } catch (Exception e) {

            System.out.println("ERROR EN LA PRUEBA DE COTIZACIONES");
            e.printStackTrace();
        }
    }

    private static void mostrarCotizacion(Cotizacion cotizacion) {

        if (cotizacion == null) {
            System.out.println("No se encontró la cotización.");
            return;
        }

        System.out.println("-------------------------");
        System.out.println("Código: " + cotizacion.getCodigo());
        System.out.println("Cliente: " + cotizacion.getCliente().getNombre());
        System.out.println("Equipo: " + cotizacion.getEquipo());
        System.out.println("Estado: " + cotizacion.getEstado());
        System.out.println("Total: $" + cotizacion.calcularTotal());
        System.out.println("Tipo: " + cotizacion.getClass().getSimpleName());
    }
}