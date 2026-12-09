package com.tanvi.command;

import com.tanvi.protocol.RespWriter;
import com.tanvi.store.DataStore;

import java.util.List;

public class LPushCommand implements Command {

    private final DataStore store;

    public LPushCommand(DataStore store) {
        this.store = store;
    }

    @Override
    public String execute(List<String> args) {
        if (args.size() < 2) {
            return RespWriter.error("wrong number of arguments for 'lpush' command");
        }
        int length = store.lpush(args.get(0), args.subList(1, args.size()));
        return RespWriter.integer(length);
    }
}