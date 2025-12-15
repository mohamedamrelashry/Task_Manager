package com.taskmanagement.view;

import com.taskmanagement.model.LeaveRequest;
import com.taskmanagement.model.MissionRequest;
import com.taskmanagement.model.Employee;
import com.taskmanagement.util.FileManager;
import com.taskmanagement.util.SessionManager;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;
import java.util.Optional;

public class ApprovalView {

    public VBox getView() {
        VBox vbox = new VBox(20);
        vbox.setPadding(new Insets(20));

        Label titleLabel = new Label("Approval Center");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Leave Requests Section
        Label leaveLabel = new Label("Pending Leave Requests");
        leaveLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        ListView<LeaveRequest> leaveListView = new ListView<>();
        leaveListView.setPrefHeight(200);
        loadLeaveRequests(leaveListView);

        leaveListView.setCellFactory(lv -> new ListCell<LeaveRequest>() {
            @Override
            protected void updateItem(LeaveRequest item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String employeeName = getEmployeeName(item.getEmployeeId());
                    setText(String.format("%s - %s (%s to %s) - %s", 
                        employeeName, item.getLeaveType(), 
                        item.getStartDate(), item.getEndDate(), item.getStatus()));
                }
            }
        });

        Button approveLeaveBtn = new Button("Approve Leave");
        approveLeaveBtn.setOnAction(e -> approveLeaveRequest(leaveListView));

        Button rejectLeaveBtn = new Button("Reject Leave");
        rejectLeaveBtn.setOnAction(e -> rejectLeaveRequest(leaveListView));

        HBox leaveButtonBox = new HBox(10);
        leaveButtonBox.getChildren().addAll(approveLeaveBtn, rejectLeaveBtn);

        // Mission/Permission Requests Section
        Label missionLabel = new Label("Pending Mission/Permission Requests");
        missionLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        ListView<MissionRequest> missionListView = new ListView<>();
        missionListView.setPrefHeight(200);
        loadMissionRequests(missionListView);

        missionListView.setCellFactory(lv -> new ListCell<MissionRequest>() {
            @Override
            protected void updateItem(MissionRequest item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String employeeName = getEmployeeName(item.getEmployeeId());
                    setText(String.format("%s - %s (%s to %s) - %s", 
                        employeeName, item.getType(), 
                        item.getStartTime(), item.getEndTime(), item.getStatus()));
                }
            }
        });

        Button approveMissionBtn = new Button("Approve Request");
        approveMissionBtn.setOnAction(e -> approveMissionRequest(missionListView));

        Button rejectMissionBtn = new Button("Reject Request");
        rejectMissionBtn.setOnAction(e -> rejectMissionRequest(missionListView));

        HBox missionButtonBox = new HBox(10);
        missionButtonBox.getChildren().addAll(approveMissionBtn, rejectMissionBtn);

        Button refreshButton = new Button("Refresh All");
        refreshButton.setOnAction(e -> {
            loadLeaveRequests(leaveListView);
            loadMissionRequests(missionListView);
        });

        vbox.getChildren().addAll(
            titleLabel,
            leaveLabel, leaveListView, leaveButtonBox,
            new Separator(),
            missionLabel, missionListView, missionButtonBox,
            new Separator(),
            refreshButton
        );

        return vbox;
    }

    private void loadLeaveRequests(ListView<LeaveRequest> listView) {
        List<LeaveRequest> requests = FileManager.loadLeaveRequests();
        requests = requests.stream()
            .filter(r -> "PENDING".equals(r.getStatus()))
            .collect(java.util.stream.Collectors.toList());
        listView.getItems().clear();
        listView.getItems().addAll(requests);
    }

    private void loadMissionRequests(ListView<MissionRequest> listView) {
        List<MissionRequest> requests = FileManager.loadMissionRequests();
        requests = requests.stream()
            .filter(r -> "PENDING".equals(r.getStatus()))
            .collect(java.util.stream.Collectors.toList());
        listView.getItems().clear();
        listView.getItems().addAll(requests);
    }

    private void approveLeaveRequest(ListView<LeaveRequest> listView) {
        LeaveRequest selected = listView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a leave request to approve");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Approve Leave Request");
        dialog.setHeaderText("Approving leave request for " + getEmployeeName(selected.getEmployeeId()));
        dialog.setContentText("Review notes (optional):");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(notes -> {
            selected.setStatus("APPROVED");
            selected.setReviewedBy(SessionManager.getInstance().getCurrentUser().getUsername());
            selected.setReviewNotes(notes);

            List<LeaveRequest> requests = FileManager.loadLeaveRequests();
            for (int i = 0; i < requests.size(); i++) {
                if (requests.get(i).getId().equals(selected.getId())) {
                    requests.set(i, selected);
                    break;
                }
            }
            FileManager.saveLeaveRequests(requests);
            loadLeaveRequests(listView);
            showAlert("Success", "Leave request approved!");
        });
    }

    private void rejectLeaveRequest(ListView<LeaveRequest> listView) {
        LeaveRequest selected = listView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a leave request to reject");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Reject Leave Request");
        dialog.setHeaderText("Rejecting leave request for " + getEmployeeName(selected.getEmployeeId()));
        dialog.setContentText("Reason for rejection:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(notes -> {
            if (notes.trim().isEmpty()) {
                showAlert("Validation Error", "Please provide a reason for rejection!");
                return;
            }

            selected.setStatus("REJECTED");
            selected.setReviewedBy(SessionManager.getInstance().getCurrentUser().getUsername());
            selected.setReviewNotes(notes);

            List<LeaveRequest> requests = FileManager.loadLeaveRequests();
            for (int i = 0; i < requests.size(); i++) {
                if (requests.get(i).getId().equals(selected.getId())) {
                    requests.set(i, selected);
                    break;
                }
            }
            FileManager.saveLeaveRequests(requests);
            loadLeaveRequests(listView);
            showAlert("Success", "Leave request rejected!");
        });
    }

    private void approveMissionRequest(ListView<MissionRequest> listView) {
        MissionRequest selected = listView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a request to approve");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Approve Request");
        dialog.setHeaderText("Approving " + selected.getType() + " request for " + getEmployeeName(selected.getEmployeeId()));
        dialog.setContentText("Review notes (optional):");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(notes -> {
            selected.setStatus("APPROVED");
            selected.setReviewedBy(SessionManager.getInstance().getCurrentUser().getUsername());
            selected.setReviewNotes(notes);

            List<MissionRequest> requests = FileManager.loadMissionRequests();
            for (int i = 0; i < requests.size(); i++) {
                if (requests.get(i).getId().equals(selected.getId())) {
                    requests.set(i, selected);
                    break;
                }
            }
            FileManager.saveMissionRequests(requests);
            loadMissionRequests(listView);
            showAlert("Success", "Request approved!");
        });
    }

    private void rejectMissionRequest(ListView<MissionRequest> listView) {
        MissionRequest selected = listView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a request to reject");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Reject Request");
        dialog.setHeaderText("Rejecting " + selected.getType() + " request for " + getEmployeeName(selected.getEmployeeId()));
        dialog.setContentText("Reason for rejection:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(notes -> {
            if (notes.trim().isEmpty()) {
                showAlert("Validation Error", "Please provide a reason for rejection!");
                return;
            }

            selected.setStatus("REJECTED");
            selected.setReviewedBy(SessionManager.getInstance().getCurrentUser().getUsername());
            selected.setReviewNotes(notes);

            List<MissionRequest> requests = FileManager.loadMissionRequests();
            for (int i = 0; i < requests.size(); i++) {
                if (requests.get(i).getId().equals(selected.getId())) {
                    requests.set(i, selected);
                    break;
                }
            }
            FileManager.saveMissionRequests(requests);
            loadMissionRequests(listView);
            showAlert("Success", "Request rejected!");
        });
    }

    private String getEmployeeName(String employeeId) {
        List<Employee> employees = FileManager.loadEmployees();
        for (Employee emp : employees) {
            if (emp.getId().equals(employeeId)) {
                return emp.getName();
            }
        }
        return "Unknown";
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
