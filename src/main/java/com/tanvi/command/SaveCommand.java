package com.tanvi.command;

import com.tanvi.persistence.SnapshotManager;
import com.tanvi.protocol.RespWriter;

import java.io.IOException;
import java.util.List;

public class SaveCommand implements Command {

    private final SnapshotManager snapshots;

    public SaveCommand(SnapshotManager snapshots) {
        this.snapshots = snapshots;
    }

    @Override
    public String execute(List<String> args) {
        try {
            snapshots.save();
            return RespWriter.simpleString("OK");
        } catch (IOException e) {
            return RespWriter.error("save failed: " + e.getMessage());
        }
    }
}