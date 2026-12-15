package cl.duoc.refugio.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/refugio/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 900, 560);

        stage.setTitle("Refugio de Mascotas - Gestión EA3");
        stage.setMinWidth(820);
        stage.setMinHeight(500);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
