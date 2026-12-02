import java.sql.Timestamp;
import java.util.Objects;

/**
 * Model class representing a Student record in the database.
 */
public class Student {

    private String studentId;
    private String studentName;
    private String email;
    private String department;
    private int yearOfStudy;
    private String phoneNumber;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    /**
     * Default no-argument constructor.
     */
    public Student() {
    }

    /**
     * Creates a Student with core editable fields.
     *
     * @param studentId   unique student identifier
     * @param studentName full name of the student
     * @param email       unique email address
     * @param department  academic department
     * @param yearOfStudy current year of study (1 to 6)
     * @param phoneNumber contact phone number
     */
    public Student(String studentId, String studentName, String email,
                   String department, int yearOfStudy, String phoneNumber) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.email = email;
        this.department = department;
        this.yearOfStudy = yearOfStudy;
        this.phoneNumber = phoneNumber;
    }

    /**
     * Creates a Student including database audit timestamps.
     *
     * @param studentId   unique student identifier
     * @param studentName full name of the student
     * @param email       unique email address
     * @param department  academic department
     * @param yearOfStudy current year of study (1 to 6)
     * @param phoneNumber contact phone number
     * @param createdAt   record creation timestamp
     * @param updatedAt   record last update timestamp
     */
    public Student(String studentId, String studentName, String email,
                   String department, int yearOfStudy, String phoneNumber,
                   Timestamp createdAt, Timestamp updatedAt) {
        this(studentId, studentName, email, department, yearOfStudy, phoneNumber);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getYearOfStudy() {
        return yearOfStudy;
    }

    public void setYearOfStudy(int yearOfStudy) {
        this.yearOfStudy = yearOfStudy;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Student student)) {
            return false;
        }
        return Objects.equals(studentId, student.studentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId);
    }

    @Override
    public String toString() {
        return "Student{"
                + "studentId='" + studentId + '\''
                + ", studentName='" + studentName + '\''
                + ", email='" + email + '\''
                + ", department='" + department + '\''
                + ", yearOfStudy=" + yearOfStudy
                + ", phoneNumber='" + phoneNumber + '\''
                + '}';
    }
}
