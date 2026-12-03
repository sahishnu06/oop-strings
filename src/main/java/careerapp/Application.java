package careerapp;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Application extends javafx.application.Application {
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxml = new FXMLLoader(Application.class.getResource("/views/register-account-view.fxml"));

        Scene scene = new Scene(fxml.load(), 800, 600);
        scene.getRoot().requestFocus();

        stage.setTitle("AI-Assisted Career and Skills Recommendation System");
        stage.setScene(scene);
        stage.show();

        primaryStage = stage;
    }

    public static void goToPage(String url) throws IOException {
        FXMLLoader fxml = new FXMLLoader(Application.class.getResource(url));

        double width = primaryStage.getScene().getWidth();
        double height = primaryStage.getScene().getHeight();
        Scene scene = new Scene(fxml.load(), width, height);

        scene.getRoot().requestFocus();

        primaryStage.setScene(scene);

    }
}
