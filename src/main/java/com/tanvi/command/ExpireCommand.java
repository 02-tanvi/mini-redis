package com.tanvi.command;

import com.tanvi.protocol.RespWriter;
import com.tanvi.store.DataStore;

import java.util.List;

public class ExpireCommand implements Command {

    private final DataStore store;

    public ExpireCommand(DataStore store) {
        this.store = store;
    }

    @Override
    public String execute(List<String> args) {
        if (args.size() != 2) {
            return RespWriter.error("wrong number of arguments for 'expire' command");
        }
        long seconds;
        try {
            seconds = Long.parseLong(args.get(1));
        } catch (NumberFormatException e) {
            return RespWriter.error("value is not an integer or out of range");
        }

        if (seconds <= 0) {                               // same as Redis: deletes the key
            return RespWriter.integer(store.delete(args.get(0)) ? 1 : 0);
        }
        return RespWriter.integer(store.expire(args.get(0), seconds) ? 1 : 0);
    }
}