package com.oopstrings;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.io.IOException;

public class MainLoginController {
    @FXML
    private Label errorLabel;

    @FXML
    private void loginAsStudent() {
        try {
            Application.goToPage("student-login-view.fxml");
        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Login Failed - Could not find Student login page");
        }
    }

    @FXML
    private void loginAsCareerAdvisor() {
        try {
            Application.goToPage("career-advisor-login-view.fxml");
        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Login Failed - Could not find Career Advisor login page");
        }
    }
}
