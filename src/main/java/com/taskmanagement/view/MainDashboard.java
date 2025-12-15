package com.taskmanagement.view;

import com.taskmanagement.util.SessionManager;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class MainDashboard {

    private BorderPane mainLayout;
    private Stage stage;

    public void show(Stage stage) {
        this.stage = stage;
        stage.setTitle("Task Management System - Dashboard");

        mainLayout = new BorderPane();

        // Create menu bar
        MenuBar menuBar = createMenuBar();
        mainLayout.setTop(menuBar);

        // Create sidebar
        VBox sidebar = createSidebar();
        mainLayout.setLeft(sidebar);

        // Welcome content
        Label welcomeLabel = new Label("Welcome to Task Management System");
        welcomeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        
        Label userLabel = new Label("Logged in as: " + SessionManager.getInstance().getCurrentUser().getUsername());
        userLabel.setFont(Font.font("Arial", 14));
        
        Label roleLabel = new Label("Role: " + SessionManager.getInstance().getCurrentUser().getRole());
        roleLabel.setFont(Font.font("Arial", 14));

        VBox centerContent = new VBox(20);
        centerContent.setPadding(new Insets(20));
        centerContent.getChildren().addAll(welcomeLabel, userLabel, roleLabel);
        mainLayout.setCenter(centerContent);

        Scene scene = new Scene(mainLayout, 1200, 700);
        stage.setScene(scene);
        stage.show();
    }

    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();

        // File Menu
        Menu fileMenu = new Menu("File");
        MenuItem logoutItem = new MenuItem("Logout");
        logoutItem.setOnAction(e -> logout());
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(e -> stage.close());
        fileMenu.getItems().addAll(logoutItem, exitItem);

        menuBar.getMenus().add(fileMenu);
        return menuBar;
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(15));
        sidebar.setStyle("-fx-background-color: #2c3e50;");
        sidebar.setPrefWidth(200);

        SessionManager session = SessionManager.getInstance();

        // Admin Module
        if (session.isAdmin()) {
            Label adminLabel = new Label("Admin Module");
            adminLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
            
            Button usersBtn = createSidebarButton("Manage Users");
            usersBtn.setOnAction(e -> showUserManagement());
            
            Button employeesBtn = createSidebarButton("Manage Employees");
            employeesBtn.setOnAction(e -> showEmployeeManagement());
            
	            Button projectsBtn = createSidebarButton("Manage Projects");
	            projectsBtn.setOnAction(e -> showProjectManagement());
	
	            sidebar.getChildren().addAll(adminLabel, usersBtn, employeesBtn, projectsBtn, new Separator());
	        }
	        
	        // Tasks Module (Admin and Leader)
	        if (session.isAdmin() || session.isLeader()) {
	            Label tasksLabel = new Label("Tasks Module");
	            tasksLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
	            
	            Button allTasksBtn = createSidebarButton("All Tasks");
	            allTasksBtn.setOnAction(e -> showAllTasks());
	            
	            Button createTaskBtn = createSidebarButton("Create Task");
	            createTaskBtn.setOnAction(e -> showCreateTask());
	            
	            Button taskLogsBtn = createSidebarButton("Task Logs");
	            taskLogsBtn.setOnAction(e -> showTaskLogs());
	
	            sidebar.getChildren().addAll(tasksLabel, allTasksBtn, createTaskBtn, taskLogsBtn, new Separator());
	        }
	
	        // Calendar for all users
	        Button calendarBtn = createSidebarButton("Calendar");
	        calendarBtn.setOnAction(e -> showCalendar());
	        sidebar.getChildren().addAll(calendarBtn, new Separator());
	
	        // Employee's own tasks
	        if (session.isEmployee() || session.isLeader()) {
            Button myTasksBtn = createSidebarButton("My Tasks");
            myTasksBtn.setOnAction(e -> showMyTasks());
            sidebar.getChildren().addAll(myTasksBtn, new Separator());
        }

        // Employee Module
        Label employeeLabel = new Label("Employee Module");
        employeeLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        
        Button timecardsBtn = createSidebarButton("Timecards");
        timecardsBtn.setOnAction(e -> showTimecards());
        
        Button leaveRequestBtn = createSidebarButton("Leave Request");
        leaveRequestBtn.setOnAction(e -> showLeaveRequest());
        
        Button missionRequestBtn = createSidebarButton("Mission/Permission");
        missionRequestBtn.setOnAction(e -> showMissionRequest());

        sidebar.getChildren().addAll(employeeLabel, timecardsBtn, leaveRequestBtn, missionRequestBtn);

        // Approval buttons for admin/leader
        if (session.isAdmin() || session.isLeader()) {
            Separator separator = new Separator();
            Button approveRequestsBtn = createSidebarButton("Approve Requests");
            approveRequestsBtn.setOnAction(e -> showApprovalPage());
            sidebar.getChildren().addAll(separator, approveRequestsBtn);
        }

        return sidebar;
    }

    private Button createSidebarButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(180);
        button.setStyle("-fx-background-color: #34495e; -fx-text-fill: white;");
        button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: #1abc9c; -fx-text-fill: white;"));
        button.setOnMouseExited(e -> button.setStyle("-fx-background-color: #34495e; -fx-text-fill: white;"));
        return button;
    }

    private void showUserManagement() {
        UserManagementView view = new UserManagementView();
        mainLayout.setCenter(view.getView());
    }

    private void showEmployeeManagement() {
        EmployeeManagementView view = new EmployeeManagementView();
        mainLayout.setCenter(view.getView());
    }

    private void showProjectManagement() {
        ProjectManagementView view = new ProjectManagementView();
        mainLayout.setCenter(view.getView());
    }

    private void showAllTasks() {
        TaskManagementView view = new TaskManagementView(false);
        mainLayout.setCenter(view.getView());
    }

    private void showMyTasks() {
        TaskManagementView view = new TaskManagementView(true);
        mainLayout.setCenter(view.getView());
    }

    private void showCreateTask() {
        TaskFormView view = new TaskFormView(null, () -> showAllTasks());
        mainLayout.setCenter(view.getView());
    }

    private void showTaskLogs() {
        TaskLogView view = new TaskLogView();
        mainLayout.setCenter(view.getView());
    }

	    private void showCalendar() {
	        CalendarView view = new CalendarView();
	        mainLayout.setCenter(view.getView());
	    }
	
	    private void showTimecards() {
        TimecardView view = new TimecardView();
        mainLayout.setCenter(view.getView());
    }

    private void showLeaveRequest() {
        LeaveRequestView view = new LeaveRequestView();
        mainLayout.setCenter(view.getView());
    }

    private void showMissionRequest() {
        MissionRequestView view = new MissionRequestView();
        mainLayout.setCenter(view.getView());
    }

    private void showApprovalPage() {
        ApprovalView view = new ApprovalView();
        mainLayout.setCenter(view.getView());
    }



    private void logout() {
        SessionManager.getInstance().logout();
        LoginView loginView = new LoginView();
        loginView.show(stage);
    }
}
