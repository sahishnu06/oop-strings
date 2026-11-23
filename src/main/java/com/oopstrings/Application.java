package com.oopstrings;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class Application extends javafx.application.Application {
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Application.class.getResource("main-login-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 400, 300);
        scene.getRoot().requestFocus();

        stage.setTitle("Career and Skills Recommendation System");
        stage.setScene(scene);
        stage.show();

        primaryStage = stage;
    }

    public static void goToPage(String url) throws IOException {
        Scene scene = primaryStage.getScene();

        URL newRootFXML = Application.class.getResource(url);
        if (newRootFXML == null) {
            throw new IOException("FXML file not found");
        }

        Parent newRoot = FXMLLoader.load(newRootFXML);
        scene.setRoot(newRoot);

        newRoot.requestFocus();
    }
}
