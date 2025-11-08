package coursereg.store;

import coursereg.model.Student;
import coursereg.model.Course;
import coursereg.model.Enrollment;
import java.io.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Simple in-memory data store with optional serialization persistence.
 */
public class DataStore implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String DATA_FILE = "data.ser";

    // auto-increment counters
    private AtomicInteger studentCounter = new AtomicInteger(0);
    private AtomicInteger courseCounter = new AtomicInteger(0);

    // collections
    private final Map<Integer, Student> students = new HashMap<>();
    private final Map<Integer, Course> courses = new HashMap<>();
    private final Set<Enrollment> enrollments = new HashSet<>();

    // SINGLETON-ish load/save helpers
    public static DataStore load() {
        File f = new File(DATA_FILE);
        if (f.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
                Object obj = ois.readObject();
                if (obj instanceof DataStore) {
                    System.out.println("Loaded persisted data.");
                    return (DataStore) obj;
                }
            } catch (Exception ex) {
                System.out.println("Failed to load data.ser — starting fresh. (" + ex.getMessage() + ")");
            }
        }
        DataStore ds = new DataStore();
        ds.seedDefaults();
        return ds;
    }

    public void save() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(this);
            System.out.println("Data saved to " + DATA_FILE);
        } catch (IOException e) {
            System.out.println("Failed to save data: " + e.getMessage());
        }
    }

    // seed some sample courses
    private void seedDefaults() {
        addCourse(new Course(nextCourseId(), "CS101", "Intro to Computer Science", 50));
        addCourse(new Course(nextCourseId(), "CS102", "Data Structures", 40));
        addCourse(new Course(nextCourseId(), "CS201", "Databases", 35));
        addCourse(new Course(nextCourseId(), "CS301", "Operating Systems", 30));
    }

    // id utilities
    private int nextStudentId() {
        return studentCounter.incrementAndGet();
    }

    private int nextCourseId() {
        return courseCounter.incrementAndGet();
    }

    // STUDENTS
    public Student addStudent(String name, String email) {
        // unique email check
        boolean exists = students.values().stream()
                .anyMatch(s -> s.getEmail().equalsIgnoreCase(email));
        if (exists)
            return null;
        int id = nextStudentId();
        Student s = new Student(id, name, email);
        students.put(id, s);
        return s;
    }

    public Collection<Student> getAllStudents() {
        return students.values();
    }

    public Student getStudent(int id) {
        return students.get(id);
    }

    // COURSES
    public Course addCourse(Course course) {
        // ensure unique code (case-insensitive)
        boolean exists = courses.values().stream()
                .anyMatch(c -> c.getCode().equalsIgnoreCase(course.getCode()));
        if (exists)
            return null;
        courses.put(course.getId(), course);
        // ensure counter is updated
        courseCounter.updateAndGet(curr -> Math.max(curr, course.getId()));
        return course;
    }

    public Course addCourse(String code, String title, int capacity) {
        int id = nextCourseId();
        Course c = new Course(id, code, title, capacity);
        return addCourse(c);
    }

    public Collection<Course> getAllCourses() {
        return courses.values();
    }

    public Course getCourse(int id) {
        return courses.get(id);
    }

    // ENROLLMENTS
    public boolean enroll(int studentId, int courseId) {
        Student s = getStudent(studentId);
        Course c = getCourse(courseId);
        if (s == null || c == null)
            return false;

        // capacity check
        long enrolledCount = enrollments.stream()
                .filter(e -> e.getCourseId() == courseId)
                .count();
        if (enrolledCount >= c.getCapacity())
            return false;

        Enrollment e = new Enrollment(studentId, courseId);
        return enrollments.add(e); // returns false if already present
    }

    public boolean dropEnrollment(int studentId, int courseId) {
        Enrollment key = new Enrollment(studentId, courseId);
        return enrollments.remove(key);
    }

    public List<Course> getStudentCourses(int studentId) {
        Set<Integer> courseIds = enrollments.stream()
                .filter(e -> e.getStudentId() == studentId)
                .map(Enrollment::getCourseId)
                .collect(Collectors.toSet());
        return courseIds.stream().map(this::getCourse).filter(Objects::nonNull).collect(Collectors.toList());
    }

    public List<Student> getCourseStudents(int courseId) {
        Set<Integer> studentIds = enrollments.stream()
                .filter(e -> e.getCourseId() == courseId)
                .map(Enrollment::getStudentId)
                .collect(Collectors.toSet());
        return studentIds.stream().map(this::getStudent).filter(Objects::nonNull).collect(Collectors.toList());
    }

    // info helpers
    public long getCourseEnrollmentCount(int courseId) {
        return enrollments.stream().filter(e -> e.getCourseId() == courseId).count();
    }
}
