package cl.duoc.lukitas.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class Compra {

    private final List<ItemCompra> items = new ArrayList<>();

    public List<ItemCompra> getItems() {
        return Collections.unmodifiableList(items);
    }

    public ItemCompra buscarItem(String codigo) {
        for (ItemCompra item : items) {
            if (item.getCamiseta().getCodigo().equals(codigo)) {
                return item;
            }
        }
        return null;
    }

    public int cantidadEnCarrito(String codigo) {
        ItemCompra item = buscarItem(codigo);
        return item == null ? 0 : item.getCantidad();
    }

    public void agregarItem(Camisetas camiseta, int cantidad) {
        ItemCompra existente = buscarItem(camiseta.getCodigo());
        if (existente != null) {
            existente.setCantidad(existente.getCantidad() + cantidad);
        } else {
            items.add(new ItemCompra(camiseta, cantidad));
        }
    }

    public void quitarItem(String codigo) {
        items.removeIf(item -> item.getCamiseta().getCodigo().equals(codigo));
    }

    public void vaciar() {
        items.clear();
    }

    public boolean estaVacia() {
        return items.isEmpty();
    }

    public boolean esMezclada() {
        Set<String> tipos = new HashSet<>();
        for (ItemCompra item : items) {
            tipos.add(item.getCamiseta().getTipo());
        }
        return tipos.size() > 1;
    }

    public double calcularSubtotal() {
        double subtotal = 0;
        for (ItemCompra item : items) {
            subtotal += item.getSubtotal();
        }
        return subtotal;
    }

    public double calcularPorcentajeDescuento() {
        if (items.isEmpty() || esMezclada()) {
            return 0;
        }
        Camisetas primera = items.get(0).getCamiseta();
        if (primera instanceof Descontable descontable) {
            return descontable.calcularPorcentajeDescuento(items);
        }
        return 0;
    }

    public double calcularDescuento() {
        return Math.round(calcularSubtotal() * calcularPorcentajeDescuento());
    }

    public double calcularTotal() {
        return calcularSubtotal() - calcularDescuento();
    }
}
