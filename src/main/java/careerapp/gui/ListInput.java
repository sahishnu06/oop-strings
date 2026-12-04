package careerapp.gui;

import javafx.collections.ObservableList;
import javafx.geometry.Orientation;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

public class ListInput<T> extends HBox {
    private final ListView<T> listView = new ListView<>();
    private final ComboBox<T> comboBox =  new ComboBox<>();
    private final Button addButton  = new Button("Add");
    private final Button removeButton  = new Button("Remove");

    public ListInput() {
        super();
        getChildren().addAll(listView, comboBox, addButton, removeButton);

        listView.setMaxHeight(40);
        listView.setOrientation(Orientation.HORIZONTAL);
        HBox.setHgrow(listView, Priority.ALWAYS);

        comboBox.valueProperty().addListener((_, _, newValue) -> updateButtons(newValue));

        addButton.setOnAction(_ -> {
            listView.getItems().add(comboBox.getValue());
            updateButtons(comboBox.getValue());
        });
        removeButton.setOnAction(_ -> {
            listView.getItems().remove(comboBox.getValue());
            updateButtons(comboBox.getValue());
        });
    }

    public void setChoices(ObservableList<T> choices) {
        comboBox.setItems(choices);
        comboBox.setValue(comboBox.getItems().getFirst());
    }

    public ObservableList<T> getItems() {
        return listView.getItems();
    }

    private void updateButtons(T value) {
        if (listView.getItems().contains(value)) {
            addButton.setDisable(true);
            removeButton.setDisable(false);
        } else {
            addButton.setDisable(false);
            removeButton.setDisable(true);
        }
    }
}
