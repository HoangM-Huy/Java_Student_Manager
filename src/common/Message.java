package common;
import java.io.Serializable;
import java.util.List;

public class Message implements Serializable {
    private static final long serialVersionUID = 1L;
    private MessageType type;
    private Student student;
    private List<Student> students;
    private String message;

    public Message(MessageType type, Student student, List<Student> students, String message) {
        this.type = type;
        this.student = student;
        this.students = students;
        this.message = message;
    }

    public MessageType getType() {
        return type;
    }

    public Student getStudent() {
        return student;
    }

    public List<Student> getStudents() {
        return students;
    }

    public String getMessage() {
        return message;
    }
}