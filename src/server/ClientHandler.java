package server;

import common.Message;
import common.MessageType;
import common.Student;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;

public class ClientHandler implements Runnable {

    private Socket socket;
    private StudentManager studentManager;
    private ObjectOutputStream output;
    private ObjectInputStream input;

    public ClientHandler(Socket socket, StudentManager studentManager) throws IOException {
        this.socket = socket;
        this.studentManager = studentManager;

        output = new ObjectOutputStream(socket.getOutputStream());
        output.flush();

        input = new ObjectInputStream(socket.getInputStream());
    }

    @Override
    public void run() {
        try {
            while (true) {
                Message message = (Message) input.readObject();

                System.out.println("Received message: " + message.getType());

                handleMessage(message);
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Client disconnected.");
        } finally {
            cleanup();
        }
    }

    private void handleMessage(Message message) {
        if (message == null || message.getType() == null) {
            sendMessage(new Message(MessageType.FAILURE, null, null, "Invalid request."));
            return;
        }

        switch (message.getType()) {
            case ADD_STUDENT:
                try {
                    boolean added = studentManager.addStudent(message.getStudent());

                    if (added) {
                        sendMessage(new Message(MessageType.SUCCESS, null, null, "Student added successfully."));
                    } else {
                        sendMessage(new Message(MessageType.FAILURE, null, null, "Could not add student. Invalid or duplicate student ID."));
                    }
                } catch (IOException e) {
                    sendMessage(new Message(MessageType.FAILURE, null, null, "Failed to save student."));
                }
                break;

            case UPDATE_STUDENT:
                 try {
                    boolean updated = studentManager.updateStudent(message.getStudent());

                    if (updated) {
                        sendMessage(new Message(MessageType.SUCCESS, null, null, "Student updated successfully."));
                    } else {
                        sendMessage(new Message(MessageType.FAILURE, null, null, "Student not found or invalid student ID."));
                    }
                } catch (IOException e) {
                    sendMessage(new Message(MessageType.FAILURE, null, null, "Failed to update student."));
                }
                break;

            case DELETE_STUDENT:
                try {
                    if (message.getStudent() == null) {
                        sendMessage(new Message(MessageType.FAILURE, null, null, "Invalid student information."));
                        break;
                    }

                    boolean deleted = studentManager.deleteStudent(
                        message.getStudent().getID()
                    );

                    if (deleted) {
                        sendMessage(new Message(MessageType.SUCCESS, null, null, "Student deleted successfully."));
                    } else {
                        sendMessage(new Message(MessageType.FAILURE, null, null, "Student not found or invalid student ID."));
                    }
                } catch (IOException e) {
                    sendMessage(new Message(MessageType.FAILURE, null, null, "Failed to delete student."));
                }
                break;

            case GET_STUDENT:
                List<Student> students;

                String sortOption = message.getMessage();

                if ("ID".equalsIgnoreCase(sortOption)) {
                    students = studentManager.sortByID();
                } else if ("GPA".equalsIgnoreCase(sortOption)) {
                    students = studentManager.sortByGPA();
                } else {
                    students = studentManager.getStudents();
                }

                sendMessage(new Message(
                    MessageType.STUDENT_LIST,
                    null,
                    students,
                    "Student list retrieved successfully."
                ));
                break;

            case UPLOAD_IMAGE:
                handleImageUpload(message);
                break;

            case GET_IMAGE:
                if (message.getStudent() == null) {
                    sendMessage(new Message(
                            MessageType.FAILURE, null, null, "Invalid student ID."
                    ));
                } else {
                    handleImageRequest(message.getStudent().getID());
                }
                break;

            default:
                sendMessage(new Message(MessageType.FAILURE, null, null, "Unsupported request."));
                break;
        }
    }

    public synchronized void sendMessage(Message message) {
        try {
            output.reset();
            output.writeObject(message);
            output.flush();
        } catch (IOException e) {
            System.err.println("Error sending message: " + e.getMessage());
        }
    }

    private void cleanup() {
        try {
            if (input != null) {
                input.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        try {
            if (output != null) {
                output.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleImageUpload(Message message) {
        try {
            if (message.getStudent() == null) {
                sendMessage(new Message(MessageType.FAILURE, null, null, "Invalid student ID."));
                return;
            }

            Object receivedData = input.readObject();

            if (!(receivedData instanceof byte[])) {
                sendMessage(new Message(MessageType.FAILURE, null, null, "Invalid image data."));
                return;
            }

            boolean saved = studentManager.saveImage(
                    message.getStudent().getID(),
                    (byte[]) receivedData
            );

            sendMessage(new Message(
                    saved ? MessageType.SUCCESS : MessageType.FAILURE,
                    null, null,
                    saved ? "Image uploaded successfully." : "Could not save image."
            ));

        } catch (IOException | ClassNotFoundException e) {
            sendMessage(new Message(MessageType.FAILURE, null, null, "Image upload failed."));
        }
    }

    private void handleImageRequest(String id) {
        try {
            byte[] imageData = studentManager.getImage(id);

            if (imageData == null) {
                sendMessage(new Message(MessageType.FAILURE, null, null, "Image not found."));
                return;
            }

            sendMessage(new Message(MessageType.IMAGE_DATA, null, null, "Image retrieved."));

            synchronized (this) {
                output.reset();
                output.writeObject(imageData);
                output.flush();
            }

        } catch (IOException e) {
            sendMessage(new Message(MessageType.FAILURE, null, null, "Could not retrieve image."));
        }
    }
}