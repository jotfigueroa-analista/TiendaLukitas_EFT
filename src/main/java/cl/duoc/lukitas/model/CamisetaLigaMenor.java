package cl.duoc.lukitas.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class CamisetaLigaMenor extends Camisetas implements Descontable {

    public static final String TIPO = "Liga Menor";
    public static final int ID_TIPO = 1;
    public static final double DESCUENTO = 0.30;
    public static final int MINIMO_MISMA_TALLA = 3;
    public static final Talla TALLA_MINIMA = Talla.XS;
    public static final Talla TALLA_MAXIMA = Talla.XL;

    private String categoria;

    public CamisetaLigaMenor(String codigo, String equipo, Talla talla, double precio, int stock, String categoria) {
        super(codigo, equipo, talla, precio, stock);
        setCategoria(categoria);
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("La categoría es obligatoria (ej: Sub-12).");
        }
        if (categoria.trim().length() > 20) {
            throw new IllegalArgumentException("La categoría no puede superar los 20 caracteres.");
        }
        this.categoria = categoria.trim();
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
        Map<Talla, Integer> unidadesPorTalla = new HashMap<>();
        for (ItemCompra item : items) {
            unidadesPorTalla.merge(item.getCamiseta().getTalla(), item.getCantidad(), Integer::sum);
        }
        for (int unidades : unidadesPorTalla.values()) {
            if (unidades > MINIMO_MISMA_TALLA) {
                return DESCUENTO;
            }
        }
        return 0;
    }
}
