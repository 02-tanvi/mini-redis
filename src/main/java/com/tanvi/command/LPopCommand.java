package com.tanvi.command;

import com.tanvi.protocol.RespWriter;
import com.tanvi.store.DataStore;

import java.util.List;

public class LPopCommand implements Command {

    private final DataStore store;

    public LPopCommand(DataStore store) {
        this.store = store;
    }

    @Override
    public String execute(List<String> args) {
        if (args.size() != 1) {
            return RespWriter.error("wrong number of arguments for 'lpop' command");
        }
        String value = store.lpop(args.get(0));
        return value == null ? RespWriter.nullBulk() : RespWriter.bulkString(value);
    }
}