#!/bin/bash
# Test script for Calendar View

cd /home/ubuntu/TaskManagementSystem_Updated

# Run the application
mvn javafx:run > /tmp/calendar-test.log 2>&1 &

# Wait a bit
sleep 3

# Check if Java process is running
ps aux | grep -i "java.*taskmanagement" | grep -v grep

# Kill the process
pkill -f "javafx:run"
sleep 1

# Check logs
echo "=== Application Logs ==="
cat /tmp/calendar-test.log | tail -20
