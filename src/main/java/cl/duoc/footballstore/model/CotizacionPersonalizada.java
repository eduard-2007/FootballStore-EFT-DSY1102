package cl.duoc.footballstore.model;

import java.time.LocalDate;

public class CotizacionPersonalizada extends Cotizacion implements GenerableResumen {

    private String nombreJugador;
    private int numeroJugador;
    private int cantidadParches;

    public CotizacionPersonalizada(String codigo, Cliente cliente,
                                   String equipo, String temporada,
                                   String talla, int cantidad,
                                   String rutaImagen,
                                   String nombreJugador,
                                   int numeroJugador,
                                   int cantidadParches) {

        super(codigo, cliente, equipo, temporada, talla,
                cantidad, rutaImagen);

        this.nombreJugador = nombreJugador;
        this.numeroJugador = numeroJugador;
        this.cantidadParches = cantidadParches;

        validarDatos();
    }

    private void validarDatos() {

        if (nombreJugador == null || nombreJugador.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar el nombre del jugador.");
        }

        if (numeroJugador < 0 || numeroJugador > 99) {
            throw new IllegalArgumentException("El número debe estar entre 0 y 99.");
        }

        if (cantidadParches < 0) {
            throw new IllegalArgumentException("La cantidad de parches no puede ser negativa.");
        }
    }

    @Override
    public int calcularTotal() {

        int precioBase = 35000;
        int precioNombre = 3000;
        int precioNumero = 2000;
        int precioParche = 2500;

        int totalUnitario = precioBase
                + precioNombre
                + precioNumero
                + (cantidadParches * precioParche);

        return totalUnitario * getCantidad();
    }

    @Override
    public String generarResumen() {

        return "Camiseta personalizada"
                + "\nEquipo: " + getEquipo()
                + "\nTemporada: " + getTemporada()
                + "\nNombre: " + nombreJugador
                + "\nNúmero: " + numeroJugador
                + "\nParches: " + cantidadParches
                + "\nTalla: " + getTalla()
                + "\nCantidad: " + getCantidad()
                + "\nTotal: $" + calcularTotal();
    }

    public String getNombreJugador() {
        return nombreJugador;
    }

    public void setNombreJugador(String nombreJugador) {
        if (nombreJugador == null || nombreJugador.isBlank()) {
            throw new IllegalArgumentException(
                    "Debe ingresar el nombre del jugador.");
        }
        this.nombreJugador = nombreJugador;
    }

    public void setNumeroJugador(int numeroJugador) {
        if (numeroJugador < 0 || numeroJugador > 99) {
            throw new IllegalArgumentException(
                    "El número debe estar entre 0 y 99.");
        }
        this.numeroJugador = numeroJugador;
    }

    public int getNumeroJugador() {
        return numeroJugador;
    }

    public int getCantidadParches() {
        return cantidadParches;
    }

    public void setCantidadParches(int cantidadParches) {
        if (cantidadParches < 0) {
            throw new IllegalArgumentException(
                    "La cantidad de parches no puede ser negativa.");
        }
        this.cantidadParches = cantidadParches;
    }


    // Constructor para recuperar cotizaciones desde SQLite
    public CotizacionPersonalizada(String codigo, Cliente cliente,
                                   LocalDate fecha, EstadoCotizacion estado,
                                   String equipo, String temporada,
                                   String talla, int cantidad,
                                   String rutaImagen,
                                   String nombreJugador,
                                   int numeroJugador,
                                   int cantidadParches) {

        super(codigo, cliente, fecha, estado,
                equipo, temporada, talla, cantidad, rutaImagen);

        this.nombreJugador = nombreJugador;
        this.numeroJugador = numeroJugador;
        this.cantidadParches = cantidadParches;

        validarDatos();
    }
}