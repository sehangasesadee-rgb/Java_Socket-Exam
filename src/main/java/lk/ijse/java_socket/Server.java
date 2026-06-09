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
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

public class Server {

    @FXML
    private TextArea a_message;

    @FXML
    private TextField s_message;

    @FXML
    private Button SDisconnect_btn;

    private final CopyOnWriteArrayList<DataOutputStream> clientOutputs = new CopyOnWriteArrayList<>();

    private final AtomicInteger clientCounter = new AtomicInteger(0);


    private final String[] clientNames = {"Amal", "Nimal"};
    private int clientIndex = 0;
    private int highestBid = 5000;

    private String highestBidder = "No Winner";

    public void initialize() {

        Thread serverThread = new Thread(() -> {

            try (ServerSocket serverSocket = new ServerSocket(6000)) {

                Platform.runLater(() ->
                        a_message.appendText("[Auction Server Started - Port 6000]\n" + "[Item: Vintage Watch | Starting Price: LKR 5,000]\n")
                );

                while (true) {
                    Socket clientSocket = serverSocket.accept();

                    if (clientIndex >= clientNames.length) {

                        clientSocket.close();
                        Platform.runLater(() ->
                                a_message.appendText("Maximum clients reached.\n"));
                        continue;
                    }

                    String clientName = clientNames[clientIndex++];


                    Platform.runLater(() ->
                            a_message.appendText("Client connected: " + clientName + "\n"
                            ));


                    DataOutputStream dos = new DataOutputStream(clientSocket.getOutputStream());

                    clientOutputs.add(dos);
                    dos.writeUTF("__NAME__" + clientName);
                    dos.flush();

                    broadcast(clientName + " joined the chat.", null);

                    Thread clientThread =
                            new Thread(() -> {

                                try (DataInputStream dis = new DataInputStream(clientSocket.getInputStream())) {

                                    while (!clientSocket.isClosed()) {

                                        String message = dis.readUTF();

                                        if (message.equals("exit")) {

                                            broadcast(clientName + " left the chat.", dos);

                                            Platform.runLater(() ->
                                                    a_message.appendText(clientName + " disconnected.\n"));
                                            break;
                                        }

                                        try {
                                            String cleanBid = message.replace("LKR", "")
                                                            .replace(",", "")
                                                            .trim();
                                            int bidAmount = Integer.parseInt(cleanBid);

                                            String formatted;


                                            if (bidAmount > highestBid) {

                                                highestBid = bidAmount;

                                                highestBidder = clientName;

                                                formatted = "BID ACCEPTED - "
                                                                + clientName
                                                                + " : LKR "
                                                                + String.format("%,d", bidAmount)
                                                                + " (new highest)";

                                            } else {

                                                formatted =
                                                        "BID REJECTED - "
                                                                + clientName
                                                                + " : LKR "
                                                                + String.format("%,d", bidAmount)
                                                                + " (too low)";
                                            }

                                            Platform.runLater(() ->
                                                    a_message.appendText(formatted + "\n"));
                                            broadcast(formatted, dos);

                                        } catch (NumberFormatException e) {

                                            Platform.runLater(() ->
                                                    a_message.appendText("Invalid bid from " + clientName + "\n"));
                                        }
                                    }

                                } catch (IOException e) {

                                    broadcast(
                                            clientName + " lost connection.", dos
                                    );

                                    Platform.runLater(() ->
                                            a_message.appendText(clientName + " lost connection.\n"));

                                } finally {

                                    clientOutputs.remove(dos);
                                    clientCounter.decrementAndGet();
                                    try {
                                        clientSocket.close();
                                    } catch (IOException ignored) {
                                    }
                                }
                            });

                    clientThread.setDaemon(true);
                    clientThread.start();
                }

            } catch (IOException e) {

                Platform.runLater(() ->
                        a_message.appendText("Server error: " + e.getMessage() + "\n"));
            }
        });

        serverThread.setDaemon(true);
        serverThread.start();
    }


    private void broadcast(String message, DataOutputStream exclude) {

        for (DataOutputStream dos : clientOutputs) {

            if (dos == exclude) continue;

            try {
                dos.writeUTF(message);
                dos.flush();

            } catch (IOException ignored) {
            }
        }
    }


    @FXML
    void send_message(ActionEvent event) {

        String message = s_message.getText().trim();

        if (message.isEmpty()) return;

        String formatted = "Server: " + message;

        a_message.appendText(formatted + "\n");

        s_message.clear();
        broadcast(formatted, null);
    }


    @FXML
    void disconnectServer(ActionEvent event) {

        String winnerMessage = "\n[Auction Closed] WINNER: " + highestBidder + " - LKR " + String.format("%,d", highestBid);

        a_message.appendText(winnerMessage + "\n");

        broadcast(winnerMessage, null);

        broadcast("exit", null);

        a_message.appendText("Server disconnected.\n");
    }
}
