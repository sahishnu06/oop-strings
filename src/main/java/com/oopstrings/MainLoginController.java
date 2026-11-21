package com.oopstrings;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MainLoginController {
    @FXML
    private Label welcomeText;

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
}
