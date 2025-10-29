import java.sql.*;
import java.util.*;

// Model Class
class Student {
    int studentID;
    String name, department;
    double marks;

    public Student(int studentID, String name, String department, double marks) {
        this.studentID = studentID;
        this.name = name;
        this.department = department;
        this.marks = marks;
    }
}

// View Class
class StudentView {
    Scanner scanner = new Scanner(System.in);
    void displayMenu() {
        System.out.println("\n1. Add Student\n2. View Students\n3. Update Student\n4. Delete Student\n5. Exit");
    }
    String getInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }
    Student getStudentDetails() {
        int id = Integer.parseInt(getInput("Enter Student ID: "));
        String name = getInput("Enter Name: ");
        String dept = getInput("Enter Department: ");
        double marks = Double.parseDouble(getInput("Enter Marks: "));
        return new Student(id, name, dept, marks);
    }
    void displayStudent(Student s) {
        System.out.println("ID: " + s.studentID + ", Name: " + s.name + ", Dept: " + s.department + ", Marks: " + s.marks);
    }
    void displayAll(List<Student> students) {
        for (Student s : students)
            displayStudent(s);
    }
}

// Controller Class
class StudentController {
    Connection conn;

    public StudentController() {
        try {
            // Load driver, adjust URL, user, password
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/yourdb", "root", "password");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void addStudent(Student s) throws SQLException {
        String sql = "INSERT INTO Student (StudentID, Name, Department, Marks) VALUES (?, ?, ?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, s.studentID);
        ps.setString(2, s.name);
        ps.setString(3, s.department);
        ps.setDouble(4, s.marks);
        ps.executeUpdate();
    }

    List<Student> getAllStudents() throws SQLException {
        List<Student> list = new ArrayList<>();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM Student");
        while (rs.next()) {
            list.add(new Student(
                rs.getInt("StudentID"),
                rs.getString("Name"),
                rs.getString("Department"),
                rs.getDouble("Marks")
            ));
        }
        return list;
    }

    void updateStudent(Student s) throws SQLException {
        String sql = "UPDATE Student SET Name=?, Department=?, Marks=? WHERE StudentID=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, s.name);
        ps.setString(2, s.department);
        ps.setDouble(3, s.marks);
        ps.setInt(4, s.studentID);
        ps.executeUpdate();
    }

    void deleteStudent(int id) throws SQLException {
        String sql = "DELETE FROM Student WHERE StudentID=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, id);
        ps.executeUpdate();
    }

    void close() throws SQLException {
        conn.close();
    }
}

// Main Application
public class JDBC_Application {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        StudentView view = new StudentView();
        StudentController controller = new StudentController();

        while (true) {
            view.displayMenu();
            String choice = scanner.nextLine();
            try {
                switch (choice) {
                    case "1":
                        Student s = view.getStudentDetails();
                        controller.addStudent(s);
                        System.out.println("Student added.");
                        break;
                    case "2":
                        List<Student> students = controller.getAllStudents();
                        view.displayAll(students);
                        break;
                    case "3":
                        Student s2 = view.getStudentDetails();
                        controller.updateStudent(s2);
                        System.out.println("Student updated.");
                        break;
                    case "4":
                        int id = Integer.parseInt(view.getInput("Enter Student ID to delete: "));
                        controller.deleteStudent(id);
                        System.out.println("Student deleted.");
                        break;
                    case "5":
                        controller.close();
                        System.out.println("Exiting...");
                        System.exit(0);
                    default:
                        System.out.println("Invalid choice");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
