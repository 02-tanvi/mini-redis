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
        if (args.size() != 2) {
            return RespWriter.error("wrong number of arguments for 'set' command");
        }
        store.set(args.get(0), args.get(1));
        return RespWriter.simpleString("OK");
    }
}