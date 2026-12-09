package server;
import common.Student;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class StudentManager {
    private List<Student> students;
    private final Path dataDirectory = Paths.get("data", "students");
    private final Path imageDirectory = Paths.get("data", "students", "images");

    public StudentManager() throws IOException {
        students = new ArrayList<>();

        Files.createDirectories(dataDirectory);
        Files.createDirectories(imageDirectory);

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

    private void saveStudent(Student student) throws IOException {
        Path filePath = dataDirectory.resolve(student.getID() + ".dat");

        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(filePath))) {
            output.writeObject(student);
        }
    }

    public synchronized boolean addStudent(Student student) throws IOException {
        if (student == null || !isValidID(student.getID())) {
            return false;
        }
        for (Student existing : students) {
            if (existing.getID().equals(student.getID())) {
                return false;
            }
        }

        saveStudent(student);
        students.add(student);

        return true;
    }

    public synchronized boolean updateStudent(Student student) throws IOException {
        if (student == null || !isValidID(student.getID())) {
            return false;
        }
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getID().equals(student.getID())) {
                saveStudent(student);
                students.set(i, student);

                return true;
            }
        }

        return false;
    }

    public synchronized boolean deleteStudent(String id) throws IOException {
        if (!isValidID(id)) {
            return false;
        }
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getID().equals(id)) {
                Path filePath = dataDirectory.resolve(id + ".dat");

                Files.deleteIfExists(filePath);

                Path imagePath = imageDirectory.resolve(id + ".img");
                Files.deleteIfExists(imagePath);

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

    private boolean isValidID(String id) {
        return id != null && id.matches("[a-zA-Z0-9_-]+");
    }

    public synchronized Student getStudentByID(String id) {
        if (!isValidID(id)) {
            return null;
        }

        for (Student student : students) {
            if (student.getID().equals(id)) {
                return student;
            }
        }

        return null;
    }

    public synchronized boolean saveImage(String id, byte[] imageData) throws IOException {
        if (!isValidID(id) || imageData == null) {
            return false;
        }

        Path imagePath = imageDirectory.resolve(id + ".img");
        Files.write(imagePath, imageData);

        return true;
    }

    public synchronized byte[] getImage(String id) throws IOException {
        if (!isValidID(id)) {
            return null;
        }

        Path imagePath = imageDirectory.resolve(id + ".img");

        if (!Files.exists(imagePath)) {
            return null;
        }

        return Files.readAllBytes(imagePath);
    }
}