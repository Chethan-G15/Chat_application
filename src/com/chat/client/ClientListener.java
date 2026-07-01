package com.chat.client;

import java.io.BufferedReader;

public class ClientListener
        implements Runnable {

    private BufferedReader in;

    public ClientListener(
            BufferedReader in) {

        this.in = in;
    }

    @Override
    public void run() {

        try {

            String msg;

            while ((msg = in.readLine())
                    != null) {

                System.out.println(
                        msg);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}