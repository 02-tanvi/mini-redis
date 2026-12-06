package com.tanvi.command;

import com.tanvi.protocol.RespWriter;
import com.tanvi.store.DataStore;

import java.util.List;

public class DelCommand implements Command {

    private final DataStore store;

    public DelCommand(DataStore store) {
        this.store = store;
    }

    @Override
    public String execute(List<String> args) {
        if (args.isEmpty()) {
            return RespWriter.error("wrong number of arguments for 'del' command");
        }
        int deleted = 0;
        for (String key : args) {                 // DEL a b c removes several keys
            if (store.delete(key)) {
                deleted++;
            }
        }
        return RespWriter.integer(deleted);       // real Redis returns how many were removed
    }
}