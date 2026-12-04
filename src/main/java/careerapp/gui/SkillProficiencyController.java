package careerapp.gui;

import careerapp.Application;
import careerapp.model.Skill;
import javafx.collections.FXCollections;
import javafx.collections.MapChangeListener;
import javafx.collections.ObservableMap;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class SkillProficiencyController {
    @FXML private ComboBox<Skill> skillInput;
    @FXML private VBox skillsList;

    @FXML private Label infoLabel;

    private final ObservableMap<Skill, AtomicInteger> skillProficiencies = FXCollections.observableMap(new TreeMap<>(Comparator.comparing(Skill::hashCode)));

    @FXML
    private void initialize() {
        skillInput.setItems(FXCollections.observableArrayList(Application.dataStore.skills().findAll()));
        skillInput.setValue(skillInput.getItems().getFirst());

        skillProficiencies.addListener((MapChangeListener.Change<? extends Skill, ? extends AtomicInteger> change) -> {
            SortedSet<Skill> addedSkills = new TreeSet<>(Comparator.comparing(Skill::hashCode));
            addedSkills.addAll(change.getMap().keySet());
            addedSkills.add(change.getKey());
            int index = addedSkills.stream().toList().indexOf(change.getKey());

            BorderPane skillEntry;
            if (change.wasAdded() && !change.wasRemoved()) {
                skillEntry = buildSkillEntry(change.getKey(), change.getValueAdded());
                skillsList.getChildren().add(index, skillEntry);
            } else if (change.wasRemoved() && !change.wasAdded()) {
                skillsList.getChildren().remove(index);
                return;
            } else {
                skillEntry = (BorderPane) skillsList.getChildren().get(index);
            }

            HBox vbox = (HBox) skillEntry.getLeft();
            int buttonIndex = change.getValueAdded() == null ? change.getValueAdded().get() : 1;
            ToggleButton toggleButton = (ToggleButton) vbox.getChildren().get(buttonIndex - 1);
            toggleButton.setSelected(true);
        });
    }

    @FXML
    private void saveSkills() {
        infoLabel.setText("Skills saved successfully.");
        infoLabel.getStyleClass().add("success");
        infoLabel.setVisible(true);
    }

    @FXML
    private void addSkill() {
        if (skillProficiencies.containsKey(skillInput.getValue())) {
            return;
        }
        skillProficiencies.put(skillInput.getValue(), new AtomicInteger(1));
    }

    private BorderPane buildSkillEntry(Skill skill, AtomicInteger proficiency) {
        ToggleGroup group = new ToggleGroup();
        group.selectedToggleProperty().addListener((_, oldValue, newValue) -> {
            if (newValue == null) {
                oldValue.setSelected(true);
                return;
            }
            proficiency.set((Integer) newValue.getUserData());
        });

        BorderPane borderPane = new BorderPane();

        HBox buttons = new HBox();
        buttons.setSpacing(10);
        buttons.setAlignment(Pos.CENTER_LEFT);
        for (int i = Skill.MIN_LEVEL; i <= Skill.MAX_LEVEL; i++) {
            ToggleButton button = new ToggleButton(Integer.toString(i));
            button.setToggleGroup(group);
            button.setUserData(i);
            buttons.getChildren().add(button);
        }
        buttons.getChildren().add(new Label(skill.toString()));
        borderPane.setLeft(buttons);

        Button removeButton = new Button("Remove");
        removeButton.setOnAction(_ -> skillProficiencies.remove(skill));
        borderPane.setRight(removeButton);

        return borderPane;
    }
}
