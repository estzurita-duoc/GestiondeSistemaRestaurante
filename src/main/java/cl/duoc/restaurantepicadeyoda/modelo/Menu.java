package cl.duoc.restaurantepicadeyoda.modelo;

public abstract class Menu {

    private int id;
    private String descripcion;
    private int cantidad;

    protected Menu(String descripcion, int cantidad) {
        setDescripcion(descripcion);
        setCantidad(cantidad);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad < 1 || cantidad > 50) {
            throw new IllegalArgumentException("La cantidad debe estar entre 1 y 50.");
        }
        this.cantidad = cantidad;
    }

    public abstract String getTipo();

    public abstract double calcularCostoMenu();
}
