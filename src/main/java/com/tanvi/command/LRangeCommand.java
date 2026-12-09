package com.tanvi.command;

import com.tanvi.protocol.RespWriter;
import com.tanvi.store.DataStore;

import java.util.List;

public class LRangeCommand implements Command {

    private final DataStore store;

    public LRangeCommand(DataStore store) {
        this.store = store;
    }

    @Override
    public String execute(List<String> args) {
        if (args.size() != 3) {
            return RespWriter.error("wrong number of arguments for 'lrange' command");
        }
        int start;
        int stop;
        try {
            start = Integer.parseInt(args.get(1));
            stop = Integer.parseInt(args.get(2));
        } catch (NumberFormatException e) {
            return RespWriter.error("value is not an integer or out of range");
        }
        return RespWriter.array(store.lrange(args.get(0), start, stop));
    }
}