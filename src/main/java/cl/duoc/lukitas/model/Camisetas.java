package cl.duoc.lukitas.model;


public abstract class Camisetas {

    public static final double PRECIO_MAXIMO = 200000;
    public static final int STOCK_MAXIMO = 999;
    public static final int STOCK_MINIMO_VENTA = 1;

    private String codigo;
    private String equipo;
    private Talla talla;
    private double precio;
    private int stock;

    protected Camisetas(String codigo, String equipo, Talla talla, double precio, int stock) {
        setCodigo(codigo);
        setEquipo(equipo);
        setTalla(talla);
        setPrecio(precio);
        setStock(stock);
    }

    public abstract String getTipo();

    public abstract int getIdTipo();

    public abstract Talla getTallaMinima();

    public abstract Talla getTallaMaxima();

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código es obligatorio.");
        }
        String valor = codigo.trim().toUpperCase();
        if (!valor.matches("^[A-Z]{3}\\d{3}$")) {
            throw new IllegalArgumentException("El código debe tener 3 letras y 3 números (ej: MEN001).");
        }
        this.codigo = valor;
    }

    public String getEquipo() {
        return equipo;
    }

    public void setEquipo(String equipo) {
        if (equipo == null || equipo.trim().isEmpty()) {
            throw new IllegalArgumentException("El equipo es obligatorio.");
        }
        if (equipo.trim().length() > 50) {
            throw new IllegalArgumentException("El equipo no puede superar los 50 caracteres.");
        }
        this.equipo = equipo.trim();
    }

    public Talla getTalla() {
        return talla;
    }

    public void setTalla(Talla talla) {
        if (talla == null) {
            throw new IllegalArgumentException("La talla es obligatoria.");
        }
        if (!talla.estaEntre(getTallaMinima(), getTallaMaxima())) {
            throw new IllegalArgumentException("La talla " + talla + " no está disponible para camisetas de "
                    + getTipo() + " (" + getTallaMinima() + " a " + getTallaMaxima() + ").");
        }
        this.talla = talla;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        if (precio <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a 0.");
        }
        if (precio > PRECIO_MAXIMO) {
            throw new IllegalArgumentException("El precio no puede superar $200.000.");
        }
        this.precio = precio;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0 || stock > STOCK_MAXIMO) {
            throw new IllegalArgumentException("El stock debe estar entre 0 y " + STOCK_MAXIMO + ".");
        }
        this.stock = stock;
    }

    public boolean puedeVenderse() {
        return stock > STOCK_MINIMO_VENTA;
    }

    public double calcularSubtotal() {
        return calcularSubtotal(1);
    }

    public double calcularSubtotal(int cantidad) {
        if (cantidad < 1) {
            throw new IllegalArgumentException("La cantidad debe ser al menos 1.");
        }
        return precio * cantidad;
    }

    @Override
    public String toString() {
        return codigo + " - " + equipo + " (" + talla + ")";
    }
}
