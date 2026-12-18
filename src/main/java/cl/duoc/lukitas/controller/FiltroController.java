package cl.duoc.lukitas.controller;

import cl.duoc.lukitas.Navegador;
import cl.duoc.lukitas.dao.PersistenciaException;
import cl.duoc.lukitas.model.CamisetaLigaMayor;
import cl.duoc.lukitas.model.CamisetaLigaMenor;
import cl.duoc.lukitas.model.Camisetas;
import cl.duoc.lukitas.model.EquipoLocal;
import cl.duoc.lukitas.model.Talla;
import cl.duoc.lukitas.repository.TiendaRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * Controlador de la pantalla 3: filtra las camisetas por tipo, talla, equipo y disponibilidad,
 * y muestra el total de modelos, unidades, valor del stock y unidades por tipo.
 */
public class FiltroController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final String TODOS = "Todos";
    private static final String TODAS = "Todas";

    @FXML private ComboBox<String> cbTipo;
    @FXML private ComboBox<String> cbTalla;
    @FXML private TextField txtEquipo;
    @FXML private CheckBox chkDisponibles;
    @FXML private TableView<Camisetas> tablaCamisetas;
    @FXML private TableColumn<Camisetas, String> colCodigo;
    @FXML private TableColumn<Camisetas, String> colTipo;
    @FXML private TableColumn<Camisetas, String> colEquipo;
    @FXML private TableColumn<Camisetas, String> colTalla;
    @FXML private TableColumn<Camisetas, String> colPrecio;
    @FXML private TableColumn<Camisetas, Integer> colStock;
    @FXML private TableColumn<Camisetas, String> colEstado;
    @FXML private Label lblModelos;
    @FXML private Label lblUnidades;
    @FXML private Label lblValor;
    @FXML private Label lblPorTipo;
    @FXML private Label lblMensaje;

    private final TiendaRepository repository = TiendaRepository.getInstance();

    @FXML
    public void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(
                TODOS, CamisetaLigaMenor.TIPO, CamisetaLigaMayor.TIPO, EquipoLocal.TIPO));
        List<String> tallas = new ArrayList<>();
        tallas.add(TODAS);
        for (Talla t : Talla.values()) {
            tallas.add(t.getEtiqueta());
        }
        cbTalla.setItems(FXCollections.observableArrayList(tallas));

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

        limpiarFiltros();
    }

    @FXML
    private void filtrar() {
        try {
            List<Camisetas> resultado = repository.filtrarCamisetas(
                    leerTipo(), leerTalla(), txtEquipo.getText(), chkDisponibles.isSelected());
            tablaCamisetas.setItems(FXCollections.observableArrayList(resultado));
            mostrarResumen(resultado);
            if (resultado.isEmpty()) {
                mostrarInfo("No hay camisetas que cumplan los filtros.");
            } else {
                mostrarExito("Se encontraron " + resultado.size() + " camisetas.");
            }
        } catch (PersistenciaException ex) {
            tablaCamisetas.setItems(FXCollections.observableArrayList());
            mostrarResumen(new ArrayList<>());
            mostrarError(ex.getMessage() + (ex.getCause() != null ? ": " + ex.getCause().getMessage() : ""));
        }
    }

    @FXML
    private void limpiarFiltros() {
        cbTipo.setValue(TODOS);
        cbTalla.setValue(TODAS);
        txtEquipo.clear();
        chkDisponibles.setSelected(false);
        filtrar();
    }

    private Integer leerTipo() {
        String tipo = cbTipo.getValue();
        if (CamisetaLigaMenor.TIPO.equals(tipo)) {
            return CamisetaLigaMenor.ID_TIPO;
        }
        if (CamisetaLigaMayor.TIPO.equals(tipo)) {
            return CamisetaLigaMayor.ID_TIPO;
        }
        if (EquipoLocal.TIPO.equals(tipo)) {
            return EquipoLocal.ID_TIPO;
        }
        return null;
    }

    private Talla leerTalla() {
        String etiqueta = cbTalla.getValue();
        for (Talla t : Talla.values()) {
            if (t.getEtiqueta().equals(etiqueta)) {
                return t;
            }
        }
        return null;
    }

    private void mostrarResumen(List<Camisetas> camisetas) {
        lblModelos.setText("Modelos: " + camisetas.size());
        lblUnidades.setText("Unidades en stock: " + repository.calcularUnidadesTotales(camisetas));
        lblValor.setText("Valor del stock: " + formatearPrecio(repository.calcularValorStock(camisetas)));
        StringBuilder texto = new StringBuilder("Unidades por tipo →");
        for (Map.Entry<String, Integer> entrada : repository.calcularUnidadesPorTipo(camisetas).entrySet()) {
            texto.append("  ").append(entrada.getKey()).append(": ").append(entrada.getValue());
        }
        lblPorTipo.setText(texto.toString());
    }

    @FXML
    private void irStock() {
        Navegador.ir(Navegador.STOCK, "Tienda Lukitas - Stock");
    }

    @FXML
    private void irAgregar() {
        Navegador.ir(Navegador.AGREGAR, "Tienda Lukitas - Agregar camiseta");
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
