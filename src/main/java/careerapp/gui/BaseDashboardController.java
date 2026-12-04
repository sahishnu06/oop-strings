package careerapp.gui;

import careerapp.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

import java.io.IOException;
import java.util.*;

public abstract class BaseDashboardController {
    @FXML private HBox root;
    @FXML protected ToggleGroup menuGroup;

    private final SequencedMap<Toggle, Node> menus = new LinkedHashMap<>();

    protected void initialize() throws IOException {
        menuGroup.selectedToggleProperty().addListener((_, oldValue, newValue) -> {
            if (newValue == null) {
                oldValue.setSelected(true);
                return;
            }

            Node newMenu = menus.get(newValue);
            if (newMenu != null) {
                HBox.setHgrow(newMenu, Priority.ALWAYS);
                root.getChildren().set(1, newMenu);
            }
        });
    }

    public void goToMenu(int index) {
        Toggle toggle = (Toggle) menus.keySet().toArray()[index];
        toggle.setSelected(true);
    }

    protected void addMenu(Toggle toggle, String fxmlPath) throws IOException {
        FXMLLoader fxml = new FXMLLoader(getClass().getResource(fxmlPath));
        addMenu(toggle, fxml.<Node>load());

        if (fxml.getController() instanceof DashboardMenu menu) {
            menu.setDashboardController(this);
        }
    }

    protected void addMenu(Toggle toggle, Node menu) {
        menus.put(toggle, menu);
    }

    @FXML
    private void logout() throws IOException {
        Application.goToPage("/views/login-view.fxml");
    }
}
