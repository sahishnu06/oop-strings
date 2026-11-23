package com.oopstrings;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.IOException;

public class LoginController {
    @FXML
    private TextField usernameInput;
    @FXML
    private TextField emailInput;
    @FXML
    private TextField passwordInput;
    @FXML
    private Label errorLabel;

    @FXML
    private void loginAsStudent() {

    };

    @FXML
    private void registerAsStudent() {

    };

    @FXML
    private void loginAsCareerAdvisor() {

    };

    @FXML
    private void registerAsCareerAdvisor() {

    };

    @FXML
    private void goToPreviousMenu() {
        try {
            Application.goToPage("main-login-view.fxml");
        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Failed - Could not find main login page");
        }
    }
}
