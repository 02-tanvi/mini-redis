package com.tanvi.command;

import com.tanvi.protocol.RespWriter;
import com.tanvi.store.DataStore;

import java.util.List;

public class TtlCommand implements Command {

    private final DataStore store;

    public TtlCommand(DataStore store) {
        this.store = store;
    }

    @Override
    public String execute(List<String> args) {
        if (args.size() != 1) {
            return RespWriter.error("wrong number of arguments for 'ttl' command");
        }
        return RespWriter.integer(store.ttl(args.get(0)));
    }
}