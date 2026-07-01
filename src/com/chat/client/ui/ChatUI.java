package com.chat.client.ui;

import com.chat.util.DBUtil;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ChatUI {

    private String username;
    private PrintWriter out; // writes to the ChatServer over the socket

    public ChatUI(String username) {
        this.username = username;
    }

    public void show(Stage stage) {

        ScrollPane scrollPane = new ScrollPane();
        VBox chatBox = new VBox(10);
        scrollPane.setContent(chatBox);

        TextField msg = new TextField();
        Button send = new Button("Send");

        loadMessages(chatBox);
        connectToServer(chatBox);

        send.setOnAction(e -> {

            String text = msg.getText().trim();

            if (text.isEmpty() || out == null) {
                return;
            }

            // Send to the server only. The server saves it to MySQL
            // (with the correct username) and pings every client to
            // refresh, including this one - so we don't insert here.
            out.println(text);

            msg.clear();
        });

        VBox root = new VBox(10, scrollPane, msg, send);

        stage.setScene(new Scene(root, 400, 500));
        stage.setTitle("Chat - " + username);
        stage.show();
    }

    // Opens a socket to ChatServer, sends our username as a one-time
    // handshake, then listens forever in the background for "REFRESH"
    // pings so this window stays in sync with everyone else's messages.
    private void connectToServer(VBox chatBox) {

        new Thread(() -> {
            try {
                Socket socket = new Socket("localhost", 5000);

                out = new PrintWriter(
                        socket.getOutputStream(), true);

                out.println(username); // handshake: tells the server who we are

                BufferedReader in = new BufferedReader(
                        new InputStreamReader(
                                socket.getInputStream()));

                String line;

                while ((line = in.readLine()) != null) {
                    // any line from the server means "something changed"
                    Platform.runLater(() -> loadMessages(chatBox));
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void loadMessages(VBox chatBox) {
        try {
            Connection con = DBUtil.getConnection();

            String sql = "SELECT * FROM messages";
            PreparedStatement ps = con.prepareStatement(sql);

            ResultSet rs = ps.executeQuery();

            chatBox.getChildren().clear();

            while (rs.next()) {

                String sender = rs.getString("sender");
                String message = rs.getString("message");

                Label msgLabel = new Label(message);
                msgLabel.setWrapText(true);
                msgLabel.setMaxWidth(200);

                HBox bubble = new HBox(msgLabel);

                if (sender.equals(username)) {
                    bubble.setStyle("-fx-alignment: center-right;");
                    msgLabel.setStyle(
                            "-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-padding: 10; -fx-background-radius: 10;"
                    );
                } else {
                    bubble.setStyle("-fx-alignment: center-left;");
                    msgLabel.setStyle(
                            "-fx-background-color: #E0E0E0; -fx-text-fill: black; -fx-padding: 10; -fx-background-radius: 10;"
                    );
                }

                chatBox.getChildren().add(bubble);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}