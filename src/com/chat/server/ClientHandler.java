package com.chat.server;

import com.chat.dao.MessageDao;
import com.chat.model.Message;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler
        implements Runnable {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private String username; // who this connection actually belongs to

    public ClientHandler(Socket socket) {

        this.socket = socket;

        try {

            in = new BufferedReader(
                    new InputStreamReader(
                            socket.getInputStream()));

            out = new PrintWriter(
                    socket.getOutputStream(),
                    true);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void sendMessage(
            String message) {

        out.println(message);
    }

    @Override
    public void run() {

        try {

            // The very first line a client sends is always its username,
            // not a chat message (see ChatUI.connectToServer / handshake)
            username = in.readLine();

            System.out.println(
                    username + " connected");

            String msg;

            while ((msg = in.readLine())
                    != null) {

                System.out.println(
                        username + ": " + msg);

                MessageDao dao =
                        new MessageDao();

                dao.saveMessage(
                        new Message(
                                username,
                                msg));

                // Tell every connected window (including this one) to
                // reload from the DB so everyone sees the new message
                for (ClientHandler client
                        : ChatServer.clients) {

                    client.sendMessage("REFRESH");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // stop sending to a connection that's gone, and free it up
            ChatServer.clients.remove(this);

            try {
                socket.close();
            } catch (Exception ignored) {
            }

            System.out.println(
                    username + " disconnected");
        }
    }
}