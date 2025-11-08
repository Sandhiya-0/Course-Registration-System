package coursereg.model;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class Enrollment implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int studentId;
    private final int courseId;
    private final LocalDateTime enrolledAt;

    public Enrollment(int studentId, int courseId) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.enrolledAt = LocalDateTime.now();
    }

    public int getStudentId() { return studentId; }
    public int getCourseId() { return courseId; }
    public LocalDateTime getEnrolledAt() { return enrolledAt; }

    @Override
    public String toString() {
        return String.format("Student[%d] -> Course[%d] at %s", studentId, courseId, enrolledAt);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Enrollment)) return false;
        Enrollment e = (Enrollment) o;
        return studentId == e.studentId && courseId == e.courseId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId, courseId);
    }
}
