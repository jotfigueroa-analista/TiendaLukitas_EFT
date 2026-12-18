package cl.duoc.lukitas.model;

import java.time.Year;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class CamisetaLigaMayor extends Camisetas implements Descontable {

    public static final String TIPO = "Liga Mayor";
    public static final int ID_TIPO = 2;
    public static final double DESCUENTO = 0.10;
    public static final int TALLAS_DISTINTAS_MINIMAS = 2;
    public static final int TEMPORADA_MINIMA = 2000;
    public static final Talla TALLA_MINIMA = Talla.S;
    public static final Talla TALLA_MAXIMA = Talla.XXL;

    private int temporada;

    public CamisetaLigaMayor(String codigo, String equipo, Talla talla, double precio, int stock, int temporada) {
        super(codigo, equipo, talla, precio, stock);
        setTemporada(temporada);
    }

    public int getTemporada() {
        return temporada;
    }

    public void setTemporada(int temporada) {
        int maxima = Year.now().getValue() + 1;
        if (temporada < TEMPORADA_MINIMA || temporada > maxima) {
            throw new IllegalArgumentException("La temporada debe estar entre " + TEMPORADA_MINIMA + " y " + maxima + ".");
        }
        this.temporada = temporada;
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
        Set<Talla> tallas = new HashSet<>();
        for (ItemCompra item : items) {
            tallas.add(item.getCamiseta().getTalla());
        }
        return tallas.size() >= TALLAS_DISTINTAS_MINIMAS ? DESCUENTO : 0;
    }
}
