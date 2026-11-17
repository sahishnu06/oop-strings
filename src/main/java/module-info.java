module com.oopstrings.oopstrings {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.oopstrings.oopstrings to javafx.fxml;
    exports com.oopstrings.oopstrings;
}