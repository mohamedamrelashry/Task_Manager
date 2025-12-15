package com.taskmanagement.view;

import com.taskmanagement.model.Employee;
import com.taskmanagement.model.User;
import com.taskmanagement.util.FileManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class EmployeeManagementView {
    private TableView<Employee> table;
    private ObservableList<Employee> data;

    public VBox getView() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));

        Label titleLabel = new Label("Employee Management");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        table = new TableView<>();
        setupTable();

        Button addButton = new Button("Add Employee");
        addButton.setOnAction(e -> showAddDialog());

        Button editButton = new Button("Edit Employee");
        editButton.setOnAction(e -> showEditDialog());

        Button deleteButton = new Button("Delete Employee");
        deleteButton.setOnAction(e -> deleteEmployee());

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> loadData());

        HBox buttonBox = new HBox(10);
        buttonBox.getChildren().addAll(addButton, editButton, deleteButton, refreshButton);

        vbox.getChildren().addAll(titleLabel, buttonBox, table);

        loadData();

        return vbox;
    }

    private void setupTable() {
        TableColumn<Employee, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(100);

        TableColumn<Employee, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(150);

        TableColumn<Employee, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(180);

        TableColumn<Employee, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
        phoneCol.setPrefWidth(120);

        TableColumn<Employee, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("employeeType"));
        typeCol.setPrefWidth(120);

        TableColumn<Employee, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(new PropertyValueFactory<>("department"));
        deptCol.setPrefWidth(120);

        TableColumn<Employee, Boolean> activeCol = new TableColumn<>("Active");
        activeCol.setCellValueFactory(new PropertyValueFactory<>("active"));
        activeCol.setPrefWidth(80);

        table.getColumns().addAll(idCol, nameCol, emailCol, phoneCol, typeCol, deptCol, activeCol);
    }

    private void loadData() {
        List<Employee> employees = FileManager.loadEmployees();
        data = FXCollections.observableArrayList(employees);
        table.setItems(data);
    }

    private void showAddDialog() {
        Dialog<Employee> dialog = new Dialog<>();
        dialog.setTitle("Add Employee");
        dialog.setHeaderText("Enter employee details");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");
        ComboBox<String> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("Developer", "Designer", "QA", "Manager", "Team Lead", "DevOps");
        typeCombo.setValue("Developer");
        TextField deptField = new TextField();
        deptField.setPromptText("Department");
        TextField salaryField = new TextField();
        salaryField.setPromptText("Salary");
        
        ComboBox<User> userCombo = new ComboBox<>();
        List<User> users = FileManager.loadUsers();
        userCombo.getItems().addAll(users);
        userCombo.setPromptText("Link to User (Optional)");
        userCombo.setConverter(new javafx.util.StringConverter<User>() {
            @Override
            public String toString(User user) {
                return user == null ? "" : user.getUsername();
            }
            @Override
            public User fromString(String string) {
                return null;
            }
        });

        VBox content = new VBox(10);
        content.getChildren().addAll(
            new Label("Name:"), nameField,
            new Label("Email:"), emailField,
            new Label("Phone:"), phoneField,
            new Label("Type:"), typeCombo,
            new Label("Department:"), deptField,
            new Label("Salary:"), salaryField,
            new Label("Link to User:"), userCombo
        );
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    String userId = userCombo.getValue() != null ? userCombo.getValue().getId() : null;
                    Employee employee = new Employee(
                        UUID.randomUUID().toString(),
                        nameField.getText().trim(),
                        emailField.getText().trim(),
                        phoneField.getText().trim(),
                        typeCombo.getValue(),
                        userId,
                        deptField.getText().trim(),
                        Double.parseDouble(salaryField.getText().trim())
                    );
                    return employee;
                } catch (NumberFormatException e) {
                    showAlert("Validation Error", "Invalid salary value!");
                    return null;
                }
            }
            return null;
        });

        Optional<Employee> result = dialog.showAndWait();
        result.ifPresent(employee -> {
            List<Employee> employees = FileManager.loadEmployees();
            employees.add(employee);
            FileManager.saveEmployees(employees);
            loadData();
            showAlert("Success", "Employee added successfully!");
        });
    }

    private void showEditDialog() {
        Employee selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select an employee to edit");
            return;
        }

        Dialog<Employee> dialog = new Dialog<>();
        dialog.setTitle("Edit Employee");
        dialog.setHeaderText("Edit employee details");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextField nameField = new TextField(selected.getName());
        TextField emailField = new TextField(selected.getEmail());
        TextField phoneField = new TextField(selected.getPhone());
        ComboBox<String> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("Developer", "Designer", "QA", "Manager", "Team Lead", "DevOps");
        typeCombo.setValue(selected.getEmployeeType());
        TextField deptField = new TextField(selected.getDepartment());
        TextField salaryField = new TextField(String.valueOf(selected.getSalary()));
        CheckBox activeCheck = new CheckBox("Active");
        activeCheck.setSelected(selected.isActive());

        VBox content = new VBox(10);
        content.getChildren().addAll(
            new Label("Name:"), nameField,
            new Label("Email:"), emailField,
            new Label("Phone:"), phoneField,
            new Label("Type:"), typeCombo,
            new Label("Department:"), deptField,
            new Label("Salary:"), salaryField,
            activeCheck
        );
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    selected.setName(nameField.getText().trim());
                    selected.setEmail(emailField.getText().trim());
                    selected.setPhone(phoneField.getText().trim());
                    selected.setEmployeeType(typeCombo.getValue());
                    selected.setDepartment(deptField.getText().trim());
                    selected.setSalary(Double.parseDouble(salaryField.getText().trim()));
                    selected.setActive(activeCheck.isSelected());
                    return selected;
                } catch (NumberFormatException e) {
                    showAlert("Validation Error", "Invalid salary value!");
                    return null;
                }
            }
            return null;
        });

        Optional<Employee> result = dialog.showAndWait();
        result.ifPresent(employee -> {
            List<Employee> employees = FileManager.loadEmployees();
            for (int i = 0; i < employees.size(); i++) {
                if (employees.get(i).getId().equals(employee.getId())) {
                    employees.set(i, employee);
                    break;
                }
            }
            FileManager.saveEmployees(employees);
            loadData();
            showAlert("Success", "Employee updated successfully!");
        });
    }

    private void deleteEmployee() {
        Employee selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select an employee to delete");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Employee");
        confirm.setContentText("Are you sure you want to delete this employee?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            List<Employee> employees = FileManager.loadEmployees();
            employees.removeIf(e -> e.getId().equals(selected.getId()));
            FileManager.saveEmployees(employees);
            loadData();
            showAlert("Success", "Employee deleted successfully!");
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
