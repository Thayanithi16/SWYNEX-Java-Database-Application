# SWYNEX-Java-Database-Application

**SWYNEX Technologies Internship – Task 3: Student Management System (Core Java + JDBC + MySQL + Maven)**

## Project Overview

`SWYNEX-Java-Database-Application` is a console-based **Student Management System** built with **Core Java**, **JDBC**, **MySQL**, and **Maven**. All project files are organized in a clean flat folder structure with zero nested subfolders, while still supporting full Maven builds, dependency management, and JUnit 5 testing.

All database operations use parameterized `PreparedStatement` queries to prevent SQL injection, handle connection failures and SQL exceptions gracefully, and validate user inputs before persisting data.

---

## Objectives

- Design and implement a modular, object-oriented Java database application.
- Connect Core Java to a MySQL database using JDBC (`mysql-connector-j`).
- Perform complete **CRUD** (Create, Read, Update, Delete) operations using `PreparedStatement`.
- Enforce data integrity with input validation, duplicate checks, and MySQL table constraints.
- Protect sensitive credentials using externalized configuration (`db.properties.example` + `.gitignore`).
- Package and verify the project using Apache Maven and JUnit 5.

---

## Technologies Used

| Component | Technology |
| :--- | :--- |
| Programming Language | Core Java (Java 17+) |
| Database | MySQL 8.0+ |
| Database Connectivity | JDBC (`com.mysql:mysql-connector-j:8.4.0`) |
| Build & Dependency Tool | Apache Maven |
| Testing Framework | JUnit 5 (`junit-jupiter:5.11.4`), H2 (MySQL mode for test scope) |
| IDE Compatibility | VS Code, IntelliJ IDEA, Eclipse |

---

## Features

1. **Add Student**
   - Captures Student ID, Student Name, Email, Department, Year of Study (1–6), and Phone Number.
   - Validates input formats, non-empty values, duplicate Student IDs, and duplicate email addresses.
2. **View & Search Students**
   - Displays all student records in a formatted ASCII table.
   - Searches for a specific student by Student ID and displays the result in table format.
3. **Update Student**
   - Looks up a student by ID and displays current details.
   - Allows updating individual fields (or pressing `Enter` to keep existing values) with full validation.
4. **Delete Student**
   - Looks up a student by ID, displays the record, and asks for explicit confirmation (`y/N`) before deletion.
5. **Database Connectivity & Security**
   - Startup and on-demand database connection verification (`Test Database Connection`).
   - Parameterized `PreparedStatement` queries across all DAO methods.
   - Externalized credentials via `db.properties` (excluded from Git) or environment variables.

---

## Folder Structure

All files reside directly inside `SWYNEX-Java-Database-Application/` with no nested subfolders:

```text
SWYNEX-Java-Database-Application/
├── .gitignore
├── DBConnection.java
├── Main.java
├── README.md
├── Student.java
├── StudentDAO.java
├── StudentManagementTest.java
├── StudentService.java
├── db.properties.example
├── pom.xml
└── schema.sql
```

---

## Database Setup Instructions

1. Ensure **MySQL Server** (8.0 or later) is installed and running on `localhost:3306`.
2. Execute the SQL setup script `schema.sql` using the MySQL CLI or MySQL Workbench:

   ```bash
   mysql -u root -p < schema.sql
   ```

   Or inside the MySQL shell:

   ```sql
   SOURCE schema.sql;
   ```

3. Verify the database and table were created:

   ```sql
   USE swynex_student_db;
   SHOW TABLES;
   DESCRIBE students;
   ```

---

## JDBC Connection Configuration

Never hardcode or commit real database passwords in source files.

### Option A: Using `db.properties` (Recommended for Local Development)

1. Copy `db.properties.example` to `db.properties` in the same folder.
2. Edit `db.properties` with your local MySQL credentials:

   ```properties
   db.url=jdbc:mysql://localhost:3306/swynex_student_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   db.username=root
   db.password=your_local_mysql_password
   ```

3. `db.properties` is listed in `.gitignore` and will not be uploaded to GitHub.

### Option B: Using Environment Variables

Set the following environment variables before running the application:

- **PowerShell:**
  ```powershell
  $env:SWYNEX_DB_URL="jdbc:mysql://localhost:3306/swynex_student_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
  $env:SWYNEX_DB_USER="root"
  $env:SWYNEX_DB_PASSWORD="your_local_mysql_password"
  ```
- **Bash / Linux / macOS:**
  ```bash
  export SWYNEX_DB_URL="jdbc:mysql://localhost:3306/swynex_student_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
  export SWYNEX_DB_USER="root"
  export SWYNEX_DB_PASSWORD="your_local_mysql_password"
  ```

---

## How to Compile and Run

### 1. Build and Run Tests

```bash
mvn test
```

### 2. Run the Console Application

```bash
mvn clean compile exec:java
```

### 3. Package as a JAR

```bash
mvn clean package
```

> **Note:** Before uploading the folder to GitHub, run `mvn clean` so `target/` and compiled `.class` files are removed.

---

## CRUD Operation Examples

### Main Menu

```text
================================================================================
              SWYNEX TECHNOLOGIES - STUDENT MANAGEMENT SYSTEM
                     Core Java | JDBC | MySQL | Maven
================================================================================
[OK] Connected to MySQL database successfully.

----------------------------------- MAIN MENU ----------------------------------
1. Add Student
2. View All Students
3. Search Student by ID
4. Update Student
5. Delete Student
6. Test Database Connection
0. Exit
--------------------------------------------------------------------------------
Enter your choice (0-6):
```

### 1. Add Student

```text
--- Add New Student ---
Student ID (e.g., SWY101): SWY101
Student Name: Aarav Sharma
Email Address: aarav.sharma@example.edu
Department: Computer Science
Year of Study (1-6): 2
Phone Number: 9876543210

[Success] Student added successfully with ID: SWY101
```

### 2. View All Students

```text
--- All Registered Students ---
+------------+--------------------+--------------------------+--------------------+------+----------------+
| Student ID | Name               | Email                    | Department         | Year | Phone          |
+------------+--------------------+--------------------------+--------------------+------+----------------+
| SWY101     | Aarav Sharma       | aarav.sharma@example.edu | Computer Science   | 2    | 9876543210     |
+------------+--------------------+--------------------------+--------------------+------+----------------+
Total records: 1
```

### 3. Search Student by ID

```text
--- Search Student by ID ---
Enter Student ID to search: SWY101
+------------+--------------------+--------------------------+--------------------+------+----------------+
| Student ID | Name               | Email                    | Department         | Year | Phone          |
+------------+--------------------+--------------------------+--------------------+------+----------------+
| SWY101     | Aarav Sharma       | aarav.sharma@example.edu | Computer Science   | 2    | 9876543210     |
+------------+--------------------+--------------------------+--------------------+------+----------------+
```

### 4. Update Student

```text
--- Update Student Details ---
Enter Student ID to update: SWY101
...
Enter new values (press Enter to keep the current value):
Student Name [Aarav Sharma]:
Email [aarav.sharma@example.edu]:
Department [Computer Science]: Data Science
Year of Study [2] (1-6): 3
Phone Number [9876543210]:

[Success] Student 'SWY101' updated successfully.
```

### 5. Delete Student

```text
--- Delete Student ---
Enter Student ID to delete: SWY101
...
Are you sure you want to delete this student? (y/N): y

[Success] Student 'SWY101' deleted successfully.
```

---

## Screenshots

Capture screenshots of your local MySQL terminal run and console output before submitting your internship repository.

---

## Learning Outcomes

- Implementing layered Java architecture (`Main` -> `StudentService` -> `StudentDAO` -> `DBConnection` -> MySQL).
- Writing secure SQL operations using JDBC `PreparedStatement` and `try-with-resources` connection management.
- Handling `SQLException`, constraint violations, invalid user input, and missing records cleanly.
- Externalizing database credentials safely for public GitHub repositories.
- Managing dependencies, builds, and automated JUnit 5 verification with Apache Maven.
