package careerapp.gui;

import javafx.fxml.FXML;
import javafx.scene.control.ToggleButton;

import java.io.IOException;

public class CareerAdvisorDashboardController extends BaseDashboardController {
    @FXML private ToggleButton manageCareersMenu;
    @FXML private ToggleButton manageLearningResourcesMenu;
    @FXML private ToggleButton viewStudentRecommendationsMenu;
    @FXML private ToggleButton accountDetailsMenu;

    @FXML
    protected void initialize() throws IOException {
        super.initialize();

        addMenu(accountDetailsMenu, "/views/account-details-view.fxml");

        menuGroup.selectToggle(manageCareersMenu);
    }
}
