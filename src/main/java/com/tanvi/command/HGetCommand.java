package com.tanvi.command;

import com.tanvi.protocol.RespWriter;
import com.tanvi.store.DataStore;

import java.util.List;

public class HGetCommand implements Command {

    private final DataStore store;

    public HGetCommand(DataStore store) {
        this.store = store;
    }

    @Override
    public String execute(List<String> args) {
        if (args.size() != 2) {
            return RespWriter.error("wrong number of arguments for 'hget' command");
        }
        String value = store.hget(args.get(0), args.get(1));
        return value == null ? RespWriter.nullBulk() : RespWriter.bulkString(value);
    }
}