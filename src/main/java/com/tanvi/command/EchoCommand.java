package com.tanvi.command;

import com.tanvi.command.Command;
import com.tanvi.protocol.RespWriter;

import java.util.List;

public class EchoCommand implements Command {
    @Override
    public String execute(List<String> args) {
        if (args.size() != 1) {
            return RespWriter.error("wrong number of arguments for 'echo' command");
        }
        return RespWriter.bulkString(args.get(0));
    }
}