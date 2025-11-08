# Course Registration Console Project

This is a simple Java console application for managing student course registrations.

## Prerequisites
- Java Development Kit (JDK) 8 or higher
- VS Code or any Java IDE

## Project Structure
- `src/coursereg/` - Main application and core logic
- `src/coursereg/model/` - Data models (Student, Course, etc.)
- `src/coursereg/store/` - Data storage and persistence

## Setup & Compilation
1. Open a terminal in the project root directory.
2. Compile all Java files:
   ```sh
   javac src/coursereg/*.java src/coursereg/model/*.java src/coursereg/store/*.java
   ```

## Running the Application
1. Change directory to `src`:
   ```sh
   cd src
   ```
2. Run the application:
   ```sh
   java coursereg.CourseRegistrationApp
   ```

## Features
- Add students and courses
- List students and courses
- Enroll students in courses
- View student enrollments and course rosters
- Drop enrollments
- Save data to `data.ser`

## Notes
- All data is stored in-memory and persisted to `data.ser` on exit.
- To reset data, delete `src/data.ser` and restart the app.

## Troubleshooting
- Ensure all Java files are compiled before running.
- If you encounter errors, check for duplicate or missing files in the `src` directory.