package com.tanvi.persistence;

import com.tanvi.store.DataStore;
import com.tanvi.store.ValueEntry;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SnapshotManager {

    private static final String MAGIC = "MINIREDIS1";     // marks the file as ours

    private final DataStore store;
    private final Path file;
    private final Object saveLock = new Object();        // only one save at a time

    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "snapshot-saver");
                t.setDaemon(true);
                return t;
            });

    public SnapshotManager(DataStore store, Path file) {
        this.store = store;
        this.file = file;
    }

    // ---------------- SAVE ----------------

    public void save() throws IOException {
        synchronized (saveLock) {
            Path tmp = file.resolveSibling(file.getFileName() + ".tmp");

            try (DataOutputStream out = new DataOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(tmp)))) {

                out.writeUTF(MAGIC);

                // 1) strings: key, value, expiry time
                Map<String, ValueEntry> strings = store.stringSnapshot();
                out.writeInt(strings.size());
                for (Map.Entry<String, ValueEntry> e : strings.entrySet()) {
                    out.writeUTF(e.getKey());
                    out.writeUTF(e.getValue().getValue());
                    out.writeLong(e.getValue().getExpiresAtMillis());
                }

                // 2) lists: key, size, items
                Map<String, List<String>> lists = store.listSnapshot();
                out.writeInt(lists.size());
                for (Map.Entry<String, List<String>> e : lists.entrySet()) {
                    out.writeUTF(e.getKey());
                    out.writeInt(e.getValue().size());
                    for (String item : e.getValue()) {
                        out.writeUTF(item);
                    }
                }

                // 3) hashes: key, field count, field/value pairs
                Map<String, Map<String, String>> hashes = store.hashSnapshot();
                out.writeInt(hashes.size());
                for (Map.Entry<String, Map<String, String>> e : hashes.entrySet()) {
                    out.writeUTF(e.getKey());
                    out.writeInt(e.getValue().size());
                    for (Map.Entry<String, String> field : e.getValue().entrySet()) {
                        out.writeUTF(field.getKey());
                        out.writeUTF(field.getValue());
                    }
                }
            }

            // only now replace the old snapshot with the finished new one
            Files.move(tmp, file,
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        }
    }

    // ---------------- LOAD ----------------

    public void load() throws IOException {
        if (!Files.exists(file)) {
            System.out.println("No snapshot found, starting with an empty store.");
            return;
        }

        long now = System.currentTimeMillis();
        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(file)))) {

            if (!MAGIC.equals(in.readUTF())) {
                throw new IOException("Not a valid snapshot file: " + file);
            }

            int stringCount = in.readInt();
            for (int i = 0; i < stringCount; i++) {
                String key = in.readUTF();
                String value = in.readUTF();
                long expiresAt = in.readLong();
                ValueEntry entry = new ValueEntry(value, expiresAt);
                if (!entry.isExpired(now)) {              // don't bring back dead keys
                    store.loadString(key, entry);
                }
            }

            int listCount = in.readInt();
            for (int i = 0; i < listCount; i++) {
                String key = in.readUTF();
                int size = in.readInt();
                List<String> items = new ArrayList<>();
                for (int j = 0; j < size; j++) {
                    items.add(in.readUTF());
                }
                store.loadList(key, items);
            }

            int hashCount = in.readInt();
            for (int i = 0; i < hashCount; i++) {
                String key = in.readUTF();
                int fieldCount = in.readInt();
                Map<String, String> fields = new HashMap<>();
                for (int j = 0; j < fieldCount; j++) {
                    fields.put(in.readUTF(), in.readUTF());
                }
                store.loadHash(key, fields);
            }
        }
        System.out.println("Snapshot loaded from " + file.toAbsolutePath());
    }

    // ---------------- AUTO SAVE ----------------

    public void startAutoSave(long intervalSeconds) {
        scheduler.scheduleWithFixedDelay(() -> {
            try {
                save();
            } catch (Exception e) {
                System.out.println("Auto-save failed: " + e.getMessage());
            }
        }, intervalSeconds, intervalSeconds, TimeUnit.SECONDS);
    }

    public void saveQuietly() {
        try {
            save();
            System.out.println("Snapshot saved on shutdown.");
        } catch (IOException e) {
            System.out.println("Could not save on shutdown: " + e.getMessage());
        }
    }
}