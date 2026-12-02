import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Automated unit and JDBC integration tests for the Student Management System.
 * Uses an H2 in-memory database configured in MySQL compatibility mode to execute
 * real PreparedStatement SQL queries against the schema.
 */
class StudentManagementTest {

    private static final String TEST_DB_URL =
            "jdbc:h2:mem:swynex_student_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
    private static final String TEST_DB_USER = "sa";
    private static final String TEST_DB_PASSWORD = "";

    private static DBConnection dbConnection;
    private StudentService studentService;

    @BeforeAll
    static void initSchema() throws SQLException {
        dbConnection = new DBConnection(TEST_DB_URL, TEST_DB_USER, TEST_DB_PASSWORD);
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS students (
                        student_id    VARCHAR(20)  NOT NULL,
                        student_name  VARCHAR(100) NOT NULL,
                        email         VARCHAR(120) NOT NULL,
                        department    VARCHAR(80)  NOT NULL,
                        year_of_study TINYINT      NOT NULL,
                        phone_number  VARCHAR(20)  NOT NULL,
                        created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        PRIMARY KEY (student_id),
                        CONSTRAINT uq_students_email UNIQUE (email),
                        CONSTRAINT chk_students_year CHECK (year_of_study BETWEEN 1 AND 6)
                    )
                    """);
        }
    }

    @BeforeEach
    void resetData() throws SQLException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM students")) {
            ps.executeUpdate();
        }
        StudentDAO studentDAO = new StudentDAO(dbConnection);
        studentService = new StudentService(studentDAO);
    }

    @Test
    void verifyDatabaseConnectionSucceeds() throws SQLException {
        assertTrue(studentService.verifyDatabaseConnection());
    }

    @Test
    void crudOperationsWorkEndToEnd() throws SQLException {
        Student s1 = new Student("SWY101", "Aarav Sharma", "Aarav.Sharma@Example.EDU",
                "Computer Science", 2, "9876543210");
        Student s2 = new Student("SWY102", "Priya Nair", "priya.nair@example.edu",
                "Information Technology", 3, "+91 9876501234");

        // Create
        studentService.addStudent(s1);
        studentService.addStudent(s2);

        // Read all
        List<Student> all = studentService.getAllStudents();
        assertEquals(2, all.size());
        assertEquals("SWY101", all.get(0).getStudentId());
        assertEquals("aarav.sharma@example.edu", all.get(0).getEmail());

        // Search by ID
        Optional<Student> found = studentService.findStudentById("SWY102");
        assertTrue(found.isPresent());
        assertEquals("Priya Nair", found.get().getStudentName());

        // Update (keeping own email should succeed)
        Student updated = new Student("SWY101", "Aarav R. Sharma", "aarav.sharma@example.edu",
                "Data Science", 3, "9988776655");
        studentService.updateStudent(updated);

        Student afterUpdate = studentService.findStudentById("SWY101").orElseThrow();
        assertEquals("Aarav R. Sharma", afterUpdate.getStudentName());
        assertEquals("Data Science", afterUpdate.getDepartment());
        assertEquals(3, afterUpdate.getYearOfStudy());
        assertEquals("9988776655", afterUpdate.getPhoneNumber());

        // Delete
        studentService.deleteStudent("SWY101");
        assertTrue(studentService.findStudentById("SWY101").isEmpty());
        assertEquals(1, studentService.getAllStudents().size());
    }

    @Test
    void rejectsDuplicateIdAndDuplicateEmail() throws SQLException {
        studentService.addStudent(new Student(
                "SWY201", "Karthik Raj", "karthik@example.com", "ECE", 1, "9123456780"));
        studentService.addStudent(new Student(
                "SWY202", "Meera Iyer", "meera@example.com", "CSE", 2, "9123456781"));

        // Duplicate student ID
        assertThrows(IllegalArgumentException.class, () -> studentService.addStudent(new Student(
                "SWY201", "Another Student", "unique@example.com", "IT", 1, "9123456782")));

        // Duplicate email (case-insensitive) on add
        assertThrows(IllegalArgumentException.class, () -> studentService.addStudent(new Student(
                "SWY203", "Duplicate Email", "KARTHIK@EXAMPLE.COM", "IT", 1, "9123456783")));

        // Duplicate email belonging to another student on update
        assertThrows(IllegalArgumentException.class, () -> studentService.updateStudent(new Student(
                "SWY202", "Meera Iyer", "karthik@example.com", "CSE", 2, "9123456781")));
    }

    @Test
    void rejectsMissingRecordsAndInvalidInputs() {
        // Missing records
        assertThrows(IllegalArgumentException.class, () -> studentService.updateStudent(
                new Student("SWY999", "Ghost User", "ghost@example.com", "CSE", 2, "9876543210")));
        assertThrows(IllegalArgumentException.class, () -> studentService.deleteStudent("SWY999"));

        // Empty / invalid IDs
        assertThrows(IllegalArgumentException.class, () -> studentService.findStudentById(""));
        assertThrows(IllegalArgumentException.class, () -> studentService.findStudentById("0"));
        assertThrows(IllegalArgumentException.class, () -> studentService.findStudentById("BAD ID!"));

        // Empty / invalid student fields
        assertThrows(IllegalArgumentException.class, () -> studentService.addStudent(
                new Student("SWY301", "", "valid@example.com", "CSE", 2, "9876543210")));
        assertThrows(IllegalArgumentException.class, () -> studentService.addStudent(
                new Student("SWY301", "Valid Name", "invalid-email", "CSE", 2, "9876543210")));
        assertThrows(IllegalArgumentException.class, () -> studentService.addStudent(
                new Student("SWY301", "Valid Name", "valid@example.com", "", 2, "9876543210")));
        assertThrows(IllegalArgumentException.class, () -> studentService.addStudent(
                new Student("SWY301", "Valid Name", "valid@example.com", "CSE", 0, "9876543210")));
        assertThrows(IllegalArgumentException.class, () -> studentService.addStudent(
                new Student("SWY301", "Valid Name", "valid@example.com", "CSE", 7, "9876543210")));
        assertThrows(IllegalArgumentException.class, () -> studentService.addStudent(
                new Student("SWY301", "Valid Name", "valid@example.com", "CSE", 2, "12345")));
    }

    @Test
    void handlesConnectionFailuresSafelyWithoutExposingPassword() {
        String secret = "SuperSecretPassword123!";
        DBConnection failingConnection = new DBConnection(
                "jdbc:mysql://127.0.0.1:39999/nonexistent?connectTimeout=500",
                "testuser",
                secret);

        SQLException thrown = assertThrows(SQLException.class, failingConnection::getConnection);
        assertFalse(thrown.getMessage().contains(secret),
                "Exception message must never expose the database password.");

        DBConnection placeholderConnection = new DBConnection(
                "jdbc:mysql://localhost:3306/swynex_student_db",
                "your_mysql_username",
                "your_mysql_password");
        assertThrows(SQLException.class, placeholderConnection::getConnection);
    }

    @Test
    void consoleMenuFlowSupportsCrudAndDeleteConfirmation() throws SQLException {
        String simulatedInput = String.join(System.lineSeparator(),
                "1", "SWY501", "Divya Menon", "divya@example.com", "Computer Science", "2", "9876543210",
                "2",
                "3", "SWY501",
                "4", "SWY501", "", "", "Artificial Intelligence", "3", "",
                "5", "SWY501", "n",
                "5", "SWY501", "y",
                "6",
                "0"
        ) + System.lineSeparator();

        PrintStream originalOut = System.out;
        ByteArrayOutputStream outputCapture = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(outputCapture, true, StandardCharsets.UTF_8));
            Scanner scanner = new Scanner(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));
            Main app = new Main(studentService, scanner);
            assertDoesNotThrow(app::run);
        } finally {
            System.setOut(originalOut);
        }

        String consoleOutput = outputCapture.toString(StandardCharsets.UTF_8);
        assertTrue(consoleOutput.contains("Student added successfully with ID: SWY501"));
        assertTrue(consoleOutput.contains("Divya Menon"));
        assertTrue(consoleOutput.contains("Student 'SWY501' updated successfully."));
        assertTrue(consoleOutput.contains("Deletion cancelled."));
        assertTrue(consoleOutput.contains("Student 'SWY501' deleted successfully."));
        assertTrue(consoleOutput.contains("Database connection is active and valid."));
        assertTrue(studentService.findStudentById("SWY501").isEmpty());
    }
}
