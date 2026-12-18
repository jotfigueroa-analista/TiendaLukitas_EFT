package cl.duoc.lukitas.model;

import java.util.List;


public class EquipoLocal extends Camisetas implements Descontable {

    public static final String TIPO = "Equipo Local";
    public static final int ID_TIPO = 3;
    public static final double DESCUENTO = 0.10;
    public static final Talla TALLA_MINIMA = Talla.T16;
    public static final Talla TALLA_MAXIMA = Talla.XXL;

    private boolean esVisita;

    public EquipoLocal(String codigo, String equipo, Talla talla, double precio, int stock, boolean esVisita) {
        super(codigo, equipo, talla, precio, stock);
        setEsVisita(esVisita);
    }

    public boolean isEsVisita() {
        return esVisita;
    }

    public void setEsVisita(boolean esVisita) {
        this.esVisita = esVisita;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int getIdTipo() {
        return ID_TIPO;
    }

    @Override
    public Talla getTallaMinima() {
        return TALLA_MINIMA;
    }

    @Override
    public Talla getTallaMaxima() {
        return TALLA_MAXIMA;
    }

    @Override
    public double calcularPorcentajeDescuento(List<ItemCompra> items) {
        return items.isEmpty() ? 0 : DESCUENTO;
    }
}
