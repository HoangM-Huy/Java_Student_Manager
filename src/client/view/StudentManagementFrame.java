package client.view;

import common.Student;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import client.controller.StudentController;

public class StudentManagementFrame extends JFrame {
    private JPanel titlePanel;
    private JPanel tablePanel;
    private JPanel bottomPanel;
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private StudentController controller;

    private JPanel formPanel;

    private JTextField idField;
    private JTextField nameField;
    private JTextField gpaField;
    private JTextField addressField;
    private JTextArea notesArea;

    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton clearButton;
    private JButton refreshButton;

    private JComboBox<String> sortComboBox;

    private JLabel imagePreviewLabel;

    private JButton chooseImageButton;
    private JButton uploadImageButton;

    private File selectedImageFile;
    private byte[] selectedImageData;

    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024;

    public StudentManagementFrame() {
        setTitle("Student Management System");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        titlePanel = new JPanel();
        tablePanel = new JPanel();
        bottomPanel = new JPanel();

        String[] columns = {
            "ID", "Name", "GPA", "Address", "Notes"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.setRowHeight(25);

        studentTable.getSelectionModel().addListSelectionListener(event -> {
        if (!event.getValueIsAdjusting()) {
            int selectedRow = studentTable.getSelectedRow();

            if (selectedRow != -1) {
                Student student = new Student(
                    String.valueOf(tableModel.getValueAt(selectedRow, 0)),
                    String.valueOf(tableModel.getValueAt(selectedRow, 1)),
                    Double.parseDouble(tableModel.getValueAt(selectedRow, 2).toString()),
                    String.valueOf(tableModel.getValueAt(selectedRow, 3)),
                    String.valueOf(tableModel.getValueAt(selectedRow, 4))
                );

                populateForm(student);

            } else {
                selectedImageFile = null;
                selectedImageData = null;

                imagePreviewLabel.setIcon(null);
                imagePreviewLabel.setText("No image selected");
            }
        }
    });

        JPanel tableHeaderPanel = new JPanel(new BorderLayout());

        JLabel tableTitle = new JLabel("Student List");
        tableTitle.setFont(new Font("Arial", Font.BOLD, 18));
        tableTitle.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));

        sortComboBox = new JComboBox<>(new String[]{
            "Default", "ID", "GPA"
        });

        JPanel sortPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        sortPanel.add(new JLabel("Sort by:"));
        sortPanel.add(sortComboBox);

        tableHeaderPanel.add(tableTitle, BorderLayout.WEST);
        tableHeaderPanel.add(sortPanel, BorderLayout.EAST);

        tablePanel.add(tableHeaderPanel, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(studentTable);
        tablePanel.setLayout(new BorderLayout());
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        JLabel titleLabel = new JLabel("Student Management System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titlePanel.add(titleLabel);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        bottomPanel.setLayout(new BorderLayout());
        formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Student Information"));
        bottomPanel.add(formPanel, BorderLayout.CENTER);

        JPanel imagePanel = new JPanel(new BorderLayout(5, 5));
        imagePanel.setBorder(BorderFactory.createTitledBorder("Student Image"));
        imagePanel.setPreferredSize(new Dimension(200, 200));

        imagePreviewLabel = new JLabel("No image selected", SwingConstants.CENTER);
        imagePreviewLabel.setPreferredSize(new Dimension(180, 140));
        imagePanel.add(imagePreviewLabel, BorderLayout.CENTER);

        JPanel imageButtonPanel = new JPanel(new GridLayout(2, 1, 5, 5));

        chooseImageButton = new JButton("Choose Image");
        uploadImageButton = new JButton("Upload Image");

        chooseImageButton.addActionListener(event -> {
            JFileChooser fileChooser = new JFileChooser();
            FileNameExtensionFilter filter =
                    new FileNameExtensionFilter(
                            "Image Files (JPG, PNG, JPEG)",
                            "jpg", "jpeg", "png"
                    );

            fileChooser.setFileFilter(filter);
            int result = fileChooser.showOpenDialog(this);

            if (result == JFileChooser.APPROVE_OPTION) {
                selectedImageFile = fileChooser.getSelectedFile();
                if (selectedImageFile.length() > MAX_IMAGE_SIZE) {
                    showMessage("Image size must not exceed 5 MB.");

                    selectedImageFile = null;
                    selectedImageData = null;

                    return;
                }

                try {
                    selectedImageData = Files.readAllBytes(
                            selectedImageFile.toPath()
                    );

                    Image image = ImageIO.read(selectedImageFile);

                    if (image == null) {
                        showMessage("Invalid image file.");
                        selectedImageFile = null;
                        selectedImageData = null;
                        return;
                    }

                    Image scaledImage = image.getScaledInstance(
                            180, 140, Image.SCALE_SMOOTH
                    );

                    imagePreviewLabel.setText("");
                    imagePreviewLabel.setIcon(new ImageIcon(scaledImage));

                } catch (IOException e) {
                    showMessage("Could not load image: " + e.getMessage());
                    selectedImageFile = null;
                    selectedImageData = null;
                }
            }
        });

        uploadImageButton.addActionListener(event -> {
            if (controller == null) {
                showMessage("Controller is not initialized.");
                return;
            }

            String selectedID = getSelectedStudentID();

            if (selectedID == null) {
                return;
            }

            if (selectedImageData == null) {
                showMessage("Please choose an image first.");
                return;
            }

            controller.uploadImage(selectedID, selectedImageData);
        });

        imageButtonPanel.add(chooseImageButton);
        imageButtonPanel.add(uploadImageButton);

        imagePanel.add(imageButtonPanel, BorderLayout.SOUTH);

        bottomPanel.add(imagePanel, BorderLayout.EAST);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Student ID:"), gbc);

        idField = new JTextField(15);
        gbc.gridx = 1;
        formPanel.add(idField, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Name:"), gbc);

        nameField = new JTextField(15);
        gbc.gridx = 3;
        formPanel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("GPA:"), gbc);

        gpaField = new JTextField(15);
        gbc.gridx = 1;
        formPanel.add(gpaField, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Address:"), gbc);

        addressField = new JTextField(15);
        gbc.gridx = 3;
        formPanel.add(addressField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Notes:"), gbc);

        notesArea = new JTextArea(3, 30);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);

        JScrollPane notesScrollPane = new JScrollPane(notesArea);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(notesScrollPane, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        addButton = new JButton("Add");
        updateButton = new JButton("Update");
        deleteButton = new JButton("Delete");
        clearButton = new JButton("Clear");
        refreshButton = new JButton("Refresh");

        addButton.addActionListener(event -> {
            if (controller == null) {
                showMessage("Controller is not initialized.");
                return;
            }

            Student student = getStudentFromForm();

            if (student != null) {
                controller.addStudent(student);
                clearFields();
            }
        });

        updateButton.addActionListener(event -> {
            if (controller == null) {
                showMessage("Controller is not initialized.");
                return;
            }

            String selectedID = getSelectedStudentID();

            if (selectedID == null) {
                return;
            }

            Student student = getStudentFromForm();

            if (student != null) {
                if (!student.getID().equals(selectedID)) {
                    showMessage("Student ID cannot be changed during an update.");
                    return;
                }

                controller.updateStudent(student);
                clearFields();
            }
        });

        deleteButton.addActionListener(event -> {
            if (controller == null) {
                showMessage("Controller is not initialized.");
                return;
            }

            String selectedID = getSelectedStudentID();

            if (selectedID == null) {
                return;
            }

            int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete student " + selectedID + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );

            if (choice == JOptionPane.YES_OPTION) {
                controller.deleteStudent(selectedID);
                clearFields();
            }
        });

        clearButton.addActionListener(event -> {
            clearFields();
        });

        refreshButton.addActionListener(event -> {
            if (controller == null) {
                showMessage("Controller is not initialized.");
                return;
            }

            controller.loadStudents(null);
            clearFields();
        });

        sortComboBox.addActionListener(event -> {
            if (controller == null) {
                return;
            }

            String sortOption = (String) sortComboBox.getSelectedItem();

            if ("Default".equals(sortOption)) {
                controller.sortStudents(null);
            } else {
                controller.sortStudents(sortOption);
            }
        });

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(refreshButton);

        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(titlePanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void setController(StudentController controller) {
        this.controller = controller;
    }

    public void displayStudents(List<Student> students) {
        tableModel.setRowCount(0);

        for (Student student : students) {
            Object[] row = {
                student.getID(),
                student.getName(),
                student.getGPA(),
                student.getAddress(),
                student.getNotes()
            };

            tableModel.addRow(row);
        }
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(
            this,
            message,
            "Student Management",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    public void clearFields() {
        idField.setText("");
        nameField.setText("");
        gpaField.setText("");
        addressField.setText("");
        notesArea.setText("");

        studentTable.clearSelection();

        selectedImageFile = null;
        selectedImageData = null;

        imagePreviewLabel.setIcon(null);
        imagePreviewLabel.setText("No image selected");
    }

    public Student getStudentFromForm() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String gpaText = gpaField.getText().trim();
        String address = addressField.getText().trim();
        String notes = notesArea.getText().trim();

        if (id.isEmpty() || name.isEmpty() || gpaText.isEmpty()) {
            showMessage("ID, Name, and GPA are required.");
            return null;
        }

        try {
            double gpa = Double.parseDouble(gpaText);
            if (gpa < 0.0 || gpa > 4.0) {
            showMessage("GPA must be between 0.0 and 4.0.");
            return null;
        }

            return new Student(id, name, gpa, address, notes);

        } catch (NumberFormatException e) {
            showMessage("GPA must be a valid number.");
            return null;
        }
    }

    public String getSelectedStudentID() {
        int selectedRow = studentTable.getSelectedRow();

        if (selectedRow == -1) {
            showMessage("Please select a student first.");
            return null;
        }

        return tableModel.getValueAt(selectedRow, 0).toString();
    }

    public void populateForm(Student student) {
        idField.setText(student.getID());
        nameField.setText(student.getName());
        gpaField.setText(String.valueOf(student.getGPA()));
        addressField.setText(student.getAddress());
        notesArea.setText(student.getNotes());

        selectedImageFile = null;
        selectedImageData = null;

        byte[] imageData = controller.getImage(student.getID());

        if (imageData != null) {
            ImageIcon imageIcon = new ImageIcon(imageData);

            Image image = imageIcon.getImage().getScaledInstance(
                    180, 140, Image.SCALE_SMOOTH
            );

            imagePreviewLabel.setText("");
            imagePreviewLabel.setIcon(new ImageIcon(image));
        } else {
            imagePreviewLabel.setIcon(null);
            imagePreviewLabel.setText("No image available");
        }
    }
}