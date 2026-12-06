package com.tanvi.command;

import java.util.List;

public interface Command {
    /**
     * @param args the arguments after the command name.
     *             For "SET name Tanvi" this is ["name", "Tanvi"].
     * @return the complete RESP reply to send to the client
     */
    String execute(List<String> args);
}