import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Service layer responsible for input validation, duplicate detection,
 * and coordinating student business operations with {@link StudentDAO}.
 */
public class StudentService {

    private static final Pattern STUDENT_ID_PATTERN = Pattern.compile("^[A-Za-z0-9][A-Za-z0-9_-]{0,19}$");
    private static final Pattern ALL_ZEROS_PATTERN = Pattern.compile("^0+$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z][A-Za-z .'-]{1,99}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern DEPARTMENT_PATTERN = Pattern.compile("^[A-Za-z0-9 &().,-]{2,80}$");
    private static final Pattern PHONE_CHAR_PATTERN = Pattern.compile("^\\+?[0-9\\s-]{7,20}$");

    private static final int MIN_YEAR = 1;
    private static final int MAX_YEAR = 6;
    private static final int MIN_PHONE_DIGITS = 10;
    private static final int MAX_PHONE_DIGITS = 15;

    private final StudentDAO studentDAO;

    /**
     * Constructs a StudentService backed by the given {@link StudentDAO}.
     *
     * @param studentDAO data access object for student persistence
     */
    public StudentService(StudentDAO studentDAO) {
        this.studentDAO = Objects.requireNonNull(studentDAO, "studentDAO must not be null");
    }

    /**
     * Validates and registers a new student in the database.
     *
     * @param student student details to persist
     * @throws IllegalArgumentException if validation fails or ID/email already exists
     * @throws SQLException             if a database error occurs
     */
    public void addStudent(Student student) throws SQLException {
        Student normalized = validateAndNormalizeStudent(student);

        if (studentDAO.existsById(normalized.getStudentId())) {
            throw new IllegalArgumentException(
                    "A student with ID '" + normalized.getStudentId() + "' already exists.");
        }
        if (studentDAO.existsByEmail(normalized.getEmail(), null)) {
            throw new IllegalArgumentException(
                    "Email '" + normalized.getEmail() + "' is already registered to another student.");
        }

        try {
            boolean inserted = studentDAO.addStudent(normalized);
            if (!inserted) {
                throw new SQLException("Failed to insert student record into the database.");
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new IllegalArgumentException(
                    "Duplicate student ID or email detected by database constraint.", ex);
        }
    }

    /**
     * Returns all stored students.
     *
     * @return list of all student records
     * @throws SQLException if a database error occurs
     */
    public List<Student> getAllStudents() throws SQLException {
        return studentDAO.getAllStudents();
    }

    /**
     * Searches for a student by ID after validating the ID format.
     *
     * @param studentId student ID to search
     * @return {@link Optional} containing the student if found
     * @throws IllegalArgumentException if the student ID is empty or malformed
     * @throws SQLException             if a database error occurs
     */
    public Optional<Student> findStudentById(String studentId) throws SQLException {
        String validId = validateStudentId(studentId);
        return studentDAO.getStudentById(validId);
    }

    /**
     * Validates and updates an existing student record.
     *
     * @param student updated student information
     * @throws IllegalArgumentException if validation fails, student does not exist, or email conflicts
     * @throws SQLException             if a database error occurs
     */
    public void updateStudent(Student student) throws SQLException {
        Student normalized = validateAndNormalizeStudent(student);

        if (!studentDAO.existsById(normalized.getStudentId())) {
            throw new IllegalArgumentException(
                    "No student found with ID '" + normalized.getStudentId() + "'.");
        }
        if (studentDAO.existsByEmail(normalized.getEmail(), normalized.getStudentId())) {
            throw new IllegalArgumentException(
                    "Email '" + normalized.getEmail() + "' is already registered to another student.");
        }

        try {
            boolean updated = studentDAO.updateStudent(normalized);
            if (!updated) {
                throw new IllegalArgumentException(
                        "Student '" + normalized.getStudentId() + "' could not be updated because it no longer exists.");
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new IllegalArgumentException(
                    "Email '" + normalized.getEmail() + "' conflicts with an existing student record.", ex);
        }
    }

    /**
     * Deletes a student record by ID if it exists.
     *
     * @param studentId identifier of the student to delete
     * @throws IllegalArgumentException if the ID is invalid or no matching student exists
     * @throws SQLException             if a database error occurs
     */
    public void deleteStudent(String studentId) throws SQLException {
        String validId = validateStudentId(studentId);

        if (!studentDAO.existsById(validId)) {
            throw new IllegalArgumentException("No student found with ID '" + validId + "'.");
        }

        boolean deleted = studentDAO.deleteStudent(validId);
        if (!deleted) {
            throw new IllegalArgumentException("Student '" + validId + "' could not be deleted.");
        }
    }

    /**
     * Verifies database connectivity.
     *
     * @return {@code true} if the connection is valid
     * @throws SQLException if connecting fails
     */
    public boolean verifyDatabaseConnection() throws SQLException {
        return studentDAO.testConnection();
    }

    /**
     * Validates and normalizes a {@link Student} object.
     *
     * @param student student input to validate
     * @return a normalized copy of the validated student
     */
    public Student validateAndNormalizeStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student details must not be null.");
        }
        return new Student(
                validateStudentId(student.getStudentId()),
                validateStudentName(student.getStudentName()),
                validateEmail(student.getEmail()),
                validateDepartment(student.getDepartment()),
                validateYearOfStudy(student.getYearOfStudy()),
                validatePhoneNumber(student.getPhoneNumber()));
    }

    public String validateStudentId(String studentId) {
        String trimmed = requireNonBlank(studentId, "Student ID");
        if (!STUDENT_ID_PATTERN.matcher(trimmed).matches() || ALL_ZEROS_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException(
                    "Invalid Student ID. Use 1-20 alphanumeric characters (hyphens/underscores allowed after first character, cannot be 0).");
        }
        return trimmed;
    }

    public String validateStudentName(String studentName) {
        String trimmed = requireNonBlank(studentName, "Student Name");
        if (!NAME_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException(
                    "Invalid Student Name. Must be 2-100 characters and start with a letter (letters, spaces, ., ', - allowed).");
        }
        return trimmed;
    }

    public String validateEmail(String email) {
        String trimmed = requireNonBlank(email, "Email").toLowerCase(Locale.ROOT);
        if (trimmed.length() > 120 || !EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("Invalid Email format (example: student@example.com).");
        }
        return trimmed;
    }

    public String validateDepartment(String department) {
        String trimmed = requireNonBlank(department, "Department");
        if (!DEPARTMENT_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException(
                    "Invalid Department. Must be 2-80 characters using valid department text.");
        }
        return trimmed;
    }

    public int validateYearOfStudy(int yearOfStudy) {
        if (yearOfStudy < MIN_YEAR || yearOfStudy > MAX_YEAR) {
            throw new IllegalArgumentException(
                    "Invalid Year of Study. Must be between " + MIN_YEAR + " and " + MAX_YEAR + ".");
        }
        return yearOfStudy;
    }

    public String validatePhoneNumber(String phoneNumber) {
        String trimmed = requireNonBlank(phoneNumber, "Phone Number");
        if (!PHONE_CHAR_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException(
                    "Invalid Phone Number. Use digits, spaces, hyphens, or an optional leading '+'.");
        }
        String digitsOnly = trimmed.replaceAll("[^0-9]", "");
        if (digitsOnly.length() < MIN_PHONE_DIGITS || digitsOnly.length() > MAX_PHONE_DIGITS) {
            throw new IllegalArgumentException(
                    "Invalid Phone Number. Must contain between " + MIN_PHONE_DIGITS
                            + " and " + MAX_PHONE_DIGITS + " digits.");
        }
        return trimmed;
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be empty.");
        }
        return value.trim();
    }
}
