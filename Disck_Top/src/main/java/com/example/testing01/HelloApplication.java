package com.example.testing01;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws Exception { //forme glb
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/example/testing01/hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("I-TRANSPORT EHEI Oujda");   // Titre de la fenêtre
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}