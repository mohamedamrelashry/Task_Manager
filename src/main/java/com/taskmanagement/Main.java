package com.taskmanagement;

import com.taskmanagement.model.User;
import com.taskmanagement.util.FileManager;
import com.taskmanagement.util.PasswordUtil;
import com.taskmanagement.view.LoginView;
import javafx.application.Application;
import javafx.stage.Stage;

import java.util.List;
import java.util.UUID;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Initialize default admin user if no users exist
        initializeDefaultData();
        
        // Show login screen
        LoginView loginView = new LoginView();
        loginView.show(primaryStage);
    }

    private void initializeDefaultData() {
        List<User> users = FileManager.loadUsers();
        if (users.isEmpty()) {
            // Create default admin user
            User admin = new User(
                UUID.randomUUID().toString(),
                "admin",
                PasswordUtil.hashPassword("admin123"),
                "ADMIN",
                "admin@taskmanagement.com"
            );
            users.add(admin);
            FileManager.saveUsers(users);
            System.out.println("Default admin user created: username=admin, password=admin123");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
