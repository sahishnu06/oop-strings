package careerapp.gui;

import careerapp.Application;
import careerapp.model.CareerProfile;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.util.List;
import java.util.stream.Collectors;

public class StudentProfileController implements DashboardMenu {
    @FXML private TextField yearOfStudyInput;
    @FXML private TextField courseInput;

    @FXML private ListInput<String> interestsInput;
    @FXML private ListInput<String> qualificationsInput;
    @FXML private ListInput<CareerProfile> careersInput;

    @FXML private Label infoLabel;

    private BaseDashboardController dashboardController;

    @FXML
    private void initialize() {
        List<CareerProfile> careers = Application.dataStore.careers().findAll();

        interestsInput.setChoices(careers
                .stream()
                .flatMap(career -> career.getRelatedInterests().stream())
                .distinct()
                .collect(Collectors.toCollection(FXCollections::observableArrayList))
        );
        qualificationsInput.setChoices(careers
                .stream()
                .flatMap(career -> career.getRequiredQualifications().stream())
                .collect(Collectors.toCollection(FXCollections::observableArrayList))
        );
        careersInput.setChoices(FXCollections.observableArrayList(careers));

    }

    @FXML
    private void saveChanges() {
        infoLabel.setText("Changes saved successfully.");
        infoLabel.getStyleClass().add("success");
        infoLabel.setVisible(true);
    }

    @FXML
    private void goToSkillProficiencyMenu() {
        dashboardController.goToMenu(1);
    }

    @Override
    public void setDashboardController(BaseDashboardController controller) {
        dashboardController = controller;
    }
}
