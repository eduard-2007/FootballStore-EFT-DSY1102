package cl.duoc.footballstore.conexion;

import cl.duoc.footballstore.dao.CotizacionDAO;
import cl.duoc.footballstore.dao.impl.ClienteDAOImpl;
import cl.duoc.footballstore.dao.impl.CotizacionDAOImpl;
import cl.duoc.footballstore.model.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CotizacionDAOTest {

    @TempDir
    Path tempDir;

    private String urlAnterior;
    private Cliente cliente;
    private CotizacionDAO cotizacionDAO;

    @BeforeEach
    void prepararBaseDatos() throws Exception {

        urlAnterior = System.getProperty("footballstore.db.url");

        System.setProperty(
                "footballstore.db.url",
                "jdbc:sqlite:" + tempDir.resolve("test.db")
        );

        InitializerBD.inicializar();

        ClienteDAOImpl clienteDAO = new ClienteDAOImpl();

        clienteDAO.guardar(new Cliente(
                0,
                "Cliente de prueba",
                "prueba@test.cl",
                "123456789"
        ));

        cliente = clienteDAO.listar().get(0);

        cotizacionDAO = new CotizacionDAOImpl();
    }

    @AfterEach
    void restaurarConfiguracion() {

        if (urlAnterior == null) {
            System.clearProperty("footballstore.db.url");
        } else {
            System.setProperty("footballstore.db.url", urlAnterior);
        }
    }

    @Test
    void debeGuardarYListarCotizaciones() throws Exception {

        CotizacionCatalogo catalogo = new CotizacionCatalogo(
                "TEST-CAT-001",
                cliente,
                "Real Madrid",
                "2025/2026",
                "M",
                1,
                null,
                "Local",
                "Aficionado"
        );

        CotizacionPersonalizada personalizada =
                new CotizacionPersonalizada(
                        "TEST-PER-001",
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

        cotizacionDAO.guardar(catalogo);
        cotizacionDAO.guardar(personalizada);

        assertEquals(2, cotizacionDAO.listar().size());

        assertNotNull(cotizacionDAO.buscarPorCodigo("TEST-CAT-001"));
        assertNotNull(cotizacionDAO.buscarPorCodigo("TEST-PER-001"));

        assertEquals(30000, catalogo.calcularTotal());
        assertEquals(45000, personalizada.calcularTotal());
    }

    @Test
    void debeActualizarEstadoDeCotizacion() throws Exception {

        CotizacionCatalogo catalogo = new CotizacionCatalogo(
                "TEST-CAT-002",
                cliente,
                "Real Madrid",
                "2025/2026",
                "M",
                1,
                null,
                "Local",
                "Aficionado"
        );

        cotizacionDAO.guardar(catalogo);

        Cotizacion recuperada =
                cotizacionDAO.buscarPorCodigo("TEST-CAT-002");

        recuperada.avanzarEstado();

        assertTrue(cotizacionDAO.actualizar(recuperada));

        assertEquals(
                EstadoCotizacion.ACEPTADA,
                cotizacionDAO.buscarPorCodigo("TEST-CAT-002").getEstado()
        );
    }

    @Test
    void debeEliminarCotizacion() throws Exception {

        CotizacionCatalogo catalogo = new CotizacionCatalogo(
                "TEST-CAT-003",
                cliente,
                "Real Madrid",
                "2025/2026",
                "M",
                1,
                null,
                "Local",
                "Aficionado"
        );

        cotizacionDAO.guardar(catalogo);

        assertTrue(cotizacionDAO.eliminar("TEST-CAT-003"));

        assertNull(cotizacionDAO.buscarPorCodigo("TEST-CAT-003"));
    }
}