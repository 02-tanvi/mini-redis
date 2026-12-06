package com.tanvi.command;

import com.tanvi.protocol.RespWriter;
import com.tanvi.store.DataStore;

import java.util.List;

public class SetCommand implements Command {

    private final DataStore store;

    public SetCommand(DataStore store) {
        this.store = store;
    }

    @Override
    public String execute(List<String> args) {
        // SET key value            -> 2 args
        // SET key value EX seconds -> 4 args
        if (args.size() == 2) {
            store.set(args.get(0), args.get(1));
            return RespWriter.simpleString("OK");
        }

        if (args.size() == 4 && args.get(2).equalsIgnoreCase("EX")) {
            long seconds;
            try {
                seconds = Long.parseLong(args.get(3));
            } catch (NumberFormatException e) {
                return RespWriter.error("value is not an integer or out of range");
            }
            if (seconds <= 0) {
                return RespWriter.error("invalid expire time in 'set' command");
            }
            store.set(args.get(0), args.get(1), seconds);
            return RespWriter.simpleString("OK");
        }

        return RespWriter.error("syntax error");
    }
}