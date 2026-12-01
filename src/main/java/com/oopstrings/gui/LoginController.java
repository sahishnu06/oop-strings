package com.oopstrings.gui;

import com.oopstrings.Application;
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
    private void loginAsStudent() throws IOException {
        Application.goToPage("views/student-dashboard-view.fxml");
    }

    @FXML
    private void registerAsStudent() throws IOException {
        Application.goToPage("views/student-dashboard-view.fxml");
    }

    @FXML
    private void loginAsCareerAdvisor() {

    }

    @FXML
    private void registerAsCareerAdvisor() {

    }

    @FXML
    private void goToPreviousMenu() throws IOException {
        Application.goToPage("views/main-login-view.fxml");
    }
}
