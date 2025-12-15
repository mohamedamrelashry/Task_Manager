package com.taskmanagement.view;

import com.taskmanagement.model.Task;
import com.taskmanagement.model.Employee;
import com.taskmanagement.model.Project;
import com.taskmanagement.util.FileManager;
import com.taskmanagement.util.SessionManager;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class TaskFormView {
    private Task task;
    private Runnable onSaveCallback;

    public TaskFormView(Task task, Runnable onSaveCallback) {
        this.task = task;
        this.onSaveCallback = onSaveCallback;
    }

    public VBox getView() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));

        Label titleLabel = new Label(task == null ? "Create New Task" : "Edit Task");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        // Form fields
        TextField codeField = new TextField();
        codeField.setPromptText("Task Code (e.g., TASK-001)");
        if (task != null) codeField.setText(task.getCode());
        if (task != null) codeField.setDisable(true); // Don't allow code change

        TextField titleField = new TextField();
        titleField.setPromptText("Task Title");
        if (task != null) titleField.setText(task.getTitle());

        TextArea descArea = new TextArea();
        descArea.setPromptText("Task Description");
        descArea.setPrefRowCount(4);
        if (task != null) descArea.setText(task.getDescription());

        ComboBox<Employee> employeeCombo = new ComboBox<>();
        List<Employee> employees = FileManager.loadEmployees();
        employees = employees.stream().filter(Employee::isActive).collect(java.util.stream.Collectors.toList());
        employeeCombo.getItems().addAll(employees);
        employeeCombo.setPromptText("Select Employee");
        employeeCombo.setConverter(new javafx.util.StringConverter<Employee>() {
            @Override
            public String toString(Employee emp) {
                return emp == null ? "" : emp.getName() + " (" + emp.getEmployeeType() + ")";
            }
            @Override
            public Employee fromString(String string) {
                return null;
            }
        });
        if (task != null && task.getAssignedEmployeeId() != null) {
            for (Employee emp : employees) {
                if (emp.getId().equals(task.getAssignedEmployeeId())) {
                    employeeCombo.setValue(emp);
                    break;
                }
            }
        }

        ComboBox<String> phaseCombo = new ComboBox<>();
        phaseCombo.getItems().addAll("PENDING", "UNDER_WORK", "TEST", "EVALUATION", "COMPLETED", "CANCELED");
        phaseCombo.setValue(task != null ? task.getTaskPhase() : "PENDING");

        ComboBox<Project> projectCombo = new ComboBox<>();
        List<Project> projects = FileManager.loadProjects();
        projects = projects.stream().filter(Project::isActive).collect(java.util.stream.Collectors.toList());
        projectCombo.getItems().addAll(projects);
        projectCombo.setPromptText("Select Project");
        projectCombo.setConverter(new javafx.util.StringConverter<Project>() {
            @Override
            public String toString(Project proj) {
                return proj == null ? "" : proj.getName();
            }
            @Override
            public Project fromString(String string) {
                return null;
            }
        });
        if (task != null && task.getProjectId() != null) {
            for (Project proj : projects) {
                if (proj.getId().equals(task.getProjectId())) {
                    projectCombo.setValue(proj);
                    break;
                }
            }
        }

        ComboBox<String> priorityCombo = new ComboBox<>();
        priorityCombo.getItems().addAll("LOW", "MEDIUM", "HIGH", "CRITICAL");
        priorityCombo.setValue(task != null ? task.getPriority() : "MEDIUM");

        TextField estimationField = new TextField();
        estimationField.setPromptText("Estimation Hours");
        if (task != null) estimationField.setText(String.valueOf(task.getEstimationHours()));

        // Add to grid
        int row = 0;
        grid.add(new Label("Task Code:"), 0, row);
        grid.add(codeField, 1, row++);
        
        grid.add(new Label("Title:"), 0, row);
        grid.add(titleField, 1, row++);
        
        grid.add(new Label("Description:"), 0, row);
        grid.add(descArea, 1, row++);
        
        grid.add(new Label("Assigned Employee:"), 0, row);
        grid.add(employeeCombo, 1, row++);
        
        grid.add(new Label("Phase:"), 0, row);
        grid.add(phaseCombo, 1, row++);
        
        grid.add(new Label("Project:"), 0, row);
        grid.add(projectCombo, 1, row++);
        
        grid.add(new Label("Priority:"), 0, row);
        grid.add(priorityCombo, 1, row++);
        
        grid.add(new Label("Estimation Hours:"), 0, row);
        grid.add(estimationField, 1, row++);

        // Buttons
        Button saveButton = new Button("Save");
        saveButton.setOnAction(e -> {
            if (validateAndSave(codeField, titleField, descArea, employeeCombo, 
                               phaseCombo, projectCombo, priorityCombo, estimationField)) {
                if (onSaveCallback != null) {
                    onSaveCallback.run();
                }
            }
        });

        Button cancelButton = new Button("Cancel");
        cancelButton.setOnAction(e -> {
            if (onSaveCallback != null) {
                onSaveCallback.run();
            }
        });

        vbox.getChildren().addAll(titleLabel, grid, saveButton, cancelButton);

        return vbox;
    }

    private boolean validateAndSave(TextField codeField, TextField titleField, TextArea descArea,
                                   ComboBox<Employee> employeeCombo, ComboBox<String> phaseCombo,
                                   ComboBox<Project> projectCombo, ComboBox<String> priorityCombo,
                                   TextField estimationField) {
        String code = codeField.getText().trim();
        String title = titleField.getText().trim();
        String description = descArea.getText().trim();
        Employee employee = employeeCombo.getValue();
        String phase = phaseCombo.getValue();
        Project project = projectCombo.getValue();
        String priority = priorityCombo.getValue();
        String estimationStr = estimationField.getText().trim();

        if (code.isEmpty() || title.isEmpty()) {
            showAlert("Validation Error", "Code and Title are required!");
            return false;
        }

        double estimation = 0;
        try {
            estimation = Double.parseDouble(estimationStr);
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Invalid estimation hours!");
            return false;
        }

        List<Task> tasks = FileManager.loadTasks();

        if (task == null) {
            // Creating new task
            // Check if code already exists
            for (Task t : tasks) {
                if (t.getCode().equals(code)) {
                    showAlert("Validation Error", "Task code already exists!");
                    return false;
                }
            }

            task = new Task(
                code,
                title,
                description,
                employee != null ? employee.getId() : null,
                phase,
                project != null ? project.getId() : null,
                priority,
                SessionManager.getInstance().getCurrentUser().getId(),
                LocalDateTime.now(),
                LocalDateTime.now().plusDays(7), // Default 7 days
                estimation
            );
            tasks.add(task);
        } else {
            // Editing existing task
            task.setTitle(title);
            task.setDescription(description);
            task.setAssignedEmployeeId(employee != null ? employee.getId() : null);
            task.setTaskPhase(phase);
            task.setProjectId(project != null ? project.getId() : null);
            task.setPriority(priority);
            task.setEstimationHours(estimation);

            for (int i = 0; i < tasks.size(); i++) {
                if (tasks.get(i).getCode().equals(task.getCode())) {
                    tasks.set(i, task);
                    break;
                }
            }
        }

        FileManager.saveTasks(tasks);
        showAlert("Success", "Task saved successfully!");
        return true;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
