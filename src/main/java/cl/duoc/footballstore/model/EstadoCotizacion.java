package cl.duoc.footballstore.model;

public enum EstadoCotizacion {

    COTIZADA("Cotizada"),
    ACEPTADA("Aceptada"),
    EN_PREPARACION("En preparación"),
    LISTA_PARA_ENTREGA("Lista para entrega"),
    ENTREGADA("Entregada");

    private final String descripcion;

    EstadoCotizacion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}