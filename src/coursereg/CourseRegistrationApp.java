package coursereg;

import coursereg.model.Student;
import coursereg.model.Course;
import coursereg.store.DataStore;

import java.util.List;
import java.util.Scanner;

public class CourseRegistrationApp {
    private static final Scanner sc = new Scanner(System.in);
    private static final DataStore store = DataStore.load();

    public static void main(String[] args) {
        System.out.println("=== Course Registration (Console, In-Memory) ===");
        loop: while (true) {
            printMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> addStudent();
                case "2" -> listStudents();
                case "3" -> addCourse();
                case "4" -> listCourses();
                case "5" -> enrollStudent();
                case "6" -> viewStudentEnrollments();
                case "7" -> viewCourseRoster();
                case "8" -> dropEnrollment();
                case "9" -> {
                    store.save(); // persist to data.ser
                    System.out.println("Exiting. Bye!");
                    break loop;
                }
                default -> System.out.println("Invalid option, try again.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n1. Add Student");
        System.out.println("2. List Students");
        System.out.println("3. Add Course");
        System.out.println("4. List Courses");
        System.out.println("5. Enroll Student to Course");
        System.out.println("6. View Student Enrollments");
        System.out.println("7. View Course Roster");
        System.out.println("8. Drop Enrollment");
        System.out.println("9. Save & Exit");
        System.out.print("Enter choice: ");
    }

    private static void addStudent() {
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Email: ");
        String email = sc.nextLine().trim();

        Student s = store.addStudent(name, email);
        if (s == null) {
            System.out.println("Failed: email already exists.");
        } else {
            System.out.println("Student created: " + s);
        }
    }

    private static void listStudents() {
        System.out.println("\n-- Students --");
        store.getAllStudents().forEach(System.out::println);
    }

    private static void addCourse() {
        System.out.print("Course code (CS101): ");
        String code = sc.nextLine().trim();
        System.out.print("Title: ");
        String title = sc.nextLine().trim();
        System.out.print("Capacity: ");
        int cap;
        try {
            cap = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException ex) {
            System.out.println("Invalid number. Aborting.");
            return;
        }
        Course c = store.addCourse(code, title, cap);
        if (c == null)
            System.out.println("Failed: course code already exists.");
        else
            System.out.println("Course created: " + c);
    }

    private static void listCourses() {
        System.out.println("\n-- Courses --");
        for (Course c : store.getAllCourses()) {
            long enrolled = store.getCourseEnrollmentCount(c.getId());
            System.out.printf("%s | Enrolled: %d%n", c, enrolled);
        }
    }

    private static void enrollStudent() {
        try {
            System.out.print("Student ID: ");
            int sid = Integer.parseInt(sc.nextLine().trim());
            System.out.print("Course ID: ");
            int cid = Integer.parseInt(sc.nextLine().trim());

            boolean result = store.enroll(sid, cid);
            if (result)
                System.out.println("Enrolled successfully.");
            else {
                // explain why: check existence and capacity
                if (store.getStudent(sid) == null)
                    System.out.println("No such student id.");
                else if (store.getCourse(cid) == null)
                    System.out.println("No such course id.");
                else {
                    long enrolled = store.getCourseEnrollmentCount(cid);
                    int cap = store.getCourse(cid).getCapacity();
                    if (enrolled >= cap)
                        System.out.println("Course full.");
                    else
                        System.out.println("Already enrolled or unknown error.");
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
    }

    private static void viewStudentEnrollments() {
        try {
            System.out.print("Student ID: ");
            int sid = Integer.parseInt(sc.nextLine().trim());
            if (store.getStudent(sid) == null) {
                System.out.println("No such student.");
                return;
            }
            List<Course> courses = store.getStudentCourses(sid);
            System.out.printf("Student %d enrolled in %d course(s):%n", sid, courses.size());
            courses.forEach(c -> System.out.println(c.toString()));
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
    }

    private static void viewCourseRoster() {
        try {
            System.out.print("Course ID: ");
            int cid = Integer.parseInt(sc.nextLine().trim());
            if (store.getCourse(cid) == null) {
                System.out.println("No such course.");
                return;
            }
            List<Student> students = store.getCourseStudents(cid);
            System.out.printf("Course %d has %d student(s):%n", cid, students.size());
            students.forEach(s -> System.out.println(s.toString()));
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
    }

    private static void dropEnrollment() {
        try {
            System.out.print("Student ID: ");
            int sid = Integer.parseInt(sc.nextLine().trim());
            System.out.print("Course ID: ");
            int cid = Integer.parseInt(sc.nextLine().trim());
            boolean removed = store.dropEnrollment(sid, cid);
            if (removed)
                System.out.println("Enrollment removed.");
            else
                System.out.println("No such enrollment found.");
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
    }
}