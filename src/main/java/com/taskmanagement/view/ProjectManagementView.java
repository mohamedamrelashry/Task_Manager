package com.taskmanagement.view;

import com.taskmanagement.model.Project;
import com.taskmanagement.util.FileManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ProjectManagementView {
    private TableView<Project> table;
    private ObservableList<Project> data;

    public VBox getView() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));

        Label titleLabel = new Label("Project Management");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        table = new TableView<>();
        setupTable();

        Button addButton = new Button("Add Project");
        addButton.setOnAction(e -> showAddDialog());

        Button editButton = new Button("Edit Project");
        editButton.setOnAction(e -> showEditDialog());

        Button deleteButton = new Button("Delete Project");
        deleteButton.setOnAction(e -> deleteProject());

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> loadData());

        HBox buttonBox = new HBox(10);
        buttonBox.getChildren().addAll(addButton, editButton, deleteButton, refreshButton);

        vbox.getChildren().addAll(titleLabel, buttonBox, table);

        loadData();

        return vbox;
    }

    private void setupTable() {
        TableColumn<Project, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(100);

        TableColumn<Project, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(200);

        TableColumn<Project, String> customerCol = new TableColumn<>("Customer");
        customerCol.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        customerCol.setPrefWidth(150);

        TableColumn<Project, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(120);

        TableColumn<Project, Boolean> activeCol = new TableColumn<>("Active");
        activeCol.setCellValueFactory(new PropertyValueFactory<>("active"));
        activeCol.setPrefWidth(80);

        table.getColumns().addAll(idCol, nameCol, customerCol, statusCol, activeCol);
    }

    private void loadData() {
        List<Project> projects = FileManager.loadProjects();
        data = FXCollections.observableArrayList(projects);
        table.setItems(data);
    }

    private void showAddDialog() {
        Dialog<Project> dialog = new Dialog<>();
        dialog.setTitle("Add Project");
        dialog.setHeaderText("Enter project details");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextField nameField = new TextField();
        nameField.setPromptText("Project Name");
        TextArea descField = new TextArea();
        descField.setPromptText("Description");
        descField.setPrefRowCount(3);
        TextField customerField = new TextField();
        customerField.setPromptText("Customer Name");
        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("ACTIVE", "COMPLETED", "ON_HOLD", "CANCELLED");
        statusCombo.setValue("ACTIVE");

        VBox content = new VBox(10);
        content.getChildren().addAll(
            new Label("Name:"), nameField,
            new Label("Description:"), descField,
            new Label("Customer:"), customerField,
            new Label("Status:"), statusCombo
        );
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                Project project = new Project(
                    UUID.randomUUID().toString(),
                    nameField.getText().trim(),
                    descField.getText().trim(),
                    customerField.getText().trim(),
                    LocalDateTime.now(),
                    null,
                    statusCombo.getValue()
                );
                return project;
            }
            return null;
        });

        Optional<Project> result = dialog.showAndWait();
        result.ifPresent(project -> {
            List<Project> projects = FileManager.loadProjects();
            projects.add(project);
            FileManager.saveProjects(projects);
            loadData();
            showAlert("Success", "Project added successfully!");
        });
    }

    private void showEditDialog() {
        Project selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a project to edit");
            return;
        }

        Dialog<Project> dialog = new Dialog<>();
        dialog.setTitle("Edit Project");
        dialog.setHeaderText("Edit project details");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextField nameField = new TextField(selected.getName());
        TextArea descField = new TextArea(selected.getDescription());
        descField.setPrefRowCount(3);
        TextField customerField = new TextField(selected.getCustomerName());
        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("ACTIVE", "COMPLETED", "ON_HOLD", "CANCELLED");
        statusCombo.setValue(selected.getStatus());
        CheckBox activeCheck = new CheckBox("Active");
        activeCheck.setSelected(selected.isActive());

        VBox content = new VBox(10);
        content.getChildren().addAll(
            new Label("Name:"), nameField,
            new Label("Description:"), descField,
            new Label("Customer:"), customerField,
            new Label("Status:"), statusCombo,
            activeCheck
        );
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                selected.setName(nameField.getText().trim());
                selected.setDescription(descField.getText().trim());
                selected.setCustomerName(customerField.getText().trim());
                selected.setStatus(statusCombo.getValue());
                selected.setActive(activeCheck.isSelected());
                return selected;
            }
            return null;
        });

        Optional<Project> result = dialog.showAndWait();
        result.ifPresent(project -> {
            List<Project> projects = FileManager.loadProjects();
            for (int i = 0; i < projects.size(); i++) {
                if (projects.get(i).getId().equals(project.getId())) {
                    projects.set(i, project);
                    break;
                }
            }
            FileManager.saveProjects(projects);
            loadData();
            showAlert("Success", "Project updated successfully!");
        });
    }

    private void deleteProject() {
        Project selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a project to delete");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Project");
        confirm.setContentText("Are you sure you want to delete this project?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            List<Project> projects = FileManager.loadProjects();
            projects.removeIf(p -> p.getId().equals(selected.getId()));
            FileManager.saveProjects(projects);
            loadData();
            showAlert("Success", "Project deleted successfully!");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
