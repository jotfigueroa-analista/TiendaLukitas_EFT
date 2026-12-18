package cl.duoc.lukitas.repository;

import cl.duoc.lukitas.dao.CamisetaDAO;
import cl.duoc.lukitas.dao.CamisetaDAOImpl;
import cl.duoc.lukitas.dao.PersistenciaException;
import cl.duoc.lukitas.dao.VentaDAO;
import cl.duoc.lukitas.dao.VentaDAOImpl;
import cl.duoc.lukitas.model.CamisetaLigaMayor;
import cl.duoc.lukitas.model.CamisetaLigaMenor;
import cl.duoc.lukitas.model.Camisetas;
import cl.duoc.lukitas.model.Compra;
import cl.duoc.lukitas.model.EquipoLocal;
import cl.duoc.lukitas.model.ItemCompra;
import cl.duoc.lukitas.model.Talla;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class TiendaRepository {

    private static TiendaRepository instancia;

    private final CamisetaDAO camisetaDAO;
    private final VentaDAO ventaDAO;
    private final Compra carrito = new Compra();
    private Camisetas camisetaParaEditar;

    private TiendaRepository() {
        camisetaDAO = new CamisetaDAOImpl();
        ventaDAO = new VentaDAOImpl();
    }

    public static TiendaRepository getInstance() {
        if (instancia == null) {
            instancia = new TiendaRepository();
        }
        return instancia;
    }

    public void probarConexion() throws PersistenciaException {
        camisetaDAO.obtenerTodos();
    }

    public List<Camisetas> listarCamisetas() throws PersistenciaException {
        return camisetaDAO.obtenerTodos();
    }

    public void guardarCamiseta(Camisetas camiseta, boolean esNueva) throws PersistenciaException, ReglaNegocioException {
        if (camiseta == null) {
            throw new ReglaNegocioException("No hay datos de camiseta para guardar.");
        }
        if (esNueva) {
            if (camisetaDAO.buscarPorCodigo(camiseta.getCodigo()) != null) {
                throw new ReglaNegocioException("Ya existe una camiseta con el código " + camiseta.getCodigo() + ".");
            }
            camisetaDAO.insertar(camiseta);
        } else {
            camisetaDAO.actualizar(camiseta);
            carrito.quitarItem(camiseta.getCodigo());
        }
    }

    public void eliminarCamiseta(String codigo) throws PersistenciaException, ReglaNegocioException {
        if (ventaDAO.tieneVentas(codigo)) {
            throw new ReglaNegocioException("No se puede eliminar " + codigo + ": tiene ventas registradas.");
        }
        camisetaDAO.eliminar(codigo);
        carrito.quitarItem(codigo);
    }

    public List<Camisetas> filtrarCamisetas(Integer idTipo, Talla talla, String equipo, boolean soloDisponibles)
            throws PersistenciaException {
        return camisetaDAO.filtrar(idTipo, talla, equipo, soloDisponibles);
    }

    public Map<String, Integer> calcularUnidadesPorTipo(List<Camisetas> camisetas) {
        Map<String, Integer> unidades = new LinkedHashMap<>();
        unidades.put(CamisetaLigaMenor.TIPO, 0);
        unidades.put(CamisetaLigaMayor.TIPO, 0);
        unidades.put(EquipoLocal.TIPO, 0);
        for (Camisetas c : camisetas) {
            unidades.merge(c.getTipo(), c.getStock(), Integer::sum);
        }
        return unidades;
    }

    public int calcularUnidadesTotales(List<Camisetas> camisetas) {
        int total = 0;
        for (Camisetas c : camisetas) {
            total += c.getStock();
        }
        return total;
    }

    public double calcularValorStock(List<Camisetas> camisetas) {
        double total = 0;
        for (Camisetas c : camisetas) {
            total += c.getPrecio() * c.getStock();
        }
        return total;
    }

    public Compra getCarrito() {
        return carrito;
    }

    public void agregarAlCarrito(Camisetas camiseta, int cantidad) throws ReglaNegocioException {
        if (camiseta == null) {
            throw new ReglaNegocioException("Seleccione una camiseta de la tabla.");
        }
        if (cantidad < 1) {
            throw new ReglaNegocioException("La cantidad debe ser al menos 1.");
        }
        validarStock(camiseta, carrito.cantidadEnCarrito(camiseta.getCodigo()) + cantidad);
        carrito.agregarItem(camiseta, cantidad);
    }

    public void quitarDelCarrito(String codigo) {
        carrito.quitarItem(codigo);
    }

    public void vaciarCarrito() {
        carrito.vaciar();
    }

    public int confirmarCompra() throws PersistenciaException, ReglaNegocioException {
        if (carrito.estaVacia()) {
            throw new ReglaNegocioException("El carrito está vacío.");
        }
        for (ItemCompra item : carrito.getItems()) {
            Camisetas actual = camisetaDAO.buscarPorCodigo(item.getCamiseta().getCodigo());
            if (actual == null) {
                throw new ReglaNegocioException("La camiseta " + item.getCamiseta().getCodigo() + " ya no existe.");
            }
            validarStock(actual, item.getCantidad());
        }
        int idVenta = ventaDAO.registrarVenta(carrito);
        carrito.vaciar();
        return idVenta;
    }

    private void validarStock(Camisetas camiseta, int cantidadTotal) throws ReglaNegocioException {
        if (!camiseta.puedeVenderse()) {
            throw new ReglaNegocioException("No se puede comprar " + camiseta.getCodigo()
                    + ": stock insuficiente (" + camiseta.getStock() + ").");
        }
        if (cantidadTotal > camiseta.getStock()) {
            throw new ReglaNegocioException("Solo quedan " + camiseta.getStock() + " unidades de "
                    + camiseta.getCodigo() + ".");
        }
    }

    public void setCamisetaParaEditar(Camisetas camiseta) {
        this.camisetaParaEditar = camiseta;
    }

    public Camisetas tomarCamisetaParaEditar() {
        Camisetas c = camisetaParaEditar;
        camisetaParaEditar = null;
        return c;
    }
}
