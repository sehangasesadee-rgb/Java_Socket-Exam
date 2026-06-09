package lk.ijse.java_socket;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        FXMLLoader serverLoader =
                new FXMLLoader(HelloApplication.class.getResource("server.fxml"));

        Stage serverStage = new Stage();
        serverStage.setTitle("Server");
        serverStage.setScene(new Scene(serverLoader.load()));
        serverStage.show();


        for (int i = 1; i <= 2; i++) {

            FXMLLoader clientLoader =
                    new FXMLLoader(HelloApplication.class.getResource("client.fxml"));

            Stage clientStage = new Stage();
            clientStage.setTitle("Client Window " + i);
            clientStage.setScene(new Scene(clientLoader.load()));
            clientStage.show();
        }
    }

    public static void main(String[] args) {
        launch();
    }
}