package com.chat.server;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ChatServer {

    // CopyOnWriteArrayList instead of ArrayList: safe to read/write from many
    // client threads at once without extra synchronization code
    public static List<ClientHandler> clients =
            new CopyOnWriteArrayList<>();

    public static void main(String[] args) {

        try {

            ServerSocket serverSocket =
                    new ServerSocket(5000);

            System.out.println(
                    "Server Started...");

            while (true) {

                Socket socket =
                        serverSocket.accept();

                System.out.println(
                        "Client Connected");

                ClientHandler handler =
                        new ClientHandler(socket);

                clients.add(handler);

                new Thread(handler).start();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}