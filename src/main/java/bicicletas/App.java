package bicicletas;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/bicicletas/view/main.fxml"));
        Scene scene = new Scene(loader.load(), 1100, 650);
        scene.getStylesheets().add(App.class.getResource("/bicicletas/view/styles.css").toExternalForm());

        stage.setTitle("Inventario de Bicicletas · DSY1102");
        stage.setMinWidth(920);
        stage.setMinHeight(560);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
