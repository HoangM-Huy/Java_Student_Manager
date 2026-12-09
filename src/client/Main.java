package client;

import client.network.StudentClient;
import client.view.StudentManagementFrame;
import client.controller.StudentController;

import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                StudentClient studentClient = new StudentClient("localhost", 5000);
                StudentManagementFrame frame = new StudentManagementFrame();
                StudentController controller = new StudentController(studentClient, frame);

                frame.setController(controller);
                frame.setVisible(true);
                controller.loadStudents(null);
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Could not connect to the server: " + e.getMessage(),
                        "Connection Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}