package com.tanvi.store;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.HashMap;

public class DataStore {

    // plain string keys (with optional expiry)
    private final ConcurrentHashMap<String, ValueEntry> data = new ConcurrentHashMap<>();
    // lists, e.g. "tasks" -> [c, b, a]
    private final ConcurrentHashMap<String, LinkedList<String>> lists = new ConcurrentHashMap<>();
    // hashes, e.g. "user:1" -> {name=Tanvi, city=Nagpur}
    private final ConcurrentHashMap<String, ConcurrentHashMap<String, String>> hashes = new ConcurrentHashMap<>();

    // ---------- strings (unchanged from before) ----------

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
            data.remove(key, entry);
            return null;
        }
        return entry.getValue();
    }

    public boolean delete(String key) {
        ValueEntry removed = data.remove(key);
        boolean deletedString = removed != null && !removed.isExpired(System.currentTimeMillis());
        boolean deletedList = lists.remove(key) != null;
        boolean deletedHash = hashes.remove(key) != null;
        return deletedString || deletedList || deletedHash;
    }

    public boolean expire(String key, long seconds) {
        long now = System.currentTimeMillis();
        ValueEntry result = data.computeIfPresent(key, (k, entry) -> {
            if (entry.isExpired(now)) {
                return null;
            }
            return entry.withExpiry(now + seconds * 1000);
        });
        return result != null;
    }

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
        return (remainingMillis + 500) / 1000;
    }

    public void removeExpired() {
        long now = System.currentTimeMillis();
        data.entrySet().removeIf(e -> e.getValue().isExpired(now));
    }

    // ---------- lists ----------

    /** Pushes each value to the front, one by one. Returns the new list length. */
    public int lpush(String key, List<String> values) {
        int[] newSize = new int[1];
        lists.compute(key, (k, list) -> {
            if (list == null) {
                list = new LinkedList<>();
            }
            for (String v : values) {
                list.addFirst(v);
            }
            newSize[0] = list.size();
            return list;
        });
        return newSize[0];
    }

    /** Removes and returns the first item, or null if the list doesn't exist. */
    public String lpop(String key) {
        String[] popped = new String[1];
        lists.computeIfPresent(key, (k, list) -> {
            popped[0] = list.removeFirst();
            return list.isEmpty() ? null : list;      // returning null deletes the empty list
        });
        return popped[0];
    }

    /** Items from start to stop (both inclusive). Negative numbers count from the end. */
    public List<String> lrange(String key, int start, int stop) {
        List<String> result = new ArrayList<>();
        // compute() holds the lock for this key, so nobody can change the list while we copy it
        lists.computeIfPresent(key, (k, list) -> {
            int size = list.size();
            int from = start < 0 ? size + start : start;
            int to = stop < 0 ? size + stop : stop;
            from = Math.max(from, 0);
            to = Math.min(to, size - 1);
            if (from <= to) {
                result.addAll(list.subList(from, to + 1));
            }
            return list;
        });
        return result;
    }

    // ---------- hashes ----------

    /** Sets one or more fields. Returns how many fields were newly created. */
    public int hset(String key, Map<String, String> fields) {
        int[] added = new int[1];
        hashes.compute(key, (k, hash) -> {
            if (hash == null) {
                hash = new ConcurrentHashMap<>();
            }
            for (Map.Entry<String, String> e : fields.entrySet()) {
                if (hash.put(e.getKey(), e.getValue()) == null) {
                    added[0]++;
                }
            }
            return hash;
        });
        return added[0];
    }

    public String hget(String key, String field) {
        ConcurrentHashMap<String, String> hash = hashes.get(key);
        return hash == null ? null : hash.get(field);
    }

    // ---------- snapshot support (used by SnapshotManager) ----------

    /** A copy of all non-expired string keys. */
    public Map<String, ValueEntry> stringSnapshot() {
        long now = System.currentTimeMillis();
        Map<String, ValueEntry> copy = new HashMap<>();
        for (Map.Entry<String, ValueEntry> e : data.entrySet()) {
            if (!e.getValue().isExpired(now)) {
                copy.put(e.getKey(), e.getValue());
            }
        }
        return copy;
    }

    /** A copy of all lists (each list copied safely using lrange). */
    public Map<String, List<String>> listSnapshot() {
        Map<String, List<String>> copy = new HashMap<>();
        for (String key : lists.keySet()) {
            List<String> items = lrange(key, 0, -1);
            if (!items.isEmpty()) {
                copy.put(key, items);
            }
        }
        return copy;
    }

    /** A copy of all hashes. */
    public Map<String, Map<String, String>> hashSnapshot() {
        Map<String, Map<String, String>> copy = new HashMap<>();
        for (Map.Entry<String, ConcurrentHashMap<String, String>> e : hashes.entrySet()) {
            copy.put(e.getKey(), new HashMap<>(e.getValue()));
        }
        return copy;
    }

    // used when loading a snapshot at startup

    public void loadString(String key, ValueEntry entry) {
        data.put(key, entry);
    }

    public void loadList(String key, List<String> items) {
        lists.put(key, new LinkedList<>(items));
    }

    public void loadHash(String key, Map<String, String> fields) {
        hashes.put(key, new ConcurrentHashMap<>(fields));
    }
}