import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Data Access Object (DAO) for performing CRUD operations on the {@code students} table.
 * All database queries use {@link PreparedStatement} to prevent SQL injection.
 */
public class StudentDAO {

    private static final String INSERT_SQL = """
            INSERT INTO students (student_id, student_name, email, department, year_of_study, phone_number)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    private static final String SELECT_ALL_SQL = """
            SELECT student_id, student_name, email, department, year_of_study, phone_number, created_at, updated_at
            FROM students
            ORDER BY student_id ASC
            """;

    private static final String SELECT_BY_ID_SQL = """
            SELECT student_id, student_name, email, department, year_of_study, phone_number, created_at, updated_at
            FROM students
            WHERE student_id = ?
            """;

    private static final String UPDATE_SQL = """
            UPDATE students
            SET student_name = ?, email = ?, department = ?, year_of_study = ?, phone_number = ?
            WHERE student_id = ?
            """;

    private static final String DELETE_SQL = """
            DELETE FROM students
            WHERE student_id = ?
            """;

    private static final String EXISTS_BY_ID_SQL = """
            SELECT 1 FROM students WHERE student_id = ?
            """;

    private static final String EXISTS_BY_EMAIL_SQL = """
            SELECT 1 FROM students WHERE LOWER(email) = LOWER(?)
            """;

    private static final String EXISTS_BY_EMAIL_EXCLUDING_ID_SQL = """
            SELECT 1 FROM students WHERE LOWER(email) = LOWER(?) AND student_id <> ?
            """;

    private final DBConnection dbConnection;

    /**
     * Constructs a StudentDAO using the provided database connection manager.
     *
     * @param dbConnection connection manager instance
     */
    public StudentDAO(DBConnection dbConnection) {
        this.dbConnection = Objects.requireNonNull(dbConnection, "dbConnection must not be null");
    }

    /**
     * Inserts a new student record into the database.
     *
     * @param student student entity to insert
     * @return {@code true} if one row was inserted
     * @throws SQLException if a database error occurs
     */
    public boolean addStudent(Student student) throws SQLException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {
            ps.setString(1, student.getStudentId());
            ps.setString(2, student.getStudentName());
            ps.setString(3, student.getEmail());
            ps.setString(4, student.getDepartment());
            ps.setInt(5, student.getYearOfStudy());
            ps.setString(6, student.getPhoneNumber());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Retrieves all student records ordered by student ID.
     *
     * @return list of all students (empty list if none found)
     * @throws SQLException if a database error occurs
     */
    public List<Student> getAllStudents() throws SQLException {
        List<Student> students = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                students.add(mapRowToStudent(rs));
            }
        }
        return students;
    }

    /**
     * Finds a student record by its unique student ID.
     *
     * @param studentId student identifier to look up
     * @return an {@link Optional} containing the student if found, or empty otherwise
     * @throws SQLException if a database error occurs
     */
    public Optional<Student> getStudentById(String studentId) throws SQLException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID_SQL)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToStudent(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Updates an existing student record matched by student ID.
     *
     * @param student updated student details
     * @return {@code true} if an existing row was updated
     * @throws SQLException if a database error occurs
     */
    public boolean updateStudent(Student student) throws SQLException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_SQL)) {
            ps.setString(1, student.getStudentName());
            ps.setString(2, student.getEmail());
            ps.setString(3, student.getDepartment());
            ps.setInt(4, student.getYearOfStudy());
            ps.setString(5, student.getPhoneNumber());
            ps.setString(6, student.getStudentId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Deletes a student record by student ID.
     *
     * @param studentId identifier of the student to remove
     * @return {@code true} if a row was deleted
     * @throws SQLException if a database error occurs
     */
    public boolean deleteStudent(String studentId) throws SQLException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_SQL)) {
            ps.setString(1, studentId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Checks whether a student with the given ID exists.
     *
     * @param studentId student identifier
     * @return {@code true} if a matching record exists
     * @throws SQLException if a database error occurs
     */
    public boolean existsById(String studentId) throws SQLException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(EXISTS_BY_ID_SQL)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Checks whether an email address is already used by any student
     * (optionally excluding a specific student ID during updates).
     *
     * @param email            email address to check
     * @param excludeStudentId student ID to exclude, or {@code null} when checking for inserts
     * @return {@code true} if another record uses this email
     * @throws SQLException if a database error occurs
     */
    public boolean existsByEmail(String email, String excludeStudentId) throws SQLException {
        boolean excludeId = excludeStudentId != null && !excludeStudentId.isBlank();
        String sql = excludeId ? EXISTS_BY_EMAIL_EXCLUDING_ID_SQL : EXISTS_BY_EMAIL_SQL;

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            if (excludeId) {
                ps.setString(2, excludeStudentId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Tests underlying JDBC connectivity.
     *
     * @return {@code true} if database connection is healthy
     * @throws SQLException if connecting fails
     */
    public boolean testConnection() throws SQLException {
        return dbConnection.testConnection();
    }

    private Student mapRowToStudent(ResultSet rs) throws SQLException {
        return new Student(
                rs.getString("student_id"),
                rs.getString("student_name"),
                rs.getString("email"),
                rs.getString("department"),
                rs.getInt("year_of_study"),
                rs.getString("phone_number"),
                rs.getTimestamp("created_at"),
                rs.getTimestamp("updated_at"));
    }
}
