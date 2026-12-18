package cl.duoc.lukitas.controller;

import cl.duoc.lukitas.Navegador;
import cl.duoc.lukitas.dao.PersistenciaException;
import cl.duoc.lukitas.model.CamisetaLigaMayor;
import cl.duoc.lukitas.model.CamisetaLigaMenor;
import cl.duoc.lukitas.model.Camisetas;
import cl.duoc.lukitas.model.EquipoLocal;
import cl.duoc.lukitas.model.Talla;
import cl.duoc.lukitas.repository.ReglaNegocioException;
import cl.duoc.lukitas.repository.TiendaRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

/**
 * Controlador de la pantalla 2: formulario para registrar una camiseta nueva o editar una existente,
 * habilitando la seccion propia de cada tipo y ofreciendo solo las tallas validas del tipo.
 */
public class AgregarController {

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtEquipo;
    @FXML private ComboBox<Talla> cbTalla;
    @FXML private TextField txtPrecio;
    @FXML private Spinner<Integer> spStock;
    @FXML private GridPane gridLigaMenor;
    @FXML private TextField txtCategoria;
    @FXML private GridPane gridLigaMayor;
    @FXML private TextField txtTemporada;
    @FXML private GridPane gridEquipoLocal;
    @FXML private CheckBox chkVisita;
    @FXML private Label lblDescuentoInfo;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;
    @FXML private Label lblMensaje;

    private final TiendaRepository repository = TiendaRepository.getInstance();
    private Camisetas enEdicion;

    @FXML
    public void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(
                CamisetaLigaMenor.TIPO, CamisetaLigaMayor.TIPO, EquipoLocal.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarSegunTipo(nuevo));
        spStock.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, Camisetas.STOCK_MAXIMO, 0));
        limpiarFormulario();

        Camisetas paraEditar = repository.tomarCamisetaParaEditar();
        if (paraEditar != null) {
            cargarEnFormulario(paraEditar);
        }
    }

    private void actualizarSegunTipo(String tipo) {
        gridLigaMenor.setDisable(!CamisetaLigaMenor.TIPO.equals(tipo));
        gridLigaMayor.setDisable(!CamisetaLigaMayor.TIPO.equals(tipo));
        gridEquipoLocal.setDisable(!EquipoLocal.TIPO.equals(tipo));

        Talla anterior = cbTalla.getValue();
        Talla[] tallas;
        if (CamisetaLigaMenor.TIPO.equals(tipo)) {
            tallas = Talla.rango(CamisetaLigaMenor.TALLA_MINIMA, CamisetaLigaMenor.TALLA_MAXIMA);
            lblDescuentoInfo.setText("Liga Menor (tallas XS a XL): 30% de descuento al comprar más de 3 de la misma talla.");
        } else if (CamisetaLigaMayor.TIPO.equals(tipo)) {
            tallas = Talla.rango(CamisetaLigaMayor.TALLA_MINIMA, CamisetaLigaMayor.TALLA_MAXIMA);
            lblDescuentoInfo.setText("Liga Mayor (tallas S a XXL): 10% de descuento al comprar 2 o más de tallas distintas.");
        } else if (EquipoLocal.TIPO.equals(tipo)) {
            tallas = Talla.rango(EquipoLocal.TALLA_MINIMA, EquipoLocal.TALLA_MAXIMA);
            lblDescuentoInfo.setText("Equipo Local (Talla 16 a XXL): 10% de descuento base en todas las compras.");
        } else {
            tallas = new Talla[0];
            lblDescuentoInfo.setText("Seleccione un tipo de camiseta. Si una compra mezcla tipos, no hay descuento.");
        }
        cbTalla.setItems(FXCollections.observableArrayList(tallas));
        if (anterior != null && cbTalla.getItems().contains(anterior)) {
            cbTalla.setValue(anterior);
        }
    }

    private void cargarEnFormulario(Camisetas c) {
        enEdicion = c;
        cbTipo.setValue(c.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(c.getCodigo());
        txtCodigo.setDisable(true);
        txtEquipo.setText(c.getEquipo());
        cbTalla.setValue(c.getTalla());
        txtPrecio.setText(String.valueOf((long) c.getPrecio()));
        spStock.getValueFactory().setValue(c.getStock());
        if (c instanceof CamisetaLigaMenor menor) {
            txtCategoria.setText(menor.getCategoria());
        } else if (c instanceof CamisetaLigaMayor mayor) {
            txtTemporada.setText(String.valueOf(mayor.getTemporada()));
        } else if (c instanceof EquipoLocal local) {
            chkVisita.setSelected(local.isEsVisita());
        }
        lblTitulo.setText("Tienda Lukitas — Editar camiseta " + c.getCodigo());
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        mostrarInfo("Editando la camiseta " + c.getCodigo() + ".");
    }

    @FXML
    private void registrar() {
        try {
            Camisetas camiseta = crearDesdeFormulario();
            boolean esNueva = enEdicion == null;
            repository.guardarCamiseta(camiseta, esNueva);
            limpiarFormulario();
            mostrarExito(esNueva ? "Camiseta " + camiseta.getCodigo() + " registrada."
                    : "Cambios guardados en " + camiseta.getCodigo() + ".");
        } catch (IllegalArgumentException | ReglaNegocioException | PersistenciaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private Camisetas crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Seleccione el tipo de camiseta.");
        }
        String codigo = txtCodigo.getText();
        String equipo = txtEquipo.getText();
        Talla talla = cbTalla.getValue();
        if (talla == null) {
            throw new IllegalArgumentException("Seleccione la talla.");
        }
        double precio = leerEntero(txtPrecio.getText(), "precio");
        int stock = leerEntero(spStock.getEditor().getText(), "stock");
        switch (tipo) {
            case CamisetaLigaMenor.TIPO:
                return new CamisetaLigaMenor(codigo, equipo, talla, precio, stock, txtCategoria.getText());
            case CamisetaLigaMayor.TIPO:
                return new CamisetaLigaMayor(codigo, equipo, talla, precio, stock,
                        leerEntero(txtTemporada.getText(), "temporada"));
            default:
                return new EquipoLocal(codigo, equipo, talla, precio, stock, chkVisita.isSelected());
        }
    }

    private int leerEntero(String texto, String campo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }
        try {
            return Integer.parseInt(texto.trim().replace(".", ""));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El campo " + campo + " debe ser un número entero.");
        }
    }

    @FXML
    private void cancelarEdicion() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void limpiar() {
        limpiarFormulario();
        lblMensaje.setText("");
        lblMensaje.setStyle("");
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.setDisable(false);
        txtCodigo.clear();
        txtEquipo.clear();
        cbTalla.setValue(null);
        txtPrecio.clear();
        spStock.getValueFactory().setValue(0);
        txtCategoria.clear();
        txtTemporada.clear();
        chkVisita.setSelected(false);
        lblTitulo.setText("Tienda Lukitas — Agregar camiseta");
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarSegunTipo(null);
    }

    @FXML
    private void irStock() {
        Navegador.ir(Navegador.STOCK, "Tienda Lukitas - Stock");
    }

    @FXML
    private void irFiltro() {
        Navegador.ir(Navegador.FILTRO, "Tienda Lukitas - Filtrar");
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
