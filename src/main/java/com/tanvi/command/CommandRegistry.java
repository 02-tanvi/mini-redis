package com.tanvi.command;

import com.tanvi.protocol.RespWriter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CommandRegistry {

    private final Map<String, Command> commands = new HashMap<>();

    public void register(String name, Command command) {
        commands.put(name.toUpperCase(), command);
    }

    /**
     * Takes the full parsed command, e.g. ["set", "name", "Tanvi"],
     * finds the right Command and returns the reply.
     */
    public String execute(List<String> parts) {
        String name = parts.get(0).toUpperCase();
        Command command = commands.get(name);

        if (command == null) {
            return RespWriter.error("unknown command '" + parts.get(0) + "'");
        }

        List<String> args = parts.subList(1, parts.size());   // everything after the name
        return command.execute(args);
    }
}