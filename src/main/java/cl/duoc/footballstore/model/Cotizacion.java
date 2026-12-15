package cl.duoc.footballstore.model;

import java.time.LocalDate;

public abstract class Cotizacion {

    private final String codigo;
    private Cliente cliente;
    private final LocalDate fecha;
    private EstadoCotizacion estado;

    // Datos comunes de la camiseta
    private String equipo;
    private String temporada;
    private String talla;
    private int cantidad;
    private String rutaImagen;

    // Constructor para cotizaciones nuevas
    protected Cotizacion(String codigo, Cliente cliente,
                         String equipo, String temporada,
                         String talla, int cantidad,
                         String rutaImagen) {

        this(codigo, cliente, LocalDate.now(),
                EstadoCotizacion.COTIZADA,
                equipo, temporada, talla, cantidad, rutaImagen);
    }

    // Constructor para recuperar cotizaciones desde SQLite
    protected Cotizacion(String codigo, Cliente cliente,
                         LocalDate fecha, EstadoCotizacion estado,
                         String equipo, String temporada,
                         String talla, int cantidad,
                         String rutaImagen) {

        this.codigo = codigo;
        this.cliente = cliente;
        this.fecha = fecha;
        this.estado = estado;
        this.equipo = equipo;
        this.temporada = temporada;
        this.talla = talla;
        this.cantidad = cantidad;
        this.rutaImagen = rutaImagen;
    }

    public abstract int calcularTotal();

    public void avanzarEstado() {

        EstadoCotizacion[] estados = EstadoCotizacion.values();

        if (estado == estados[estados.length - 1]) {
            throw new IllegalStateException(
                    "La cotización ya está en su estado final."
            );
        }

        estado = estados[estado.ordinal() + 1];
    }

    public String getCodigo() {
        return codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public EstadoCotizacion getEstado() {
        return estado;
    }

    public String getEquipo() {
        return equipo;
    }

    public void setEquipo(String equipo) {
        this.equipo = equipo;
    }

    public String getTemporada() {
        return temporada;
    }

    public void setTemporada(String temporada) {
        this.temporada = temporada;
    }

    public String getTalla() {
        return talla;
    }

    public void setTalla(String talla) {
        this.talla = talla;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public String getRutaImagen() {
        return rutaImagen;
    }

    public void setRutaImagen(String rutaImagen) {
        this.rutaImagen = rutaImagen;
    }
}