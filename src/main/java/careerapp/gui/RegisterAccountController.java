package careerapp.gui;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;

public class RegisterAccountController {
    @FXML private ToggleGroup roleGroup;
    @FXML private ToggleButton studentRole;
    @FXML private ToggleButton careerAdvisorRole;

    @FXML private TextField nameInput;
    @FXML private TextField emailInput;
    @FXML private TextField passwordInput;
    @FXML private TextField confirmPasswordInput;

    @FXML
    private void initialize() {
        roleGroup.selectToggle(studentRole);
        roleGroup.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null) {
                oldValue.setSelected(true);
            }
        });
    }

    @FXML
    private void registerAccount() {

    }

    @FXML
    private void goToLoginMenu() {

    }
}
