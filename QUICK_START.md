# Quick Start Guide - Task Management System

## ✅ Problem Fixed

The **"JavaFX runtime components are missing"** error has been resolved!

## 🎉 New Feature: Calendar View!

The Task Management System now includes a powerful **Calendar View** that displays all tasks in an easy-to-read calendar format with role-based access control.

## 🚀 How to Run

```bash
cd /home/ubuntu/TaskManagementSystem_Updated
mvn javafx:run
```

Or use the run script:

```bash
./run.sh
```

## 🔑 Default Login

- **Username:** `admin`
- **Password:** `admin123`

## 📅 Using the Calendar View

1. Log in to the system
2. Click the **"Calendar"** button in the sidebar
3. View tasks displayed on the calendar with color-coded phases
4. Click any task to see detailed information
5. Use ← and → buttons to navigate between months

## 👥 Role-Based Access

- **Admins** see all employees' tasks
- **Employees** see only their own tasks
- **Leaders** see tasks for their team members

## ✨ Calendar Features

- Color-coded task cards by phase
- Priority indicators
- Today's date highlighted
- Task details on click
- Month navigation
- Hover effects

## 📚 Documentation

- **CALENDAR_FEATURE.md** - Detailed calendar feature documentation
- **README_SETUP.md** - Complete setup guide
- **README.md** - Main project documentation

## 🐛 Troubleshooting

### JavaFX Runtime Error

If you get "JavaFX runtime components are missing":
```bash
# Install JDK and Maven
sudo apt-get install openjdk-11-jdk maven
```

### Compilation Errors

```bash
# Clean and recompile
mvn clean compile
```

### Calendar Not Showing Tasks

1. Ensure tasks have valid start and end dates
2. Check that tasks are assigned to users
3. Verify the user role (admin sees all, employee sees only their own)

## 📦 Package Contents

```
TaskManagementSystem_Updated/
├── src/
│   └── main/java/com/taskmanagement/view/CalendarView.java  # NEW!
├── src/main/java/com/taskmanagement/view/MainDashboard.java # MODIFIED
├── pom.xml                                                  # Updated for Java 11
├── CALENDAR_FEATURE.md                                        # NEW!
├── README_SETUP.md
├── README.md
├── run.sh
└── run-direct.sh
```

## 🎯 What's New

✅ Added CalendarView with visual task display
✅ Implemented role-based access control
✅ Color-coded task phases and priorities
✅ Month navigation and date highlighting
✅ Task details popup on click
✅ Integrated into main dashboard

## ⚠️ Important Note

JavaFX applications require a **graphical environment** to display the UI. If you're running this on a server without a display:

- Use **X11 forwarding** when connecting via SSH: `ssh -X user@host`
- Or use **Xvfb**: `xvfb-run mvn javafx:run`
- Or run on a **local machine** with a desktop environment

## 📖 Need More Details?

See `README_SETUP.md` and `CALENDAR_FEATURE.md` for comprehensive documentation.

## 📞 Support

For questions or issues, refer to the documentation files included in this package.
