package cl.duoc.restaurantepicadeyoda.modelo;

public class Desayuno extends Menu implements ParaLlevar {

    public static final String TIPO = "Desayuno";
    private static final double COSTO_BASE = 3500;
    private static final double EXTRA_AGREGADO = 1000;
    private static final double EXTRA_LLEVAR = 500;

    private boolean agregadoDesayuno;
    private boolean paraLlevar;

    public Desayuno(String descripcion, int cantidad, boolean agregadoDesayuno, boolean paraLlevar) {
        super(descripcion, cantidad);
        this.agregadoDesayuno = agregadoDesayuno;
        this.paraLlevar = paraLlevar;
    }

    public boolean isAgregadoDesayuno() {
        return agregadoDesayuno;
    }

    public void setAgregadoDesayuno(boolean agregadoDesayuno) {
        this.agregadoDesayuno = agregadoDesayuno;
    }

    @Override
    public boolean isParaLlevar() {
        return paraLlevar;
    }

    @Override
    public void setParaLlevar(boolean paraLlevar) {
        this.paraLlevar = paraLlevar;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoMenu() {
        double unitario = COSTO_BASE + (agregadoDesayuno ? EXTRA_AGREGADO : 0);
        double total = unitario * getCantidad();
        if (paraLlevar) {
            total += EXTRA_LLEVAR;
        }
        return total;
    }
}
