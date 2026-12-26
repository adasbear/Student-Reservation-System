package model;

import java.io.Serializable;
import java.util.HashSet;

// Represents one computer in the lab
public class Computer implements Serializable {
    private static final long serialVersionUID = 1L;

    private String computerId;
    private String name;
    private String room;
    private ComputerStatus status;
    private HashSet<String> installedSoftware;

    public Computer(String computerId, String name, String room, ComputerStatus status) {
        this.computerId = computerId;
        this.name = name;
        this.room = room;
        this.status = status;
        this.installedSoftware = new HashSet<>();
    }

    public String getComputerId() {
        return computerId;
    }

    public String getName() {
        return name;
    }

    public String getRoom() {
        return room;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public ComputerStatus getStatus() {
        return status;
    }

    public void setStatus(ComputerStatus status) {
        this.status = status;
    }

    public HashSet<String> getInstalledSoftware() {
        return installedSoftware;
    }

    public void addSoftware(String software) {
        if (software != null && !software.trim().isEmpty()) {
            installedSoftware.add(software.trim());
        }
    }

    public boolean hasSoftware(String query) {
        for (String sw : installedSoftware) {
            if (sw.equalsIgnoreCase(query.trim())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return computerId + " | " + name + " | " + room + " | " + status + " | Software: " + installedSoftware;
    }
}
