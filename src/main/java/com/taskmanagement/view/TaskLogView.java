package com.taskmanagement.view;

import com.taskmanagement.model.TaskLog;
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
import java.util.UUID;

public class TaskLogView {
    private TableView<TaskLog> table;
    private ObservableList<TaskLog> data;

    public VBox getView() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));

        Label titleLabel = new Label("Task Logs");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        table = new TableView<>();
        setupTable();

        Button addButton = new Button("Add Log");
        addButton.setOnAction(e -> showAddDialog());

        Button deleteButton = new Button("Delete Log");
        deleteButton.setOnAction(e -> deleteLog());

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> loadData());

        HBox buttonBox = new HBox(10);
        buttonBox.getChildren().addAll(addButton, deleteButton, refreshButton);

        vbox.getChildren().addAll(titleLabel, buttonBox, table);

        loadData();

        return vbox;
    }

    private void setupTable() {
        TableColumn<TaskLog, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(100);

        TableColumn<TaskLog, String> taskCol = new TableColumn<>("Task Code");
        taskCol.setCellValueFactory(new PropertyValueFactory<>("taskCode"));
        taskCol.setPrefWidth(120);

        TableColumn<TaskLog, LocalDateTime> fromCol = new TableColumn<>("From Time");
        fromCol.setCellValueFactory(new PropertyValueFactory<>("fromTime"));
        fromCol.setPrefWidth(150);

        TableColumn<TaskLog, LocalDateTime> toCol = new TableColumn<>("To Time");
        toCol.setCellValueFactory(new PropertyValueFactory<>("toTime"));
        toCol.setPrefWidth(150);

        TableColumn<TaskLog, Double> hoursCol = new TableColumn<>("Hours Spent");
        hoursCol.setCellValueFactory(new PropertyValueFactory<>("hoursSpent"));
        hoursCol.setPrefWidth(100);

        TableColumn<TaskLog, String> notesCol = new TableColumn<>("Notes");
        notesCol.setCellValueFactory(new PropertyValueFactory<>("notes"));
        notesCol.setPrefWidth(200);

        table.getColumns().addAll(idCol, taskCol, fromCol, toCol, hoursCol, notesCol);
    }

    private void loadData() {
        List<TaskLog> logs = FileManager.loadTaskLogs();
        data = FXCollections.observableArrayList(logs);
        table.setItems(data);
    }

    private void showAddDialog() {
        Dialog<TaskLog> dialog = new Dialog<>();
        dialog.setTitle("Add Task Log");
        dialog.setHeaderText("Enter task log details");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        ComboBox<Task> taskCombo = new ComboBox<>();
        List<Task> tasks = FileManager.loadTasks();
        
        // Filter tasks for current employee if not admin/leader
        Employee currentEmployee = SessionManager.getInstance().getCurrentEmployee();
        if (currentEmployee != null && !SessionManager.getInstance().isAdmin() && !SessionManager.getInstance().isLeader()) {
            tasks = tasks.stream()
                .filter(t -> t.getAssignedEmployeeId() != null && 
                            t.getAssignedEmployeeId().equals(currentEmployee.getId()))
                .collect(java.util.stream.Collectors.toList());
        }
        
        taskCombo.getItems().addAll(tasks);
        taskCombo.setPromptText("Select Task");
        taskCombo.setConverter(new javafx.util.StringConverter<Task>() {
            @Override
            public String toString(Task task) {
                return task == null ? "" : task.getCode() + " - " + task.getTitle();
            }
            @Override
            public Task fromString(String string) {
                return null;
            }
        });

        DatePicker fromDatePicker = new DatePicker();
        fromDatePicker.setValue(java.time.LocalDate.now());
        TextField fromTimeField = new TextField("09:00");
        fromTimeField.setPromptText("HH:mm");

        DatePicker toDatePicker = new DatePicker();
        toDatePicker.setValue(java.time.LocalDate.now());
        TextField toTimeField = new TextField("17:00");
        toTimeField.setPromptText("HH:mm");

        TextArea notesArea = new TextArea();
        notesArea.setPromptText("Notes");
        notesArea.setPrefRowCount(3);

        VBox content = new VBox(10);
        content.getChildren().addAll(
            new Label("Task:"), taskCombo,
            new Label("From Date:"), fromDatePicker,
            new Label("From Time (HH:mm):"), fromTimeField,
            new Label("To Date:"), toDatePicker,
            new Label("To Time (HH:mm):"), toTimeField,
            new Label("Notes:"), notesArea
        );
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    Task task = taskCombo.getValue();
                    if (task == null) {
                        showAlert("Validation Error", "Please select a task!");
                        return null;
                    }

                    String[] fromTimeParts = fromTimeField.getText().split(":");
                    LocalDateTime fromTime = fromDatePicker.getValue().atTime(
                        Integer.parseInt(fromTimeParts[0]), 
                        Integer.parseInt(fromTimeParts[1])
                    );

                    String[] toTimeParts = toTimeField.getText().split(":");
                    LocalDateTime toTime = toDatePicker.getValue().atTime(
                        Integer.parseInt(toTimeParts[0]), 
                        Integer.parseInt(toTimeParts[1])
                    );

                    String employeeId = currentEmployee != null ? currentEmployee.getId() : 
                                       SessionManager.getInstance().getCurrentUser().getId();

                    TaskLog log = new TaskLog(
                        UUID.randomUUID().toString(),
                        task.getCode(),
                        employeeId,
                        fromTime,
                        toTime,
                        notesArea.getText().trim()
                    );

                    // Update task actual hours
                    task.setActualHours(task.getActualHours() + log.getHoursSpent());
                    List<Task> allTasks = FileManager.loadTasks();
                    for (int i = 0; i < allTasks.size(); i++) {
                        if (allTasks.get(i).getCode().equals(task.getCode())) {
                            allTasks.set(i, task);
                            break;
                        }
                    }
                    FileManager.saveTasks(allTasks);

                    return log;
                } catch (Exception e) {
                    showAlert("Validation Error", "Invalid time format! Use HH:mm");
                    return null;
                }
            }
            return null;
        });

        Optional<TaskLog> result = dialog.showAndWait();
        result.ifPresent(log -> {
            List<TaskLog> logs = FileManager.loadTaskLogs();
            logs.add(log);
            FileManager.saveTaskLogs(logs);
            loadData();
            showAlert("Success", "Task log added successfully!");
        });
    }

    private void deleteLog() {
        TaskLog selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a log to delete");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Task Log");
        confirm.setContentText("Are you sure you want to delete this log?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            List<TaskLog> logs = FileManager.loadTaskLogs();
            logs.removeIf(l -> l.getId().equals(selected.getId()));
            FileManager.saveTaskLogs(logs);
            loadData();
            showAlert("Success", "Task log deleted successfully!");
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
