package client.view;

import java.awt.*;
import javax.swing.*;

public class StudentManagementFrame extends JFrame {
    private JPanel titlePanel;
    private JPanel tablePanel;
    private JPanel bottomPanel;

    public StudentManagementFrame() {
        setTitle("Student Management System");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        titlePanel = new JPanel();
        tablePanel = new JPanel();
        bottomPanel = new JPanel();

        add(titlePanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
}