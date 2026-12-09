package com.tanvi.command;

import com.tanvi.protocol.RespWriter;
import com.tanvi.store.DataStore;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HSetCommand implements Command {

    private final DataStore store;

    public HSetCommand(DataStore store) {
        this.store = store;
    }

    @Override
    public String execute(List<String> args) {
        // HSET key field value [field value ...]  -> size must be odd and at least 3
        if (args.size() < 3 || args.size() % 2 == 0) {
            return RespWriter.error("wrong number of arguments for 'hset' command");
        }
        Map<String, String> fields = new LinkedHashMap<>();
        for (int i = 1; i < args.size(); i += 2) {
            fields.put(args.get(i), args.get(i + 1));
        }
        return RespWriter.integer(store.hset(args.get(0), fields));
    }
}