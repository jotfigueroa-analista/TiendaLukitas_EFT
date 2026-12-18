package cl.duoc.lukitas;

import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        Navegador.setStage(stage);
        Navegador.ir(Navegador.STOCK, "Tienda Lukitas - Stock");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
