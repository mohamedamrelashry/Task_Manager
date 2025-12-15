package com.taskmanagement.view;

import com.taskmanagement.model.LeaveRequest;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class LeaveRequestView {
    private TableView<LeaveRequest> table;
    private ObservableList<LeaveRequest> data;

    public VBox getView() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));

        Label titleLabel = new Label("Leave Requests");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        table = new TableView<>();
        setupTable();

        Button addButton = new Button("Request Leave");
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
        TableColumn<LeaveRequest, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(100);

        TableColumn<LeaveRequest, String> typeCol = new TableColumn<>("Leave Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("leaveType"));
        typeCol.setPrefWidth(120);

        TableColumn<LeaveRequest, LocalDate> startCol = new TableColumn<>("Start Date");
        startCol.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        startCol.setPrefWidth(120);

        TableColumn<LeaveRequest, LocalDate> endCol = new TableColumn<>("End Date");
        endCol.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        endCol.setPrefWidth(120);

        TableColumn<LeaveRequest, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(100);

        TableColumn<LeaveRequest, String> reasonCol = new TableColumn<>("Reason");
        reasonCol.setCellValueFactory(new PropertyValueFactory<>("reason"));
        reasonCol.setPrefWidth(250);

        table.getColumns().addAll(idCol, typeCol, startCol, endCol, statusCol, reasonCol);
    }

    private void loadData() {
        List<LeaveRequest> requests = FileManager.loadLeaveRequests();
        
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

        Dialog<LeaveRequest> dialog = new Dialog<>();
        dialog.setTitle("Request Leave");
        dialog.setHeaderText("Enter leave request details");

        ButtonType saveButtonType = new ButtonType("Submit", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        ComboBox<String> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("Annual Leave", "Sick Leave", "Emergency Leave", "Maternity Leave", "Paternity Leave", "Unpaid Leave");
        typeCombo.setValue("Annual Leave");

        DatePicker startDatePicker = new DatePicker();
        startDatePicker.setValue(LocalDate.now().plusDays(1));

        DatePicker endDatePicker = new DatePicker();
        endDatePicker.setValue(LocalDate.now().plusDays(2));

        TextArea reasonArea = new TextArea();
        reasonArea.setPromptText("Reason for leave");
        reasonArea.setPrefRowCount(4);

        VBox content = new VBox(10);
        content.getChildren().addAll(
            new Label("Leave Type:"), typeCombo,
            new Label("Start Date:"), startDatePicker,
            new Label("End Date:"), endDatePicker,
            new Label("Reason:"), reasonArea
        );
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                if (startDatePicker.getValue() == null || endDatePicker.getValue() == null) {
                    showAlert("Validation Error", "Please select start and end dates!");
                    return null;
                }
                
                if (endDatePicker.getValue().isBefore(startDatePicker.getValue())) {
                    showAlert("Validation Error", "End date must be after start date!");
                    return null;
                }

                LeaveRequest request = new LeaveRequest(
                    UUID.randomUUID().toString(),
                    currentEmployee.getId(),
                    typeCombo.getValue(),
                    startDatePicker.getValue(),
                    endDatePicker.getValue(),
                    reasonArea.getText().trim()
                );
                return request;
            }
            return null;
        });

        Optional<LeaveRequest> result = dialog.showAndWait();
        result.ifPresent(request -> {
            List<LeaveRequest> requests = FileManager.loadLeaveRequests();
            requests.add(request);
            FileManager.saveLeaveRequests(requests);
            loadData();
            showAlert("Success", "Leave request submitted successfully!");
        });
    }

    private void viewDetails() {
        LeaveRequest selected = table.getSelectionModel().getSelectedItem();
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

        long days = java.time.temporal.ChronoUnit.DAYS.between(selected.getStartDate(), selected.getEndDate()) + 1;

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Leave Request Details");
        alert.setHeaderText("Request: " + selected.getId());
        
        String details = String.format(
            "Employee: %s\n\n" +
            "Leave Type: %s\n" +
            "Start Date: %s\n" +
            "End Date: %s\n" +
            "Duration: %d days\n\n" +
            "Reason: %s\n\n" +
            "Status: %s\n" +
            "Reviewed By: %s\n" +
            "Review Notes: %s",
            employeeName,
            selected.getLeaveType(),
            selected.getStartDate(),
            selected.getEndDate(),
            days,
            selected.getReason(),
            selected.getStatus(),
            selected.getReviewedBy() != null ? selected.getReviewedBy() : "Not reviewed",
            selected.getReviewNotes() != null ? selected.getReviewNotes() : "N/A"
        );
        
        alert.setContentText(details);
        alert.showAndWait();
    }

    private void deleteRequest() {
        LeaveRequest selected = table.getSelectionModel().getSelectedItem();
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
        confirm.setHeaderText("Cancel Leave Request");
        confirm.setContentText("Are you sure you want to cancel this request?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            List<LeaveRequest> requests = FileManager.loadLeaveRequests();
            requests.removeIf(r -> r.getId().equals(selected.getId()));
            FileManager.saveLeaveRequests(requests);
            loadData();
            showAlert("Success", "Leave request cancelled successfully!");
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
