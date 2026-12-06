package com.tanvi.protocol;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class RespParser {

    /**
     * Reads one full command from the stream.
     * Example: *3\r\n$3\r\nSET\r\n$4\r\nname\r\n$5\r\nTanvi\r\n -> ["SET", "name", "Tanvi"]
     * Returns null if the client disconnected.
     */
    public static List<String> parseCommand(BufferedReader in) throws IOException {
        String header = in.readLine();
        if (header == null) {
            return null;                              // client closed the connection
        }
        if (header.isEmpty() || header.charAt(0) != '*') {
            throw new IOException("Protocol error: expected '*' but got: " + header);
        }

        int count = parseNumber(header);              // number of items in the command
        List<String> parts = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            String lengthLine = in.readLine();
            if (lengthLine == null) {
                return null;
            }
            if (lengthLine.isEmpty() || lengthLine.charAt(0) != '$') {
                throw new IOException("Protocol error: expected '$' but got: " + lengthLine);
            }

            int length = parseNumber(lengthLine);     // number of characters in the value

            char[] buffer = new char[length];
            int read = 0;
            while (read < length) {
                int n = in.read(buffer, read, length - read);
                if (n == -1) {
                    return null;                      // disconnected in the middle of a command
                }
                read += n;
            }
            in.readLine();                            // consume the trailing \r\n

            parts.add(new String(buffer));
        }
        return parts;
    }

    // "*3" -> 3, "$5" -> 5
    private static int parseNumber(String line) throws IOException {
        try {
            return Integer.parseInt(line.substring(1));
        } catch (NumberFormatException e) {
            throw new IOException("Protocol error: invalid number in: " + line);
        }
    }
}