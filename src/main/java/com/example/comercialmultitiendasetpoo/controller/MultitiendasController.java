package com.example.comercialmultitiendasetpoo.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MultitiendasController {
    @FXML
    private Label welcomeText;

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
}
