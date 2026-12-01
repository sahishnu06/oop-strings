package com.oopstrings;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.io.IOException;

public class MainLoginController {
    @FXML
    private void loginAsStudent() throws IOException {
        Application.goToPage("student-login-view.fxml");
    }

    @FXML
    private void loginAsCareerAdvisor() throws IOException {
        Application.goToPage("career-advisor-login-view.fxml");
    }
}
