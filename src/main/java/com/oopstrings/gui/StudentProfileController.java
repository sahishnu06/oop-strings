package com.oopstrings.gui;

import com.oopstrings.Application;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.TextFieldListCell;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.VBox;

import java.io.IOException;

public class StudentProfileController {
    @FXML
    private VBox root;

    @FXML
    private void initialize() {
        for (Node child : root.getChildren()) {
            if (child instanceof ListView<?> listView) {
                @SuppressWarnings("unchecked")
                ListView<String> stringListView = (ListView<String>) listView;

                stringListView.setCellFactory(TextFieldListCell.forListView());
            } else if (child instanceof TableView<?> tableView) {
                for (TableColumn<?, ?> tableColumn : tableView.getColumns()) {
                    @SuppressWarnings("unchecked")
                    TableColumn<Object, String> stringTableColumn = (TableColumn<Object, String>) tableColumn;

                    stringTableColumn.setCellFactory(TextFieldTableCell.forTableColumn());
                }
            }
        }
    }

    @FXML
    private void goToPreviousMenu() throws IOException {
        Application.goToPage("views/student-dashboard-view.fxml");
    }

    @FXML
    private void addCell(ActionEvent event) {
        int parentIndex = root.getChildren().indexOf((Node) event.getSource());
        Node previousNode = root.getChildren().get(parentIndex - 1);

        if (!(previousNode instanceof ListView<?> listView)) {
            return;
        }
        @SuppressWarnings("unchecked")
        ListView<String> stringListView = (ListView<String>) listView;

        stringListView.getItems().add("unnamed");
    }

    @FXML
    private void deleteSelected() {
        for (Node child : root.getChildren()) {
            if (child instanceof ListView<?> listView) {
                listView.getItems().remove(listView.getSelectionModel().getSelectedItem());
            }
        }
    }
}
