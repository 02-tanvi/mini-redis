package com.tanvi.store;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ExpiryCleaner {

    private final DataStore store;
    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "expiry-cleaner");
                t.setDaemon(true);            // doesn't stop the JVM from exiting
                return t;
            });

    public ExpiryCleaner(DataStore store) {
        this.store = store;
    }

    public void start() {
        scheduler.scheduleWithFixedDelay(() -> {
            try {
                store.removeExpired();
            } catch (Exception e) {
                System.out.println("Expiry cleaner error: " + e.getMessage());
            }
        }, 1, 1, TimeUnit.SECONDS);
    }
}