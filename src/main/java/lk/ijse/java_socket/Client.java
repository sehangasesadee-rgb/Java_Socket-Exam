package lk.ijse.java_socket;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class Client {

    @FXML private TextArea a_message;
    @FXML private TextField c_message;

    private DataOutputStream dataOutputStream;
    private Socket socket;
    private String myName = "Client";

    public void initialize() {

        Thread clientThread = new Thread(() -> {
            try {
                socket = new Socket("127.0.0.1", 6000);
                dataOutputStream = new DataOutputStream(socket.getOutputStream());
                DataInputStream dataInputStream = new DataInputStream(socket.getInputStream());

                while (!socket.isClosed()) {
                    String message = dataInputStream.readUTF();

                    if (message.startsWith("__NAME__")) {
                        myName = message.substring(8);
                        Platform.runLater(() ->
                                a_message.appendText("Connected as " + myName + "\n"));
                        continue;
                    }



                    if (message.equals("exit")) {
                        Platform.runLater(() -> a_message.appendText("Server disconnected.\n"));
                        socket.close();
                        break;
                    }

                    Platform.runLater(() -> a_message.appendText(message + "\n"));
                }

            } catch (IOException e) {
                Platform.runLater(() -> a_message.appendText("Connection closed.\n"));
            }
        });

        clientThread.setDaemon(true);
        clientThread.start();
    }

private void sendRaw(String message) {

        if (dataOutputStream == null) return;

        try {
            dataOutputStream.writeUTF(message);
            dataOutputStream.flush();

            a_message.appendText(
                    "You : LKR " + message + "\n"
            );

            if (message.equals("exit")
                    && socket != null) {

                socket.close();
            }

        } catch (IOException e) {

            a_message.appendText("Send error: " + e.getMessage() + "\n"
            );
        }
    }

    @FXML
    void send_message(ActionEvent event) {
        String message = c_message.getText().trim();
        if (message.isEmpty()) return;
        c_message.clear();
        sendRaw(message);
    }
    @FXML
    void disconnect(ActionEvent event) {

        sendRaw("exit");

        try {

            if (socket != null &&
                    !socket.isClosed()) {

                socket.close();
            }

            a_message.appendText("Disconnected from server.\n");

        } catch (IOException e) {

            a_message.appendText("Disconnect Error.\n");
        }
    }

}

