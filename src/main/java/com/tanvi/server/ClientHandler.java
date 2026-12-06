package com.tanvi.server;

import com.tanvi.command.CommandRegistry;
import com.tanvi.protocol.RespParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final CommandRegistry registry;

    public ClientHandler(Socket socket, CommandRegistry registry) {
        this.socket = socket;
        this.registry = registry;
    }

    @Override
    public void run() {
        String who = Thread.currentThread().getName() + " / " + socket.getRemoteSocketAddress();
        System.out.println("Client connected: " + who);

        try (socket;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             OutputStream out = socket.getOutputStream()) {

            while (true) {
                List<String> command = RespParser.parseCommand(in);
                if (command == null) {
                    break;                                   // client disconnected cleanly
                }
                System.out.println("Received [" + who + "]: " + command);

                String reply = registry.execute(command);
                out.write(reply.getBytes(StandardCharsets.UTF_8));
                out.flush();
            }
        } catch (IOException e) {
            System.out.println("Connection ended (" + who + "): " + e.getMessage());
        }
        System.out.println("Client disconnected: " + who);
    }
}