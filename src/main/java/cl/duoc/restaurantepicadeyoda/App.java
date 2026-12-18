package cl.duoc.restaurantepicadeyoda;

import cl.duoc.restaurantepicadeyoda.controller.MainController;
import cl.duoc.restaurantepicadeyoda.dao.MenuMySQLDAO;
import cl.duoc.restaurantepicadeyoda.dao.MenuRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("main-view.fxml"));
        Scene scene = new Scene(loader.load());

        MainController controller = loader.getController();
        controller.setRepository(new MenuRepository(new MenuMySQLDAO()));

        stage.setTitle("Restaurante Pica de Yoda");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
