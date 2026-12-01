module com.oopstrings {
    requires javafx.controls;
    requires javafx.fxml;


    exports com.oopstrings;
    opens com.oopstrings to javafx.fxml;
    exports com.oopstrings.gui;
    opens com.oopstrings.gui to javafx.fxml;
}