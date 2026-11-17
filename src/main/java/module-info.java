module com.oopstrings {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.oopstrings to javafx.fxml;
    exports com.oopstrings;
}