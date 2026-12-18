package cl.duoc.lukitas.model;


public enum Talla {
    T16("Talla 16"),
    XS("XS"),
    S("S"),
    M("M"),
    L("L"),
    XL("XL"),
    XXL("XXL");

    private final String etiqueta;

    Talla(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean estaEntre(Talla min, Talla max) {
        return ordinal() >= min.ordinal() && ordinal() <= max.ordinal();
    }

    public static Talla[] rango(Talla min, Talla max) {
        Talla[] todas = values();
        Talla[] resultado = new Talla[max.ordinal() - min.ordinal() + 1];
        System.arraycopy(todas, min.ordinal(), resultado, 0, resultado.length);
        return resultado;
    }

    public static Talla desdeCodigo(String codigo) {
        if (codigo == null) {
            return null;
        }
        for (Talla t : values()) {
            if (t.name().equalsIgnoreCase(codigo.trim())) {
                return t;
            }
        }
        throw new IllegalArgumentException("Talla desconocida: " + codigo);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
