package cl.duoc.lukitas.controller;

import cl.duoc.lukitas.Navegador;
import cl.duoc.lukitas.dao.PersistenciaException;
import cl.duoc.lukitas.model.Camisetas;
import cl.duoc.lukitas.model.Compra;
import cl.duoc.lukitas.model.ItemCompra;
import cl.duoc.lukitas.repository.ReglaNegocioException;
import cl.duoc.lukitas.repository.TiendaRepository;
import java.util.Locale;
import java.util.Optional;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;

/**
 * Controlador de la pantalla 1: muestra las camisetas en stock, permite editarlas o eliminarlas
 * y maneja el carrito de compra con el calculo del descuento.
 */
public class StockController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private TableView<Camisetas> tablaCamisetas;
    @FXML private TableColumn<Camisetas, String> colCodigo;
    @FXML private TableColumn<Camisetas, String> colTipo;
    @FXML private TableColumn<Camisetas, String> colEquipo;
    @FXML private TableColumn<Camisetas, String> colTalla;
    @FXML private TableColumn<Camisetas, String> colPrecio;
    @FXML private TableColumn<Camisetas, Integer> colStock;
    @FXML private TableColumn<Camisetas, String> colEstado;

    @FXML private Spinner<Integer> spCantidad;
    @FXML private TableView<ItemCompra> tablaCarrito;
    @FXML private TableColumn<ItemCompra, String> colCarCodigo;
    @FXML private TableColumn<ItemCompra, String> colCarTipo;
    @FXML private TableColumn<ItemCompra, String> colCarEquipo;
    @FXML private TableColumn<ItemCompra, String> colCarTalla;
    @FXML private TableColumn<ItemCompra, Integer> colCarCantidad;
    @FXML private TableColumn<ItemCompra, String> colCarSubtotal;

    @FXML private Label lblSubtotal;
    @FXML private Label lblDescuento;
    @FXML private Label lblTotal;
    @FXML private Label lblAvisoMezcla;
    @FXML private Label lblMensaje;

    private final TiendaRepository repository = TiendaRepository.getInstance();

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colEquipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEquipo()));
        colTalla.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTalla().toString()));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(formatearPrecio(c.getValue().getPrecio())));
        colStock.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getStock()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().puedeVenderse() ? "Disponible" : "Sin stock"));
        tablaCamisetas.setRowFactory(t -> new TableRow<>() {
            @Override
            protected void updateItem(Camisetas item, boolean empty) {
                super.updateItem(item, empty);
                setStyle(!empty && item != null && !item.puedeVenderse() ? "-fx-background-color: #fadbd8;" : "");
            }
        });

        colCarCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCamiseta().getCodigo()));
        colCarTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCamiseta().getTipo()));
        colCarEquipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCamiseta().getEquipo()));
        colCarTalla.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCamiseta().getTalla().toString()));
        colCarCantidad.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCantidad()));
        colCarSubtotal.setCellValueFactory(c -> new SimpleStringProperty(formatearPrecio(c.getValue().getSubtotal())));

        spCantidad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 99, 1));

        cargarTabla();
        actualizarCarrito();
    }

    private void cargarTabla() {
        try {
            tablaCamisetas.setItems(FXCollections.observableArrayList(repository.listarCamisetas()));
            mostrarInfo("Conectado a la base de datos.");
        } catch (PersistenciaException ex) {
            tablaCamisetas.setItems(FXCollections.observableArrayList());
            mostrarError(ex.getMessage() + detalle(ex));
        }
    }

    private void actualizarCarrito() {
        Compra carrito = repository.getCarrito();
        tablaCarrito.setItems(FXCollections.observableArrayList(carrito.getItems()));
        lblSubtotal.setText("Subtotal: " + formatearPrecio(carrito.calcularSubtotal()));
        lblDescuento.setText(String.format(LOCALE_CL, "Descuento (%.0f%%): %s",
                carrito.calcularPorcentajeDescuento() * 100, formatearPrecio(carrito.calcularDescuento())));
        lblTotal.setText("Total: " + formatearPrecio(carrito.calcularTotal()));
        lblAvisoMezcla.setText(carrito.esMezclada() ? "Compra mezclada: sin descuento." : "");
    }

    @FXML
    private void recargar() {
        cargarTabla();
    }

    @FXML
    private void editar() {
        Camisetas seleccionada = tablaCamisetas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una camiseta para editar.");
            return;
        }
        repository.setCamisetaParaEditar(seleccionada);
        Navegador.ir(Navegador.AGREGAR, "Tienda Lukitas - Editar camiseta");
    }

    @FXML
    private void eliminar() {
        Camisetas seleccionada = tablaCamisetas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una camiseta para eliminar.");
            return;
        }
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar la camiseta " + seleccionada + "?", ButtonType.YES, ButtonType.NO);
        alerta.setHeaderText(null);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.YES) {
            return;
        }
        try {
            repository.eliminarCamiseta(seleccionada.getCodigo());
            cargarTabla();
            actualizarCarrito();
            mostrarExito("Camiseta " + seleccionada.getCodigo() + " eliminada.");
        } catch (ReglaNegocioException | PersistenciaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    @FXML
    private void agregarAlCarrito() {
        try {
            Camisetas seleccionada = tablaCamisetas.getSelectionModel().getSelectedItem();
            repository.agregarAlCarrito(seleccionada, leerCantidad());
            actualizarCarrito();
            mostrarExito("Agregado al carrito: " + seleccionada + ".");
        } catch (ReglaNegocioException | IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    @FXML
    private void quitarDelCarrito() {
        ItemCompra item = tablaCarrito.getSelectionModel().getSelectedItem();
        if (item == null) {
            mostrarError("Seleccione un producto del carrito para quitar.");
            return;
        }
        repository.quitarDelCarrito(item.getCamiseta().getCodigo());
        actualizarCarrito();
        mostrarInfo("Producto quitado del carrito.");
    }

    @FXML
    private void vaciarCarrito() {
        repository.vaciarCarrito();
        actualizarCarrito();
        mostrarInfo("Carrito vacío.");
    }

    @FXML
    private void confirmarCompra() {
        double total = repository.getCarrito().calcularTotal();
        try {
            int idVenta = repository.confirmarCompra();
            cargarTabla();
            actualizarCarrito();
            mostrarExito("Compra N.º " + idVenta + " registrada. Total: " + formatearPrecio(total));
        } catch (ReglaNegocioException | PersistenciaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    @FXML
    private void irAgregar() {
        Navegador.ir(Navegador.AGREGAR, "Tienda Lukitas - Agregar camiseta");
    }

    @FXML
    private void irFiltro() {
        Navegador.ir(Navegador.FILTRO, "Tienda Lukitas - Filtrar");
    }

    private int leerCantidad() {
        String texto = spCantidad.getEditor().getText().trim();
        try {
            int cantidad = Integer.parseInt(texto);
            spCantidad.getValueFactory().setValue(cantidad);
            return cantidad;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("La cantidad debe ser un número entero.");
        }
    }

    private String detalle(Exception ex) {
        return ex.getCause() != null ? ": " + ex.getCause().getMessage() : "";
    }

    private String formatearPrecio(double valor) {
        return String.format(LOCALE_CL, "$%,.0f", valor);
    }

    private void mostrarExito(String mensaje) {
        pintarMensaje(mensaje, "#d4efdf", "#1e8449");
    }

    private void mostrarInfo(String mensaje) {
        pintarMensaje(mensaje, "#d6eaf8", "#1a5276");
    }

    private void mostrarError(String mensaje) {
        pintarMensaje(mensaje, "#fadbd8", "#922b21");
    }

    private void pintarMensaje(String mensaje, String fondo, String texto) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle("-fx-background-color: " + fondo + "; -fx-text-fill: " + texto + "; -fx-padding: 6;");
    }
}
