package client.network;

import common.Message;
import common.MessageType;
import common.Student;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;

public class StudentClient {

    private Socket socket;
    private ObjectOutputStream output;
    private ObjectInputStream input;

    public StudentClient(String host, int port) throws IOException {
        socket = new Socket(host, port);
        output = new ObjectOutputStream(socket.getOutputStream());
        output.flush();

        input = new ObjectInputStream(socket.getInputStream());
    }

    public synchronized void sendMessage(Message message) throws IOException {
        output.reset();
        output.writeObject(message);
        output.flush();
    }

    public Message receiveMessage() throws IOException, ClassNotFoundException {
        return (Message) input.readObject();
    }

    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    public boolean isReady() {
        return isConnected() && input != null && output != null;
    }

    public List<Student> getStudents(String sortOption) throws IOException, ClassNotFoundException {

        sendMessage(new Message(MessageType.GET_STUDENT, null, null, sortOption));

        Message response = receiveMessage();

        if (response.getType() == MessageType.STUDENT_LIST) {
            return response.getStudents();
        }

        return null;
    }

    public boolean addStudent(Student student) throws IOException, ClassNotFoundException {
        sendMessage(new Message(MessageType.ADD_STUDENT, student, null, null));
        Message response = receiveMessage();
        return response.getType() == MessageType.SUCCESS;
    }

    public boolean updateStudent(Student student) throws IOException, ClassNotFoundException {
        sendMessage(new Message(MessageType.UPDATE_STUDENT, student, null, null));

        Message response = receiveMessage();
        return response.getType() == MessageType.SUCCESS;
    }

    public boolean deleteStudent(String id) throws IOException, ClassNotFoundException {
        Student student = new Student(id, null, 0.0, null, null);
        sendMessage(new Message(MessageType.DELETE_STUDENT, student, null, null));

        Message response = receiveMessage();
        return response.getType() == MessageType.SUCCESS;
    }

    public boolean uploadImage(String id, byte[] imageData) throws IOException, ClassNotFoundException {
        Student student = new Student(id, null, 0.0, null, null);
        sendMessage(new Message(MessageType.UPLOAD_IMAGE, student, null, null));

        output.reset();
        output.writeObject(imageData);
        output.flush();

        Message response = receiveMessage();
        return response != null && response.getType() == MessageType.SUCCESS;
    }

    public byte[] getImage(String id)throws IOException, ClassNotFoundException {
        Student student = new Student(id, null, 0.0, null, null);
        sendMessage(new Message(MessageType.GET_IMAGE, student, null, null));

        Message response = receiveMessage();
        if (response == null || response.getType() != MessageType.IMAGE_DATA) {
            return null;
        }

        Object receivedData = input.readObject();

        if (receivedData instanceof byte[]) {
            return (byte[]) receivedData;
        }

        return null;
    }

    public void disconnect() {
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
}   