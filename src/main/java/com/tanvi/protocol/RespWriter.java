package com.tanvi.protocol;

import java.util.List;

public class RespWriter {

    private static final String CRLF = "\r\n";

    // +PONG\r\n
    public static String simpleString(String s) {
        return "+" + s + CRLF;
    }

    // $5\r\nhello\r\n
    public static String bulkString(String s) {
        return "$" + s.length() + CRLF + s + CRLF;
    }

    // $-1\r\n  (used when a key does not exist)
    public static String nullBulk() {
        return "$-1" + CRLF;
    }

    // :42\r\n
    public static String integer(long n) {
        return ":" + n + CRLF;
    }

    // -ERR something went wrong\r\n
    public static String error(String message) {
        return "-ERR " + message + CRLF;
    }

    // *2\r\n$1\r\na\r\n$1\r\nb\r\n  (used later for LRANGE)
    public static String array(List<String> items) {
        StringBuilder sb = new StringBuilder();
        sb.append("*").append(items.size()).append(CRLF);
        for (String item : items) {
            sb.append(bulkString(item));
        }
        return sb.toString();
    }
}