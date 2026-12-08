package common;
import java.io.Serializable;

public class Student implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private double gpa;
    private String address;
    private String notes;

    public Student(String id, String name, double gpa, String address, String notes) {
        this.id = id;
        this.name = name;
        this.gpa = gpa;
        this.address = address;
        this.notes = notes;
    }

    public String getID() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getGPA() {
        return gpa;
    }

    public String getAddress() {
        return address;
    }   

    public String getNotes() {
        return notes;
    }
}