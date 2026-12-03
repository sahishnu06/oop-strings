package careerapp.gui;

import javafx.fxml.FXML;
import javafx.scene.control.ToggleButton;

import java.io.IOException;

public class CareerAdvisorDashboardController extends BaseDashboardController {
    @FXML private ToggleButton manageCareersMenu;
    @FXML private ToggleButton manageLearningResourcesMenu;
    @FXML private ToggleButton viewStudentRecommendationsMenu;
    @FXML private ToggleButton careerAdvisorAccountMenu;

    @FXML
    protected void initialize() throws IOException {
        super.initialize();

        menuGroup.selectToggle(manageCareersMenu);
    }
}
