module careerapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    exports careerapp.gui;
    opens careerapp.gui to javafx.fxml;
    exports careerapp;
    opens careerapp to javafx.fxml;

    exports careerapp.dao;
    exports careerapp.db;
    exports careerapp.model;
}