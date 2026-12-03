package careerapp.gui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;

import java.io.IOException;

public class LoginController {
    @FXML private BorderPane root;

    @FXML private TextField emailInput;
    @FXML private PasswordField passwordInput;

    @FXML
    private void login() {

    }

    @FXML
    private void goToRegisterAccountMenu() throws IOException {
        FXMLLoader fxml = new FXMLLoader(getClass().getResource("/views/register-account-view.fxml"));
        Parent newRoot =  fxml.load();
        root.getScene().setRoot(newRoot);
        newRoot.requestFocus();
    }
}
