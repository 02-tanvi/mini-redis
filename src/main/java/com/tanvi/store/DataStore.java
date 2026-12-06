package com.tanvi.store;

import java.util.concurrent.ConcurrentHashMap;

public class DataStore {

    // Safe for many client threads reading and writing at the same time
    private final ConcurrentHashMap<String, String> data = new ConcurrentHashMap<>();

    public void set(String key, String value) {
        data.put(key, value);
    }

    public String get(String key) {
        return data.get(key);               // null if the key doesn't exist
    }

    public boolean delete(String key) {
        return data.remove(key) != null;    // true if something was actually removed
    }
}