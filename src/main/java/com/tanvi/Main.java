package com.tanvi;

import com.tanvi.command.*;
import com.tanvi.persistence.SnapshotManager;
import com.tanvi.server.RedisServer;
import com.tanvi.store.DataStore;
import com.tanvi.store.ExpiryCleaner;

import java.io.IOException;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws IOException {
        DataStore store = new DataStore();

        SnapshotManager snapshots = new SnapshotManager(store, Path.of("dump.mrdb"));
        snapshots.load();                                   // restore the last photo
        snapshots.startAutoSave(30);                        // new photo every 30 seconds
        Runtime.getRuntime().addShutdownHook(new Thread(snapshots::saveQuietly));

        new ExpiryCleaner(store).start();

        CommandRegistry registry = new CommandRegistry();
        registry.register("PING", new PingCommand());
        registry.register("ECHO", new EchoCommand());
        registry.register("SET", new SetCommand(store));
        registry.register("GET", new GetCommand(store));
        registry.register("DEL", new DelCommand(store));
        registry.register("EXPIRE", new ExpireCommand(store));
        registry.register("TTL", new TtlCommand(store));
        registry.register("LPUSH", new LPushCommand(store));
        registry.register("LPOP", new LPopCommand(store));
        registry.register("LRANGE", new LRangeCommand(store));
        registry.register("HSET", new HSetCommand(store));
        registry.register("HGET", new HGetCommand(store));
        registry.register("SAVE", new SaveCommand(snapshots));

        new RedisServer(6379, registry).start();
    }
}