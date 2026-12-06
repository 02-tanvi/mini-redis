package com.tanvi.miniredis;

import com.tanvi.command.CommandRegistry;
import com.tanvi.command.EchoCommand;
import com.tanvi.command.PingCommand;
import com.tanvi.server.RedisServer;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        CommandRegistry registry = new CommandRegistry();
        registry.register("PING", new PingCommand());
        registry.register("ECHO", new EchoCommand());

        new RedisServer(6379, registry).start();
    }
}