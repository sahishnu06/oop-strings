package com.oopstrings.gui;

import com.oopstrings.Application;
import javafx.fxml.FXML;

import java.io.IOException;

public class MainLoginController {
    @FXML
    private void loginAsStudent() throws IOException {
        Application.goToPage("views/student-login-view.fxml");
    }

    @FXML
    private void loginAsCareerAdvisor() throws IOException {
        Application.goToPage("views/career-advisor-login-view.fxml");
    }
}
