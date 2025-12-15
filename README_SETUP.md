# Task Management System - Setup Guide

## Problem: JavaFX Runtime Components Missing

The error "JavaFX runtime components are missing" occurs when JavaFX is not properly configured in the runtime environment. This is common with Java 11+ because JavaFX was removed from the standard JDK and must be added as a separate dependency.

## Solution Implemented

The following components have been installed and configured:

1. **OpenJDK 11 JDK** - Full Java Development Kit
2. **Apache Maven** - Build and dependency management tool
3. **JavaFX Dependencies** - Configured in `pom.xml` (already present)
4. **JavaFX Maven Plugin** - Configured to run the application with proper module paths

## How to Run the Application

### Method 1: Using Maven JavaFX Plugin (Recommended)

This is the simplest and most reliable method:

```bash
cd /home/ubuntu/TaskManagementSystem
mvn javafx:run
```

Or use the provided script:

```bash
cd /home/ubuntu/TaskManagementSystem
./run.sh
```

### Method 2: Using Direct Java Command

This method runs the application using the `java` command with explicit module paths:

```bash
cd /home/ubuntu/TaskManagementSystem
./run-direct.sh
```

## Default Login Credentials

When you run the application for the first time, a default admin user is created:

- **Username:** `admin`
- **Password:** `admin123`

## Project Structure

```
TaskManagementSystem/
├── src/
│   └── main/
│       └── java/
│           └── com/taskmanagement/
│               ├── Main.java              # Application entry point
│               ├── model/                 # Data models
│               ├── view/                  # JavaFX views
│               └── util/                  # Utility classes
├── pom.xml                                # Maven configuration
├── run.sh                                 # Run script (Maven method)
└── run-direct.sh                          # Run script (Direct Java method)
```

## Maven Commands

- **Compile the project:**
  ```bash
  mvn compile
  ```

- **Clean and rebuild:**
  ```bash
  mvn clean compile
  ```

- **Run the application:**
  ```bash
  mvn javafx:run
  ```

- **Package as JAR:**
  ```bash
  mvn package
  ```

## Important Notes

1. **GUI Environment Required:** JavaFX applications require a graphical environment. In a headless server environment, you'll need to configure X11 forwarding or use a virtual display (Xvfb).

2. **Data Storage:** The application uses file-based storage. Data files will be created in the project directory when you use the application.

3. **JavaFX Module Path:** The JavaFX Maven Plugin automatically handles the module path configuration, which is why Method 1 is recommended.

## Troubleshooting

### If you still get JavaFX errors:

1. Verify Java version:
   ```bash
   java -version
   javac -version
   ```

2. Verify Maven version:
   ```bash
   mvn -version
   ```

3. Clean and recompile:
   ```bash
   mvn clean compile
   ```

4. Check if JavaFX dependencies are downloaded:
   ```bash
   ls ~/.m2/repository/org/openjfx/
   ```

### If running in a headless environment:

The application cannot display a GUI without a display server. You have these options:

1. **Use X11 Forwarding** (if connecting via SSH):
   ```bash
   ssh -X user@host
   ```

2. **Use Xvfb** (virtual framebuffer):
   ```bash
   sudo apt-get install xvfb
   xvfb-run mvn javafx:run
   ```

3. **Run on a local machine** with a graphical environment

## System Requirements

- **Java:** OpenJDK 11 or higher
- **Maven:** 3.6.0 or higher
- **Display:** X11 or similar graphical environment
- **OS:** Linux, macOS, or Windows

## Additional Resources

- [JavaFX Documentation](https://openjfx.io/)
- [Maven JavaFX Plugin](https://github.com/openjfx/javafx-maven-plugin)
- [OpenJFX Getting Started](https://openjfx.io/openjfx-docs/)
