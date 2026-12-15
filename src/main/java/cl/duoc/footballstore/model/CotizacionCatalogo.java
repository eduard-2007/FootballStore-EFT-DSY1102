package cl.duoc.footballstore.model;

import java.time.LocalDate;

public class CotizacionCatalogo extends Cotizacion implements GenerableResumen {

    private String version;
    private String edicion;

    public CotizacionCatalogo(String codigo, Cliente cliente,
                              String equipo, String temporada,
                              String talla, int cantidad,
                              String rutaImagen,
                              String version, String edicion) {

        super(codigo, cliente, equipo, temporada, talla,
                cantidad, rutaImagen);

        this.version = version;
        this.edicion = edicion;
    }

    @Override
    public int calcularTotal() {

        int precioUnitario;

        if (edicion.equalsIgnoreCase("Jugador")) {
            precioUnitario = 45000;
        } else if (edicion.equalsIgnoreCase("Aficionado")) {
            precioUnitario = 30000;
        } else {
            throw new IllegalArgumentException("Edición no válida.");
        }

        if (version.equalsIgnoreCase("Tercera")) {
            precioUnitario += 5000;
        }

        return precioUnitario * getCantidad();
    }

    @Override
    public String generarResumen() {

        return "Camiseta de catálogo"
                + "\nEquipo: " + getEquipo()
                + "\nTemporada: " + getTemporada()
                + "\nVersión: " + version
                + "\nEdición: " + edicion
                + "\nTalla: " + getTalla()
                + "\nCantidad: " + getCantidad()
                + "\nTotal: $" + calcularTotal();
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getEdicion() {
        return edicion;
    }

    public void setEdicion(String edicion) {
        this.edicion = edicion;
    }


    // Constructor para recuperar cotizaciones desde SQLite
    public CotizacionCatalogo(String codigo, Cliente cliente,
                              LocalDate fecha, EstadoCotizacion estado,
                              String equipo, String temporada,
                              String talla, int cantidad,
                              String rutaImagen,
                              String version, String edicion) {

        super(codigo, cliente, fecha, estado,
                equipo, temporada, talla, cantidad, rutaImagen);

        this.version = version;
        this.edicion = edicion;
    }
}
