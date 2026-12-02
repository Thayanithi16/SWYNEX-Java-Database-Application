# SWYNEX Java Database Application

A console-based Java application connected to a **MySQL** relational database using **JDBC**, built for Task 3 of the SWYNEX Java Developer Internship.

## Features
- **Full CRUD Operations:** Create, Read, Update, and Delete student records.
- **Prepared Statements:** Protects against SQL injection.
- **Input Validation & Error Handling:** Handles empty fields, invalid email formats, duplicate entries, non-numeric IDs, and SQL connection errors.

## Setup & Execution
1. Run `schema.sql` in MySQL to create the database and `students` table.
2. Configure your database credentials in `db.properties` (using `db.properties.example` as a template).
3. Build and run with Maven:
   ```bash
   mvn clean compile exec:java
