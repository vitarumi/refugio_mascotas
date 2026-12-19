package cl.duoc.refugio.app;

import cl.duoc.refugio.controller.MascotaController;
import cl.duoc.refugio.dao.MascotaDaoImpl;
import cl.duoc.refugio.dao.MascotaRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/refugio/main-view.fxml"));

        // Conecta las 3 capas desde afuera: DAO -> Repository -> Controller
        loader.setControllerFactory(c ->
                new MascotaController(new MascotaRepository(new MascotaDaoImpl()))
        );

        Scene scene = new Scene(loader.load());

        stage.setTitle("Mascotas del Refugio");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
//para comentar ;)
// uno mas por si acaso