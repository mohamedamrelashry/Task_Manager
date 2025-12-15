package com.taskmanagement.view;

import com.taskmanagement.model.Employee;
import com.taskmanagement.model.User;
import com.taskmanagement.util.FileManager;
import com.taskmanagement.util.PasswordUtil;
import com.taskmanagement.util.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.List;

public class LoginView {

    public void show(Stage stage) {
        stage.setTitle("Task Management System - Login");

        // Create UI components
        Label titleLabel = new Label("Task Management System");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        Label usernameLabel = new Label("Username:");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter username");

        Label passwordLabel = new Label("Password:");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");

        Button loginButton = new Button("Login");
        loginButton.setPrefWidth(200);
        loginButton.setDefaultButton(true);

        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: red;");

        // Login button action
        loginButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText();

            if (username.isEmpty() || password.isEmpty()) {
                messageLabel.setText("Please enter username and password");
                return;
            }

            List<User> users = FileManager.loadUsers();
            User authenticatedUser = null;

            for (User user : users) {
                if (user.getUsername().equals(username) && user.isActive()) {
                    if (PasswordUtil.checkPassword(password, user.getPassword())) {
                        authenticatedUser = user;
                        break;
                    }
                }
            }

            if (authenticatedUser != null) {
                SessionManager.getInstance().setCurrentUser(authenticatedUser);
                
                // Load employee data if exists
                List<Employee> employees = FileManager.loadEmployees();
                for (Employee emp : employees) {
                    if (emp.getUserId() != null && emp.getUserId().equals(authenticatedUser.getId())) {
                        SessionManager.getInstance().setCurrentEmployee(emp);
                        break;
                    }
                }

                messageLabel.setStyle("-fx-text-fill: green;");
                messageLabel.setText("Login successful!");

                // Show main dashboard
                MainDashboard dashboard = new MainDashboard();
                dashboard.show(stage);
            } else {
                messageLabel.setStyle("-fx-text-fill: red;");
                messageLabel.setText("Invalid username or password");
            }
        });

        // Layout
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(25));

        grid.add(usernameLabel, 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(passwordLabel, 0, 1);
        grid.add(passwordField, 1, 1);

        VBox vbox = new VBox(20);
        vbox.setAlignment(Pos.CENTER);
        vbox.setPadding(new Insets(20));
        vbox.getChildren().addAll(titleLabel, grid, loginButton, messageLabel);

        Scene scene = new Scene(vbox, 500, 400);
        stage.setScene(scene);
        stage.show();
    }
}
