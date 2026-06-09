package org.example.realtimeauctionsystem;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.concurrent.CopyOnWriteArrayList;

public class Server implements Initializable {

    @FXML private Button serverEmojiBtn;
    @FXML private TextField serverMsgArea;
    @FXML private Button serverSendBtn;
    @FXML private TextArea serverTextArea;
    @FXML
    private VBox emojiPicker;

    @FXML
    private FlowPane emojiFlowPane;

    static List<DataOutputStream> dataOutputStreams = new CopyOnWriteArrayList<>();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        startServer();
    }

    private void startServer() {
        new Thread(() -> {
            try {
                ServerSocket serverSocket = new ServerSocket(6000);


                Platform.runLater(() ->
                        serverTextArea.appendText("[ Auction Server started on port - 6000 ]\n" +
                                "[ Item : Vintage Watch   |   Starting Price: LKR 5,000 ]")
                );

                while (true) {
                    Socket localSocket = serverSocket.accept();

                    Platform.runLater(() ->
                            serverTextArea.appendText("Client connected: "
                                    + localSocket.getRemoteSocketAddress() + "\n")
                    );

                    DataInputStream dataInputStream =
                            new DataInputStream(localSocket.getInputStream());
                    DataOutputStream dataOutputStream =
                            new DataOutputStream(localSocket.getOutputStream());

                    dataOutputStreams.add(dataOutputStream);

                    new Thread(() -> {
                        while (true) {
                            try {
                                String msg = dataInputStream.readUTF();

                                Platform.runLater(() ->
                                        serverTextArea.appendText("Client: " + msg + "\n")
                                );

                                broadcast("Client: " + msg);

                            } catch (Exception e) {
                                dataOutputStreams.remove(dataOutputStream);
                                Platform.runLater(() ->
                                        serverTextArea.appendText("A client disconnected.\n")
                                );
                                break;
                            }
                        }
                    }).start();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    private void sendMessage() {

        String msg = serverMsgArea.getText();
        if (msg == null || msg.trim().isEmpty())
            return;

        serverTextArea.appendText("Server: " + msg + "\n");
        broadcast("Server: " + msg);
        serverMsgArea.clear();
    }

    public void broadcast(String msg) {
        List<DataOutputStream> deadClients = new ArrayList<>();

        for (DataOutputStream dos : dataOutputStreams) {
            try {
                dos.writeUTF(msg);
                dos.flush();
            } catch (Exception e) {
                deadClients.add(dos);
            }
        }

        dataOutputStreams.removeAll(deadClients);
    }

}
