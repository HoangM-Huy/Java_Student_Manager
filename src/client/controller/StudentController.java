package client.controller;

import java.io.IOException;
import java.util.List;

import client.network.StudentClient;
import client.view.StudentManagementFrame;
import common.Student;

public class StudentController {

    private StudentClient studentClient;
    private StudentManagementFrame view;

    public StudentController(StudentClient studentClient, StudentManagementFrame view) {
        this.studentClient = studentClient;
        this.view = view;
    }

    public void loadStudents(String sortOption) {
        try {
            List<Student> students = studentClient.getStudents(sortOption);

            if (students != null) {
                view.displayStudents(students);
            } else {
                view.showMessage("Failed to retrieve students.");
            }

        } catch (IOException | ClassNotFoundException e) {
            view.showMessage("Connection error: " + e.getMessage());
        }
    }

    public void addStudent(Student student) {
        try {
            boolean added = studentClient.addStudent(student);

            if (added) {
                view.showMessage("Student added successfully.");
                loadStudents(null);
            } else {
                view.showMessage("Failed to add student. Check whether the ID already exists.");
            }

        } catch (IOException | ClassNotFoundException e) {
            view.showMessage("Connection error: " + e.getMessage());
        }
    }

    public void updateStudent(Student student) {
        try {
            boolean updated = studentClient.updateStudent(student);

            if (updated) {
                view.showMessage("Student updated successfully.");
                loadStudents(null);
            } else {
                view.showMessage("Failed to update student. Student may not exist.");
            }

        } catch (IOException | ClassNotFoundException e) {
            view.showMessage("Connection error: " + e.getMessage());
        }
    }

    public void deleteStudent(String id) {
        try {
            boolean deleted = studentClient.deleteStudent(id);

            if (deleted) {
                view.showMessage("Student deleted successfully.");
                loadStudents(null);
            } else {
                view.showMessage("Failed to delete student. Student may not exist.");
            }

        } catch (IOException | ClassNotFoundException e) {
            view.showMessage("Connection error: " + e.getMessage());
        }
    }

    public void sortStudents(String sortOption) {
        loadStudents(sortOption);
    }

    public void uploadImage(String id, byte[] imageData) {
        try {
            boolean uploaded = studentClient.uploadImage(id, imageData);

            if (uploaded) {
                view.showMessage("Image uploaded successfully.");
            } else {
                view.showMessage("Failed to upload image.");
            }

        } catch (IOException | ClassNotFoundException e) {
            view.showMessage("Connection error: " + e.getMessage());
        }
    }

    public byte[] getImage(String id) {
        try {
            return studentClient.getImage(id);

        } catch (IOException | ClassNotFoundException e) {
            view.showMessage("Connection error: " + e.getMessage());
            return null;
        }
    }
}