#!/bin/bash
# Alternative method: Run with java command directly
# This requires JavaFX modules to be on the module path

cd "$(dirname "$0")"

# First, ensure the project is compiled
mvn compile -q

# Get JavaFX module path from Maven dependencies
JAVAFX_PATH=$(mvn dependency:build-classpath -Dmdep.outputFile=/dev/stdout -q | tr ':' '\n' | grep javafx | tr '\n' ':' | sed 's/:$//')

# Run with module path
java --module-path "$JAVAFX_PATH" \
     --add-modules javafx.controls,javafx.fxml \
     -cp "target/classes:$(mvn dependency:build-classpath -Dmdep.outputFile=/dev/stdout -q)" \
     com.taskmanagement.Main
