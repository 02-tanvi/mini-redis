package com.tanvi.server;

import com.tanvi.command.CommandRegistry;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RedisServer {

    private final int port;
    private final CommandRegistry registry;
    private final ExecutorService pool = Executors.newFixedThreadPool(50);

    public RedisServer(int port, CommandRegistry registry) {
        this.port = port;
        this.registry = registry;
    }

    public void start() throws IOException {
        try (ServerSocket server = new ServerSocket()) {
            server.setReuseAddress(true);
            server.bind(new InetSocketAddress(port));
            System.out.println("Listening on port " + port + "...");

            while (true) {
                Socket client = server.accept();             // waits for the next client
                pool.execute(new ClientHandler(client, registry));
            }
        } finally {
            pool.shutdown();
        }
    }
}