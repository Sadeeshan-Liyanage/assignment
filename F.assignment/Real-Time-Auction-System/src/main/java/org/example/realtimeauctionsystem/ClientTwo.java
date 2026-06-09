package org.example.realtimeauctionsystem;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.concurrent.CopyOnWriteArrayList;

public class ClientTwo implements Initializable {

    @FXML private Button clientEmojiBtn;
    @FXML private VBox emojiPicker;
    @FXML private FlowPane emojiFlowPane;
    @FXML private TextField clientMsgArea;
    @FXML private Button clientSendBtn;
    @FXML private TextArea clientTextArea;

    DataOutputStream dos;
    static List<DataOutputStream> dataOutputStreams = new CopyOnWriteArrayList<>();



    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        connectToServer();

    }

    @FXML
    private void connectToServer(){
        try{
            Socket socket = new Socket("127.0.0.1",6000);
            DataInputStream dis = new DataInputStream(socket.getInputStream());
            dos = new DataOutputStream(socket.getOutputStream());

            new Thread(()->{
                while(true){
                    try{
                        String msg = dis.readUTF();
                        clientTextArea.appendText("1 :"+msg+"\n");
                    }
                    catch(Exception e){
                        e.printStackTrace();
                    }
                }
            }).start();
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }

    @FXML
    private void sendMessage(){
        try{
            String msg = clientMsgArea.getText();
            dos.writeUTF(msg);
            dos.flush();
        }
        catch(Exception e){
            e.printStackTrace();
        }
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
