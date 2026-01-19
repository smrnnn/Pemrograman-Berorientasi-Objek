package projectlanjutan;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application { // turunan dari application

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/projectlanjutan/MainView.fxml") // sambungin resource atau fxml 
        );

        Scene scene = new Scene(loader.load(), 650, 750); // lebar tinggi dari jendela 
        stage.setTitle("Aplikasi Pemesanan Menu"); // judul pada jendela 
        stage.setScene(scene); // masukin scene ke stage
        stage.show(); // tampilin jendelanya
    }

    public static void main(String[] args) {
        launch(args); 
    }
}
