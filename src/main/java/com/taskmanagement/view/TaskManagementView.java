package com.taskmanagement.view;

import com.taskmanagement.model.Task;
import com.taskmanagement.model.Employee;
import com.taskmanagement.util.FileManager;
import com.taskmanagement.util.SessionManager;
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
import java.util.stream.Collectors;

public class TaskManagementView {
    private TableView<Task> table;
    private ObservableList<Task> data;
    private boolean myTasksOnly;

    public TaskManagementView(boolean myTasksOnly) {
        this.myTasksOnly = myTasksOnly;
    }

    public VBox getView() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));

        Label titleLabel = new Label(myTasksOnly ? "My Tasks" : "All Tasks");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        table = new TableView<>();
        setupTable();

        HBox buttonBox = new HBox(10);
        
        if (!myTasksOnly && (SessionManager.getInstance().isAdmin() || SessionManager.getInstance().isLeader())) {
            Button createButton = new Button("Create Task");
            createButton.setOnAction(e -> showCreateTaskDialog());
            buttonBox.getChildren().add(createButton);
        }

        Button viewButton = new Button("View Details");
        viewButton.setOnAction(e -> viewTaskDetails());

        if (!myTasksOnly && (SessionManager.getInstance().isAdmin() || SessionManager.getInstance().isLeader())) {
            Button editButton = new Button("Edit Task");
            editButton.setOnAction(e -> showEditTaskDialog());
            
            Button deleteButton = new Button("Delete Task");
            deleteButton.setOnAction(e -> deleteTask());
            
            buttonBox.getChildren().addAll(editButton, deleteButton);
        }

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> loadData());

        buttonBox.getChildren().addAll(viewButton, refreshButton);

        vbox.getChildren().addAll(titleLabel, buttonBox, table);

        loadData();

        return vbox;
    }

    private void setupTable() {
        TableColumn<Task, String> codeCol = new TableColumn<>("Code");
        codeCol.setCellValueFactory(new PropertyValueFactory<>("code"));
        codeCol.setPrefWidth(100);

        TableColumn<Task, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(200);

        TableColumn<Task, String> phaseCol = new TableColumn<>("Phase");
        phaseCol.setCellValueFactory(new PropertyValueFactory<>("taskPhase"));
        phaseCol.setPrefWidth(120);

        TableColumn<Task, String> priorityCol = new TableColumn<>("Priority");
        priorityCol.setCellValueFactory(new PropertyValueFactory<>("priority"));
        priorityCol.setPrefWidth(100);

        TableColumn<Task, LocalDateTime> startCol = new TableColumn<>("Start Date");
        startCol.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        startCol.setPrefWidth(150);

        TableColumn<Task, LocalDateTime> endCol = new TableColumn<>("End Date");
        endCol.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        endCol.setPrefWidth(150);

        table.getColumns().addAll(codeCol, titleCol, phaseCol, priorityCol, startCol, endCol);
    }

    private void loadData() {
        List<Task> tasks = FileManager.loadTasks();
        
        // Apply filtering based on user role and view type
        if (SessionManager.getInstance().isEmployee() && !SessionManager.getInstance().isLeader() && !SessionManager.getInstance().isAdmin()) {
            // Strict employee view: only their tasks
            Employee currentEmployee = SessionManager.getInstance().getCurrentEmployee();
            if (currentEmployee != null) {
                tasks = tasks.stream()
                    .filter(t -> t.getAssignedEmployeeId() != null && 
                                 t.getAssignedEmployeeId().equals(currentEmployee.getId()))
                    .collect(Collectors.toList());
            } else {
                tasks.clear();
            }
        } else if (myTasksOnly) {
            // Leader/Admin viewing "My Tasks"
            Employee currentEmployee = SessionManager.getInstance().getCurrentEmployee();
            if (currentEmployee != null) {
                tasks = tasks.stream()
                    .filter(t -> t.getAssignedEmployeeId() != null && 
                                 t.getAssignedEmployeeId().equals(currentEmployee.getId()))
                    .collect(Collectors.toList());
            } else {
                tasks.clear();
            }
        }
        // If not myTasksOnly and not a strict employee, all tasks are shown (for Admin/Leader)
        
        data = FXCollections.observableArrayList(tasks);
        table.setItems(data);
    }

    private void showCreateTaskDialog() {
        TaskFormView formView = new TaskFormView(null, this::loadData);
        // This would typically open in a new window or dialog
        showAlert("Info", "Use the Create Task button in the sidebar to create a new task");
    }

    private void showEditTaskDialog() {
        Task selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a task to edit");
            return;
        }

        TaskFormView formView = new TaskFormView(selected, this::loadData);
        // Show in dialog or replace center content
    }

    private void viewTaskDetails() {
        Task selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a task to view");
            return;
        }

        // Find employee name
        String employeeName = "Unassigned";
        if (selected.getAssignedEmployeeId() != null) {
            List<Employee> employees = FileManager.loadEmployees();
            for (Employee emp : employees) {
                if (emp.getId().equals(selected.getAssignedEmployeeId())) {
                    employeeName = emp.getName();
                    break;
                }
            }
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Task Details");
        alert.setHeaderText("Task: " + selected.getCode());
        
        String details = String.format(
            "Title: %s\n\n" +
            "Description: %s\n\n" +
            "Assigned To: %s\n" +
            "Phase: %s\n" +
            "Priority: %s\n" +
            "Project ID: %s\n\n" +
            "Start Date: %s\n" +
            "End Date: %s\n\n" +
            "Estimation Hours: %.2f\n" +
            "Actual Hours: %.2f",
            selected.getTitle(),
            selected.getDescription(),
            employeeName,
            selected.getTaskPhase(),
            selected.getPriority(),
            selected.getProjectId(),
            selected.getStartDate(),
            selected.getEndDate(),
            selected.getEstimationHours(),
            selected.getActualHours()
        );
        
        alert.setContentText(details);
        alert.showAndWait();
    }

    private void deleteTask() {
        Task selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a task to delete");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Task");
        confirm.setContentText("Are you sure you want to delete this task?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            List<Task> tasks = FileManager.loadTasks();
            tasks.removeIf(t -> t.getCode().equals(selected.getCode()));
            FileManager.saveTasks(tasks);
            loadData();
            showAlert("Success", "Task deleted successfully!");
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
