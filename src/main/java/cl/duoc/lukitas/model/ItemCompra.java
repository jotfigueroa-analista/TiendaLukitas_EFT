package cl.duoc.lukitas.model;


public class ItemCompra {

    private final Camisetas camiseta;
    private int cantidad;

    public ItemCompra(Camisetas camiseta, int cantidad) {
        if (camiseta == null) {
            throw new IllegalArgumentException("Debe seleccionar una camiseta.");
        }
        this.camiseta = camiseta;
        setCantidad(cantidad);
    }

    public Camisetas getCamiseta() {
        return camiseta;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad < 1) {
            throw new IllegalArgumentException("La cantidad debe ser al menos 1.");
        }
        this.cantidad = cantidad;
    }

    public double getSubtotal() {
        return camiseta.calcularSubtotal(cantidad);
    }
}
