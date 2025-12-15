package com.taskmanagement.view;

import com.taskmanagement.model.MissionRequest;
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
import java.util.stream.Collectors;

public class MissionRequestView {
    private TableView<MissionRequest> table;
    private ObservableList<MissionRequest> data;

    public VBox getView() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));

        Label titleLabel = new Label("Mission & Permission Requests");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        table = new TableView<>();
        setupTable();

        Button addButton = new Button("New Request");
        addButton.setOnAction(e -> showAddDialog());

        Button viewButton = new Button("View Details");
        viewButton.setOnAction(e -> viewDetails());

        Button deleteButton = new Button("Cancel Request");
        deleteButton.setOnAction(e -> deleteRequest());

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> loadData());

        HBox buttonBox = new HBox(10);
        buttonBox.getChildren().addAll(addButton, viewButton, deleteButton, refreshButton);

        vbox.getChildren().addAll(titleLabel, buttonBox, table);

        loadData();

        return vbox;
    }

    private void setupTable() {
        TableColumn<MissionRequest, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(100);

        TableColumn<MissionRequest, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        typeCol.setPrefWidth(100);

        TableColumn<MissionRequest, LocalDateTime> startCol = new TableColumn<>("Start Time");
        startCol.setCellValueFactory(new PropertyValueFactory<>("startTime"));
        startCol.setPrefWidth(150);

        TableColumn<MissionRequest, LocalDateTime> endCol = new TableColumn<>("End Time");
        endCol.setCellValueFactory(new PropertyValueFactory<>("endTime"));
        endCol.setPrefWidth(150);

        TableColumn<MissionRequest, String> destCol = new TableColumn<>("Destination");
        destCol.setCellValueFactory(new PropertyValueFactory<>("destination"));
        destCol.setPrefWidth(150);

        TableColumn<MissionRequest, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(100);

        table.getColumns().addAll(idCol, typeCol, startCol, endCol, destCol, statusCol);
    }

    private void loadData() {
        List<MissionRequest> requests = FileManager.loadMissionRequests();
        
        // Filter by current employee if not admin/leader
        Employee currentEmployee = SessionManager.getInstance().getCurrentEmployee();
        if (currentEmployee != null && !SessionManager.getInstance().isAdmin() && !SessionManager.getInstance().isLeader()) {
            requests = requests.stream()
                .filter(r -> r.getEmployeeId().equals(currentEmployee.getId()))
                .collect(Collectors.toList());
        }
        
        data = FXCollections.observableArrayList(requests);
        table.setItems(data);
    }

    private void showAddDialog() {
        Employee currentEmployee = SessionManager.getInstance().getCurrentEmployee();
        if (currentEmployee == null) {
            showAlert("Error", "No employee profile found for current user!");
            return;
        }

        Dialog<MissionRequest> dialog = new Dialog<>();
        dialog.setTitle("New Mission/Permission Request");
        dialog.setHeaderText("Enter request details");

        ButtonType saveButtonType = new ButtonType("Submit", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        ComboBox<String> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("MISSION", "PERMISSION");
        typeCombo.setValue("MISSION");

        DatePicker startDatePicker = new DatePicker();
        startDatePicker.setValue(java.time.LocalDate.now());
        TextField startTimeField = new TextField("09:00");
        startTimeField.setPromptText("HH:mm");

        DatePicker endDatePicker = new DatePicker();
        endDatePicker.setValue(java.time.LocalDate.now());
        TextField endTimeField = new TextField("17:00");
        endTimeField.setPromptText("HH:mm");

        TextField destinationField = new TextField();
        destinationField.setPromptText("Destination/Location");

        TextArea purposeArea = new TextArea();
        purposeArea.setPromptText("Purpose/Reason");
        purposeArea.setPrefRowCount(4);

        VBox content = new VBox(10);
        content.getChildren().addAll(
            new Label("Type:"), typeCombo,
            new Label("Start Date:"), startDatePicker,
            new Label("Start Time (HH:mm):"), startTimeField,
            new Label("End Date:"), endDatePicker,
            new Label("End Time (HH:mm):"), endTimeField,
            new Label("Destination:"), destinationField,
            new Label("Purpose:"), purposeArea
        );
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    String[] startTimeParts = startTimeField.getText().split(":");
                    LocalDateTime startTime = startDatePicker.getValue().atTime(
                        Integer.parseInt(startTimeParts[0]), 
                        Integer.parseInt(startTimeParts[1])
                    );

                    String[] endTimeParts = endTimeField.getText().split(":");
                    LocalDateTime endTime = endDatePicker.getValue().atTime(
                        Integer.parseInt(endTimeParts[0]), 
                        Integer.parseInt(endTimeParts[1])
                    );

                    if (endTime.isBefore(startTime)) {
                        showAlert("Validation Error", "End time must be after start time!");
                        return null;
                    }

                    MissionRequest request = new MissionRequest(
                        UUID.randomUUID().toString(),
                        currentEmployee.getId(),
                        typeCombo.getValue(),
                        startTime,
                        endTime,
                        destinationField.getText().trim(),
                        purposeArea.getText().trim()
                    );
                    return request;
                } catch (Exception e) {
                    showAlert("Validation Error", "Invalid time format! Use HH:mm");
                    return null;
                }
            }
            return null;
        });

        Optional<MissionRequest> result = dialog.showAndWait();
        result.ifPresent(request -> {
            List<MissionRequest> requests = FileManager.loadMissionRequests();
            requests.add(request);
            FileManager.saveMissionRequests(requests);
            loadData();
            showAlert("Success", "Request submitted successfully!");
        });
    }

    private void viewDetails() {
        MissionRequest selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a request to view");
            return;
        }

        String employeeName = "Unknown";
        List<Employee> employees = FileManager.loadEmployees();
        for (Employee emp : employees) {
            if (emp.getId().equals(selected.getEmployeeId())) {
                employeeName = emp.getName();
                break;
            }
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Request Details");
        alert.setHeaderText("Request: " + selected.getId());
        
        String details = String.format(
            "Employee: %s\n\n" +
            "Type: %s\n" +
            "Start Time: %s\n" +
            "End Time: %s\n" +
            "Destination: %s\n\n" +
            "Purpose: %s\n\n" +
            "Status: %s\n" +
            "Reviewed By: %s\n" +
            "Review Notes: %s",
            employeeName,
            selected.getType(),
            selected.getStartTime(),
            selected.getEndTime(),
            selected.getDestination(),
            selected.getPurpose(),
            selected.getStatus(),
            selected.getReviewedBy() != null ? selected.getReviewedBy() : "Not reviewed",
            selected.getReviewNotes() != null ? selected.getReviewNotes() : "N/A"
        );
        
        alert.setContentText(details);
        alert.showAndWait();
    }

    private void deleteRequest() {
        MissionRequest selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a request to cancel");
            return;
        }

        if (!"PENDING".equals(selected.getStatus())) {
            showAlert("Cannot Cancel", "Only pending requests can be cancelled!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Cancel");
        confirm.setHeaderText("Cancel Request");
        confirm.setContentText("Are you sure you want to cancel this request?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            List<MissionRequest> requests = FileManager.loadMissionRequests();
            requests.removeIf(r -> r.getId().equals(selected.getId()));
            FileManager.saveMissionRequests(requests);
            loadData();
            showAlert("Success", "Request cancelled successfully!");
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
