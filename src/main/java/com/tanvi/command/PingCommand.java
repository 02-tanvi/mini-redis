package com.tanvi.command;

import com.tanvi.command.Command;
import com.tanvi.protocol.RespWriter;

import java.util.List;

public class PingCommand implements Command {
    @Override
    public String execute(List<String> args) {
        if (args.isEmpty()) {
            return RespWriter.simpleString("PONG");
        }
        return RespWriter.bulkString(args.get(0));   // real Redis: PING hello -> "hello"
    }
}