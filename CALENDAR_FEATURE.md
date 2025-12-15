# Calendar View Feature

## Overview

The Calendar View is a new feature added to the Task Management System that provides a visual representation of tasks across a monthly calendar. It displays tasks with their phases, priorities, and date ranges, with role-based access control.

## Key Features

### 1. Role-Based Access Control

The calendar intelligently filters tasks based on the logged-in user's role:

- **Administrators (ADMIN):** Can see all tasks assigned to all employees
- **Employees (EMPLOYEE):** Can only see their own tasks
- **Leaders (LEADER):** Can see tasks assigned to their team members

### 2. Visual Task Display

Each task is displayed as a color-coded card on the calendar:

- **Phase Colors:**
  - PENDING: Light Blue
  - UNDER_WORK: Orange
  - TEST: Yellow
  - EVALUATION: Purple
  - COMPLETED: Green
  - CANCELED: Red

- **Priority Indicators:**
  - LOW: Light Green
  - MEDIUM: Yellow
  - HIGH: Orange
  - CRITICAL: Red

### 3. Task Details

Clicking on any task card displays detailed information:
- Task code
- Title
- Phase
- Priority
- Start and end dates
- Estimated hours

### 4. Navigation

- **Month Navigation:** Previous and next month buttons
- **Today Highlight:** Current date is highlighted in yellow
- **Hover Effects:** Task cards show enhanced borders on hover

## How to Use

### Accessing the Calendar

1. Log in to the Task Management System
2. From the main dashboard, click the **"Calendar"** button in the sidebar
3. The calendar view will open in a new window

### Viewing Tasks

- Tasks spanning multiple days appear on each day in their date range
- Color-coded cards make it easy to identify task phases at a glance
- Click any task to see detailed information

### Navigation

- Use the **←** and **→** buttons to navigate between months
- The current month and year are displayed at the top
- Today's date is highlighted with a yellow background

## Technical Implementation

### Files Created/Modified

1. **CalendarView.java** - New view class implementing the calendar UI
2. **MainDashboard.java** - Modified to add calendar button and navigation

### Key Methods

- `getFilteredTasks()` - Filters tasks based on user role
- `createDayCell()` - Creates individual day cells with task cards
- `createTaskCard()` - Generates color-coded task display cards
- `isTaskOnDate()` - Determines if a task spans a specific date

### Data Model Integration

The calendar integrates with the existing data model:
- **Task** - Contains phase, priority, start/end dates
- **User** - Contains role information for access control
- **SessionManager** - Tracks current user for role-based filtering
- **FileManager** - Loads task data from JSON files

## Configuration

### Java Version

The application now uses **Java 11** (updated from Java 20) for compatibility with the sandbox environment.

### Dependencies

- JavaFX 11.0.2
- Gson 2.8.9
- BCrypt 0.4

## Testing

### Test Cases

1. **Admin View:** Verify admin can see all tasks
2. **Employee View:** Verify employee only sees their own tasks
3. **Task Display:** Check tasks appear on correct dates
4. **Color Coding:** Verify phase and priority colors are correct
5. **Task Details:** Test click functionality shows task information
6. **Navigation:** Test month navigation works correctly

### How to Test

```bash
# Compile the project
cd TaskManagementSystem_Updated
mvn clean compile

# Run the application
mvn javafx:run

# Log in as admin (username: admin, password: admin123)
# Click "Calendar" button in sidebar
# Verify all tasks are displayed

# Log out and log in as employee
# Click "Calendar" button
# Verify only employee's tasks are displayed
```

## Troubleshooting

### Calendar Doesn't Show Tasks

1. Check if tasks have valid start and end dates
2. Verify the user has tasks assigned
3. Check the date range in the calendar

### Color Display Issues

1. Ensure JavaFX is properly configured
2. Check that the CSS styling is being applied
3. Verify the color mappings in the code

### Role-Based Filtering Not Working

1. Verify the user's role is correctly set in the database
2. Check that SessionManager is tracking the current user
3. Ensure the `getFilteredTasks()` method is being called

## Future Enhancements

- Add task creation directly from calendar
- Implement drag-and-drop to reschedule tasks
- Add week and day view options
- Include task filters (by phase, priority, project)
- Add event notifications for upcoming tasks
- Export calendar to PDF or image

## Screenshots

*Note: Screenshots will be captured during actual testing*

## Support

For issues or questions about the Calendar View feature, please refer to:
- Main README.md for general project information
- SessionManager.java for role-based access logic
- CalendarView.java for implementation details
