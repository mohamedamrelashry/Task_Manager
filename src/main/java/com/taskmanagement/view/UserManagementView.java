package com.taskmanagement.view;

import com.taskmanagement.model.User;
import com.taskmanagement.util.FileManager;
import com.taskmanagement.util.PasswordUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class UserManagementView {
    private TableView<User> table;
    private ObservableList<User> data;

    public VBox getView() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));

        Label titleLabel = new Label("User Management");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Create table
        table = new TableView<>();
        setupTable();

        // Buttons
        Button addButton = new Button("Add User");
        addButton.setOnAction(e -> showAddDialog());

        Button editButton = new Button("Edit User");
        editButton.setOnAction(e -> showEditDialog());

        Button deleteButton = new Button("Delete User");
        deleteButton.setOnAction(e -> deleteUser());

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> loadData());

        HBox buttonBox = new HBox(10);
        buttonBox.getChildren().addAll(addButton, editButton, deleteButton, refreshButton);

        vbox.getChildren().addAll(titleLabel, buttonBox, table);

        loadData();

        return vbox;
    }

    private void setupTable() {
        TableColumn<User, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(100);

        TableColumn<User, String> usernameCol = new TableColumn<>("Username");
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        usernameCol.setPrefWidth(150);

        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        roleCol.setPrefWidth(100);

        TableColumn<User, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(200);

        TableColumn<User, Boolean> activeCol = new TableColumn<>("Active");
        activeCol.setCellValueFactory(new PropertyValueFactory<>("active"));
        activeCol.setPrefWidth(80);

        table.getColumns().addAll(idCol, usernameCol, roleCol, emailCol, activeCol);
    }

    private void loadData() {
        List<User> users = FileManager.loadUsers();
        data = FXCollections.observableArrayList(users);
        table.setItems(data);
    }

    private void showAddDialog() {
        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle("Add User");
        dialog.setHeaderText("Enter user details");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("ADMIN", "LEADER", "EMPLOYEE");
        roleCombo.setValue("EMPLOYEE");
        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        VBox content = new VBox(10);
        content.getChildren().addAll(
            new Label("Username:"), usernameField,
            new Label("Password:"), passwordField,
            new Label("Role:"), roleCombo,
            new Label("Email:"), emailField
        );
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                String username = usernameField.getText().trim();
                String password = passwordField.getText();
                String role = roleCombo.getValue();
                String email = emailField.getText().trim();

                if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
                    showAlert("Validation Error", "All fields are required!");
                    return null;
                }

                User user = new User(
                    UUID.randomUUID().toString(),
                    username,
                    PasswordUtil.hashPassword(password),
                    role,
                    email
                );
                return user;
            }
            return null;
        });

        Optional<User> result = dialog.showAndWait();
        result.ifPresent(user -> {
            List<User> users = FileManager.loadUsers();
            users.add(user);
            FileManager.saveUsers(users);
            loadData();
            showAlert("Success", "User added successfully!");
        });
    }

    private void showEditDialog() {
        User selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a user to edit");
            return;
        }

        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle("Edit User");
        dialog.setHeaderText("Edit user details");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextField usernameField = new TextField(selected.getUsername());
        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("ADMIN", "LEADER", "EMPLOYEE");
        roleCombo.setValue(selected.getRole());
        TextField emailField = new TextField(selected.getEmail());
        CheckBox activeCheck = new CheckBox("Active");
        activeCheck.setSelected(selected.isActive());

        VBox content = new VBox(10);
        content.getChildren().addAll(
            new Label("Username:"), usernameField,
            new Label("Role:"), roleCombo,
            new Label("Email:"), emailField,
            activeCheck
        );
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                selected.setUsername(usernameField.getText().trim());
                selected.setRole(roleCombo.getValue());
                selected.setEmail(emailField.getText().trim());
                selected.setActive(activeCheck.isSelected());
                return selected;
            }
            return null;
        });

        Optional<User> result = dialog.showAndWait();
        result.ifPresent(user -> {
            List<User> users = FileManager.loadUsers();
            for (int i = 0; i < users.size(); i++) {
                if (users.get(i).getId().equals(user.getId())) {
                    users.set(i, user);
                    break;
                }
            }
            FileManager.saveUsers(users);
            loadData();
            showAlert("Success", "User updated successfully!");
        });
    }

    private void deleteUser() {
        User selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a user to delete");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete User");
        confirm.setContentText("Are you sure you want to delete this user?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            List<User> users = FileManager.loadUsers();
            users.removeIf(u -> u.getId().equals(selected.getId()));
            FileManager.saveUsers(users);
            loadData();
            showAlert("Success", "User deleted successfully!");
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
