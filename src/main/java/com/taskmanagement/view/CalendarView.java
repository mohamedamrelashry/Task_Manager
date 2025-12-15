package com.taskmanagement.view;

import com.taskmanagement.model.Task;
import com.taskmanagement.model.Employee;
import com.taskmanagement.util.FileManager;
import com.taskmanagement.util.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class CalendarView {
    private BorderPane view;
    private YearMonth currentYearMonth;
    private GridPane calendarGrid;
    private Label monthLabel;

    public CalendarView() {
        this.currentYearMonth = YearMonth.now();
        this.view = new BorderPane();
        this.calendarGrid = new GridPane();
        this.monthLabel = new Label();
        
        setupView();
        populateCalendar();
    }

    public BorderPane getView() {
        return view;
    }

    private void setupView() {
        // Top controls (Month navigation)
        Button prevMonthButton = new Button("<< Previous");
        prevMonthButton.setOnAction(e -> navigateMonth(-1));

        Button nextMonthButton = new Button("Next >>");
        nextMonthButton.setOnAction(e -> navigateMonth(1));

        monthLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        
        HBox topControls = new HBox(20);
        topControls.setAlignment(Pos.CENTER);
        topControls.setPadding(new Insets(10));
        topControls.getChildren().addAll(prevMonthButton, monthLabel, nextMonthButton);

        view.setTop(topControls);

        // Calendar Grid setup
        calendarGrid.setPadding(new Insets(10));
        calendarGrid.setHgap(5);
        calendarGrid.setVgap(5);
        calendarGrid.setAlignment(Pos.CENTER);
        
        // Day of week headers
        String[] dayNames = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
        for (int i = 0; i < dayNames.length; i++) {
            Label dayLabel = new Label(dayNames[i]);
            dayLabel.setMaxWidth(Double.MAX_VALUE);
            dayLabel.setAlignment(Pos.CENTER);
            dayLabel.setStyle("-fx-font-weight: bold; -fx-background-color: #bdc3c7; -fx-padding: 5;");
            GridPane.setHgrow(dayLabel, javafx.scene.layout.Priority.ALWAYS);
            calendarGrid.add(dayLabel, i, 0);
        }

        view.setCenter(calendarGrid);
    }

    private void navigateMonth(int change) {
        currentYearMonth = currentYearMonth.plusMonths(change);
        populateCalendar();
    }

    private List<Task> getFilteredTasks() {
        List<Task> allTasks = FileManager.loadTasks();
        Employee currentEmployee = SessionManager.getInstance().getCurrentEmployee();
        
        // Admin and Leader see all tasks
        if (SessionManager.getInstance().isAdmin() || SessionManager.getInstance().isLeader()) {
            return allTasks;
        }
        
        // Employee sees only their assigned tasks
        if (currentEmployee != null) {
            return allTasks.stream()
                .filter(task -> task.getAssignedEmployeeId() != null && task.getAssignedEmployeeId().equals(currentEmployee.getId()))
                .collect(Collectors.toList());
        }
        
        return List.of();
    }

    private void populateCalendar() {
        monthLabel.setText(currentYearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        calendarGrid.getChildren().removeIf(node -> GridPane.getRowIndex(node) > 0); // Clear old days

        LocalDate firstDayOfMonth = currentYearMonth.atDay(1);
        int dayOfWeekValue = firstDayOfMonth.getDayOfWeek().getValue(); // 1=Mon, 7=Sun
        int startColumn = (dayOfWeekValue == 7) ? 0 : dayOfWeekValue; // Adjust to 0=Sun, 6=Sat

        LocalDate date = firstDayOfMonth;
        int row = 1;
        int col = startColumn;

        List<Task> filteredTasks = getFilteredTasks();

        // Fill in the days before the 1st
        for (int i = 0; i < startColumn; i++) {
            VBox emptyCell = new VBox();
            emptyCell.setPrefSize(100, 100);
            emptyCell.setStyle("-fx-border-color: #bdc3c7; -fx-background-color: #f5f5f5;");
            calendarGrid.add(emptyCell, i, 1);
        }

        // Populate days
        while (date.getMonth() == currentYearMonth.getMonth()) {
            VBox dayCell = createDayCell(date, filteredTasks);
            calendarGrid.add(dayCell, col, row);

            date = date.plusDays(1);
            col++;
            if (col > 6) {
                col = 0;
                row++;
            }
        }
    }

    private VBox createDayCell(LocalDate date, List<Task> tasks) {
        VBox cell = new VBox(2);
        cell.setPadding(new Insets(5));
        cell.setPrefSize(100, 100);
        cell.setStyle("-fx-border-color: #bdc3c7; -fx-background-color: white;");
        GridPane.setVgrow(cell, javafx.scene.layout.Priority.ALWAYS);
        GridPane.setHgrow(cell, javafx.scene.layout.Priority.ALWAYS);

        Label dateLabel = new Label(String.valueOf(date.getDayOfMonth()));
        dateLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        cell.getChildren().add(dateLabel);

        // Highlight today's date
        if (date.isEqual(LocalDate.now())) {
            cell.setStyle("-fx-border-color: #2980b9; -fx-border-width: 2; -fx-background-color: #eaf2f8;");
        }

        // Add tasks for this day
        tasks.stream()
            .filter(task -> {
                LocalDate startDate = task.getStartDate().toLocalDate();
                LocalDate endDate = task.getEndDate().toLocalDate();
                return (date.isEqual(startDate) || date.isAfter(startDate)) && 
                       (date.isEqual(endDate) || date.isBefore(endDate));
            })
            .limit(3) // Limit to 3 tasks to keep the cell clean
            .forEach(task -> {
                Label taskLabel = new Label(task.getCode());
                taskLabel.setStyle("-fx-font-size: 10px; -fx-background-color: #1abc9c; -fx-text-fill: white; -fx-padding: 1 3; -fx-border-radius: 3;");
                taskLabel.setTooltip(new Tooltip(task.getTitle() + " (" + task.getTaskPhase() + ")"));
                cell.getChildren().add(taskLabel);
            });
            
        long taskCount = tasks.stream().filter(task -> {
                LocalDate startDate = task.getStartDate().toLocalDate();
                LocalDate endDate = task.getEndDate().toLocalDate();
                return (date.isEqual(startDate) || date.isAfter(startDate)) && 
                       (date.isEqual(endDate) || date.isBefore(endDate));
            }).count();
            
        if (taskCount > 3) {
            Label moreLabel = new Label("... " + (taskCount - 3) + " more");
            moreLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #34495e;");
            cell.getChildren().add(moreLabel);
        }

        return cell;
    }
}
