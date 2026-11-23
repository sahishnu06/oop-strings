package com.oopstrings;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.io.IOException;
import java.net.URL;

public class MainLoginController {
    @FXML
    private Label errorLabel;

    @FXML
    private void loginAsStudent() {
        try {
            Application.goToPage("student-login-view.fxml");
        } catch (IOException e) {
            errorLabel.setText("Login Failed - Could not find Student login page");
        }
    }

    @FXML
    private void loginAsCareerAdvisor() {
        try {
            Application.goToPage("career-advisor-login-view.fxml");
        } catch (IOException e) {
            errorLabel.setText("Login Failed - Could not find Career Advisor login page");
        }
    }
}
