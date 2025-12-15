package com.taskmanagement.view;

import com.taskmanagement.model.Timecard;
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

public class TimecardView {
    private TableView<Timecard> table;
    private ObservableList<Timecard> data;

    public VBox getView() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));

        Label titleLabel = new Label("Timecards - Attendance Tracking");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        table = new TableView<>();
        setupTable();

        Button checkInButton = new Button("Check In");
        checkInButton.setOnAction(e -> checkIn());

        Button checkOutButton = new Button("Check Out");
        checkOutButton.setOnAction(e -> checkOut());

        Button viewButton = new Button("View Details");
        viewButton.setOnAction(e -> viewDetails());

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> loadData());

        HBox buttonBox = new HBox(10);
        buttonBox.getChildren().addAll(checkInButton, checkOutButton, viewButton, refreshButton);

        vbox.getChildren().addAll(titleLabel, buttonBox, table);

        loadData();

        return vbox;
    }

    private void setupTable() {
        TableColumn<Timecard, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(100);

        TableColumn<Timecard, String> employeeCol = new TableColumn<>("Employee");
        employeeCol.setCellValueFactory(new PropertyValueFactory<>("employeeId"));
        employeeCol.setPrefWidth(150);
        employeeCol.setCellFactory(col -> new TableCell<Timecard, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    List<Employee> employees = FileManager.loadEmployees();
                    for (Employee emp : employees) {
                        if (emp.getId().equals(item)) {
                            setText(emp.getName());
                            return;
                        }
                    }
                    setText(item);
                }
            }
        });

        TableColumn<Timecard, LocalDateTime> arrivalCol = new TableColumn<>("Arrival Time");
        arrivalCol.setCellValueFactory(new PropertyValueFactory<>("arrivalTime"));
        arrivalCol.setPrefWidth(180);

        TableColumn<Timecard, LocalDateTime> departureCol = new TableColumn<>("Departure Time");
        departureCol.setCellValueFactory(new PropertyValueFactory<>("departureTime"));
        departureCol.setPrefWidth(180);

        TableColumn<Timecard, String> notesCol = new TableColumn<>("Notes");
        notesCol.setCellValueFactory(new PropertyValueFactory<>("notes"));
        notesCol.setPrefWidth(200);

        table.getColumns().addAll(idCol, employeeCol, arrivalCol, departureCol, notesCol);
    }

    private void loadData() {
        List<Timecard> timecards = FileManager.loadTimecards();
        
        // Filter by current employee if not admin
        Employee currentEmployee = SessionManager.getInstance().getCurrentEmployee();
        if (currentEmployee != null && !SessionManager.getInstance().isAdmin()) {
            timecards = timecards.stream()
                .filter(t -> t.getEmployeeId().equals(currentEmployee.getId()))
                .collect(Collectors.toList());
        }
        
        data = FXCollections.observableArrayList(timecards);
        table.setItems(data);
    }

    private void checkIn() {
        Employee currentEmployee = SessionManager.getInstance().getCurrentEmployee();
        if (currentEmployee == null) {
            showAlert("Error", "No employee profile found for current user!");
            return;
        }

        // Check if already checked in today
        List<Timecard> timecards = FileManager.loadTimecards();
        LocalDateTime today = LocalDateTime.now();
        for (Timecard tc : timecards) {
            if (tc.getEmployeeId().equals(currentEmployee.getId()) &&
                tc.getArrivalTime() != null &&
                tc.getArrivalTime().toLocalDate().equals(today.toLocalDate()) &&
                tc.getDepartureTime() == null) {
                showAlert("Already Checked In", "You have already checked in today!");
                return;
            }
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Check In");
        dialog.setHeaderText("Check In - " + LocalDateTime.now());
        dialog.setContentText("Notes (optional):");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(notes -> {
            Timecard timecard = new Timecard(
                UUID.randomUUID().toString(),
                currentEmployee.getId(),
                LocalDateTime.now(),
                null,
                notes
            );
            timecards.add(timecard);
            FileManager.saveTimecards(timecards);
            loadData();
            showAlert("Success", "Checked in successfully at " + LocalDateTime.now());
        });
    }

    private void checkOut() {
        Employee currentEmployee = SessionManager.getInstance().getCurrentEmployee();
        if (currentEmployee == null) {
            showAlert("Error", "No employee profile found for current user!");
            return;
        }

        // Find today's check-in record
        List<Timecard> timecards = FileManager.loadTimecards();
        LocalDateTime today = LocalDateTime.now();
        Timecard todayCard = null;
        
        for (Timecard tc : timecards) {
            if (tc.getEmployeeId().equals(currentEmployee.getId()) &&
                tc.getArrivalTime() != null &&
                tc.getArrivalTime().toLocalDate().equals(today.toLocalDate()) &&
                tc.getDepartureTime() == null) {
                todayCard = tc;
                break;
            }
        }

        if (todayCard == null) {
            showAlert("Not Checked In", "You haven't checked in today!");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(todayCard.getNotes());
        dialog.setTitle("Check Out");
        dialog.setHeaderText("Check Out - " + LocalDateTime.now());
        dialog.setContentText("Notes (optional):");

        final Timecard finalTodayCard = todayCard;
        final List<Timecard> finalTimecards = timecards;
        
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(notes -> {
            finalTodayCard.setDepartureTime(LocalDateTime.now());
            finalTodayCard.setNotes(notes);
            
            for (int i = 0; i < finalTimecards.size(); i++) {
                if (finalTimecards.get(i).getId().equals(finalTodayCard.getId())) {
                    finalTimecards.set(i, finalTodayCard);
                    break;
                }
            }
            
            FileManager.saveTimecards(finalTimecards);
            loadData();
            showAlert("Success", "Checked out successfully at " + LocalDateTime.now());
        });
    }

    private void viewDetails() {
        Timecard selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a timecard to view");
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

        String duration = "Not completed";
        if (selected.getDepartureTime() != null) {
            long minutes = java.time.Duration.between(selected.getArrivalTime(), selected.getDepartureTime()).toMinutes();
            long hours = minutes / 60;
            long mins = minutes % 60;
            duration = String.format("%d hours %d minutes", hours, mins);
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Timecard Details");
        alert.setHeaderText("Timecard: " + selected.getId());
        
        String details = String.format(
            "Employee: %s\n\n" +
            "Arrival Time: %s\n" +
            "Departure Time: %s\n\n" +
            "Duration: %s\n\n" +
            "Notes: %s",
            employeeName,
            selected.getArrivalTime(),
            selected.getDepartureTime() != null ? selected.getDepartureTime() : "Not checked out",
            duration,
            selected.getNotes()
        );
        
        alert.setContentText(details);
        alert.showAndWait();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
