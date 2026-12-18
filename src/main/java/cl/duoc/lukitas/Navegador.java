package cl.duoc.lukitas;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;


public final class Navegador {

    public static final String STOCK = "stock-view.fxml";
    public static final String AGREGAR = "agregar-view.fxml";
    public static final String FILTRO = "filtro-view.fxml";

    private static final double ANCHO = 1100;
    private static final double ALTO = 620;
    private static Stage stage;

    private Navegador() {
    }

    public static void setStage(Stage principal) {
        stage = principal;
    }

    public static void ir(String fxml, String titulo) {
        try {
            FXMLLoader loader = new FXMLLoader(Navegador.class.getResource("/cl/duoc/lukitas/view/" + fxml));
            Parent raiz = loader.load();
            stage.setScene(new Scene(raiz, ANCHO, ALTO));
            stage.setTitle(titulo);
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo cargar la vista " + fxml, ex);
        }
    }
}
