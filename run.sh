#!/bin/bash

# Clean and Compile the project
echo "Compiling project..."
mvn clean compile

# Check if compilation was successful
if [ $? -ne 0 ]; then
    echo "Compilation failed!"
    exit 1
fi

# 3. Run the application
echo "Launching Application..."
mvn exec:java -Dexec.mainClass="org.example.Main"