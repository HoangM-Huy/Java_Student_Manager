package server;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import common.Student;

public class StudentManager {
    private List<Student> students;
    private final Path dataDirectory = Paths.get("data", "students");

    public StudentManager() throws IOException {
        students = new ArrayList<>();

        Files.createDirectories(dataDirectory);

        loadStudents();
    }

    private void loadStudents() throws IOException {
        try (DirectoryStream<Path> files = Files.newDirectoryStream(dataDirectory, "*.dat")) {

            for (Path file : files) {
                try (ObjectInputStream input =
                        new ObjectInputStream(Files.newInputStream(file))) {

                    Student student = (Student) input.readObject();
                    students.add(student);

                } catch (ClassNotFoundException | ClassCastException e) {
                    System.err.println("Could not load student file: " + file);
                    e.printStackTrace();
                } catch (IOException e) {
                    System.err.println("Could not read student file: " + file);
                    e.printStackTrace();
                }
            }
        }
    }

    public synchronized boolean addStudent(Student student) {
        for (Student existing : students) {
            if (existing.getID().equals(student.getID())) {
                return false;
            }
        }

        students.add(student);
        return true;
    }

    public synchronized boolean updateStudent(Student student) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getID().equals(student.getID())) {
                students.set(i, student);
                return true;
            }
        }

        return false;
    }

    public synchronized boolean deleteStudent(String id) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getID().equals(id)) {
                students.remove(i);
                return true;
            }
        }

        return false;
    }

    public synchronized List<Student> getStudents() {
        return new ArrayList<>(students);
    }

    public synchronized List<Student> sortByID() {
        List<Student> sortedStudents = new ArrayList<>(students);

        sortedStudents.sort(Comparator.comparing(Student::getID));

        return sortedStudents;
    }

    public synchronized List<Student> sortByGPA() {
        List<Student> sortedStudents = new ArrayList<>(students);

        sortedStudents.sort(Comparator.comparingDouble(Student::getGPA));

        return sortedStudents;
    }
}