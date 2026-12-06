package com.tanvi;

import com.tanvi.command.*;
import com.tanvi.server.RedisServer;
import com.tanvi.store.DataStore;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        DataStore store = new DataStore();               // ONE store shared by all clients

        CommandRegistry registry = new CommandRegistry();
        registry.register("PING", new PingCommand());
        registry.register("ECHO", new EchoCommand());
        registry.register("SET", new SetCommand(store));
        registry.register("GET", new GetCommand(store));
        registry.register("DEL", new DelCommand(store));

        new RedisServer(6379, registry).start();
    }
}