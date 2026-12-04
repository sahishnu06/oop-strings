package careerapp;

import careerapp.dao.DataStore;
import careerapp.db.DatabaseManager;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Application extends javafx.application.Application {
    public static final int SCENE_WIDTH = 800;
    public static final int SCENE_HEIGHT = 600;

    public static final DataStore dataStore = new DataStore(new DatabaseManager());

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxml = new FXMLLoader(getClass().getResource("/views/register-account-view.fxml"));

        Scene scene = new Scene(fxml.load(), SCENE_WIDTH, SCENE_HEIGHT);
        scene.getRoot().requestFocus();

        stage.setTitle("AI-Assisted Career and Skills Recommendation System");
        stage.setScene(scene);
        stage.show();

        primaryStage = stage;
    }

    public static void goToPage(String url) throws IOException {
        FXMLLoader fxml = new FXMLLoader(Application.class.getResource(url));
        Scene scene = new Scene(fxml.load(), SCENE_WIDTH, SCENE_HEIGHT);
        scene.getRoot().requestFocus();
        primaryStage.setScene(scene);
    }
}
