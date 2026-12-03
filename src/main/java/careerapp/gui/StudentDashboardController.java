package careerapp.gui;

import javafx.fxml.FXML;
import javafx.scene.control.ToggleButton;

import java.io.IOException;

public class StudentDashboardController extends BaseDashboardController {
    @FXML private ToggleButton studentProfileMenu;
    @FXML private ToggleButton skillProficiencyMenu;
    @FXML private ToggleButton browseCareersMenu;
    @FXML private ToggleButton recommendationsMenu;
    @FXML private ToggleButton browseLearningResourcesMenu;
    @FXML private ToggleButton shortlistMenu;
    @FXML private ToggleButton studentAccountMenu;

    @FXML
    protected void initialize() throws IOException {
        super.initialize();

        menuGroup.selectToggle(studentProfileMenu);
    }
}
