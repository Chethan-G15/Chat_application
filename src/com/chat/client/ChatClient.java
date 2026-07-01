package com.chat.client;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ChatClient {

    public static void main(String[] args) {

        try {

            Socket socket =
                    new Socket(
                            "localhost",
                            5000);

            System.out.println(
                    "Connected To Server");

            BufferedReader in =
                    new BufferedReader(
                            new InputStreamReader(
                                    socket.getInputStream()));

            PrintWriter out =
                    new PrintWriter(
                            socket.getOutputStream(),
                            true);

            new Thread(
                    new ClientListener(in))
                    .start();

            Scanner scanner =
                    new Scanner(System.in);

            while (true) {

                String message =
                        scanner.nextLine();

                out.println(message);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}