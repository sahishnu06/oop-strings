package com.oopstrings.gui;

import com.oopstrings.Application;
import javafx.fxml.FXML;

import java.io.IOException;

public class StudentDashboardController {
    @FXML
    private void goToPreviousMenu() throws IOException {
        Application.goToPage("views/student-login-view.fxml");
    }

    @FXML
    private void createProfile() throws IOException {
        Application.goToPage("views/student-profile-view.fxml");
    }
}
