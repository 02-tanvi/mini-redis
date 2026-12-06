package com.tanvi;

import com.tanvi.command.CommandRegistry;
import com.tanvi.command.EchoCommand;
import com.tanvi.command.PingCommand;
import com.tanvi.protocol.RespParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        CommandRegistry registry = new CommandRegistry();
        registry.register("PING", new PingCommand());
        registry.register("ECHO", new EchoCommand());

        ServerSocket server = new ServerSocket();
        server.setReuseAddress(true);
        server.bind(new InetSocketAddress(6379));
        System.out.println("Listening on port 6379...");

        Socket client = server.accept();
        System.out.println("Client connected!");

        BufferedReader in = new BufferedReader(
                new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
        OutputStream out = client.getOutputStream();

        try {
            while (true) {
                List<String> command = RespParser.parseCommand(in);
                if (command == null) {
                    System.out.println("Client disconnected.");
                    break;
                }
                System.out.println("Received: " + command);

                String reply = registry.execute(command);

                out.write(reply.getBytes(StandardCharsets.UTF_8));
                out.flush();
            }
        } catch (IOException e) {
            System.out.println("Client connection ended: " + e.getMessage());
        } finally {
            client.close();
            server.close();
        }
    }
}