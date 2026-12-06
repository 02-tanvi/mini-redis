package com.tanvi.store;

import java.util.concurrent.ConcurrentHashMap;

public class DataStore {

    private final ConcurrentHashMap<String, ValueEntry> data = new ConcurrentHashMap<>();

    public void set(String key, String value) {
        data.put(key, new ValueEntry(value, ValueEntry.NO_EXPIRY));
    }

    public void set(String key, String value, long ttlSeconds) {
        long expiresAt = System.currentTimeMillis() + ttlSeconds * 1000;
        data.put(key, new ValueEntry(value, expiresAt));
    }

    public String get(String key) {
        ValueEntry entry = data.get(key);
        if (entry == null) {
            return null;
        }
        if (entry.isExpired(System.currentTimeMillis())) {
            data.remove(key, entry);          // lazy expiry: remove only if it's still this entry
            return null;
        }
        return entry.getValue();
    }

    public boolean delete(String key) {
        ValueEntry removed = data.remove(key);
        return removed != null && !removed.isExpired(System.currentTimeMillis());
    }

    /** Sets a TTL on an existing key. Returns false if the key doesn't exist. */
    public boolean expire(String key, long seconds) {
        long now = System.currentTimeMillis();
        ValueEntry result = data.computeIfPresent(key, (k, entry) -> {
            if (entry.isExpired(now)) {
                return null;                  // already dead: removes it
            }
            return entry.withExpiry(now + seconds * 1000);
        });
        return result != null;
    }

    /** Remaining seconds, -1 if the key has no expiry, -2 if the key doesn't exist. */
    public long ttl(String key) {
        ValueEntry entry = data.get(key);
        long now = System.currentTimeMillis();
        if (entry == null || entry.isExpired(now)) {
            return -2;
        }
        if (!entry.hasExpiry()) {
            return -1;
        }
        long remainingMillis = entry.getExpiresAtMillis() - now;
        return (remainingMillis + 500) / 1000;   // round to nearest second
    }

    /** Called by the background cleaner. */
    public void removeExpired() {
        long now = System.currentTimeMillis();
        data.entrySet().removeIf(e -> e.getValue().isExpired(now));
    }
}