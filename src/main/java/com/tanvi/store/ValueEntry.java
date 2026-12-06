package com.tanvi.store;

public class ValueEntry {

    public static final long NO_EXPIRY = -1;

    private final String value;
    private final long expiresAtMillis;      // absolute time, or NO_EXPIRY

    public ValueEntry(String value, long expiresAtMillis) {
        this.value = value;
        this.expiresAtMillis = expiresAtMillis;
    }

    public String getValue() {
        return value;
    }

    public long getExpiresAtMillis() {
        return expiresAtMillis;
    }

    public boolean hasExpiry() {
        return expiresAtMillis != NO_EXPIRY;
    }

    public boolean isExpired(long nowMillis) {
        return hasExpiry() && nowMillis >= expiresAtMillis;
    }

    public ValueEntry withExpiry(long newExpiresAtMillis) {
        return new ValueEntry(value, newExpiresAtMillis);
    }
}