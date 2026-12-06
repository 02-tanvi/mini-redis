package com.tanvi.command;

import com.tanvi.protocol.RespWriter;
import com.tanvi.store.DataStore;

import java.util.List;

public class GetCommand implements Command {

    private final DataStore store;

    public GetCommand(DataStore store) {
        this.store = store;
    }

    @Override
    public String execute(List<String> args) {
        if (args.size() != 1) {
            return RespWriter.error("wrong number of arguments for 'get' command");
        }
        String value = store.get(args.get(0));
        if (value == null) {
            return RespWriter.nullBulk();         // shows as (nil) in redis-cli
        }
        return RespWriter.bulkString(value);
    }
}