package cl.duoc.restaurantepicadeyoda.modelo;

public class Almuerzo extends Menu {

    public static final String TIPO = "Almuerzo";
    private static final double COSTO_BASE = 6000;
    private static final double EXTRA_AGREGADO = 1500;

    private boolean agregadoAlmuerzo;

    public Almuerzo(String descripcion, int cantidad, boolean agregadoAlmuerzo) {
        super(descripcion, cantidad);
        this.agregadoAlmuerzo = agregadoAlmuerzo;
    }

    public boolean isAgregadoAlmuerzo() {
        return agregadoAlmuerzo;
    }

    public void setAgregadoAlmuerzo(boolean agregadoAlmuerzo) {
        this.agregadoAlmuerzo = agregadoAlmuerzo;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoMenu() {
        double unitario = COSTO_BASE + (agregadoAlmuerzo ? EXTRA_AGREGADO : 0);
        return unitario * getCantidad();
    }
}

