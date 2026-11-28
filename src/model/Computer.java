package model;

// Represents one computer in the lab
public class Computer {
    private String computerId;
    private String name;
    private String room;
    private ComputerStatus status;

    public Computer(String computerId, String name, String room, ComputerStatus status) {
        this.computerId = computerId;
        this.name = name;
        this.room = room;
        this.status = status;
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

    public ComputerStatus getStatus() {
        return status;
    }

    public void setStatus(ComputerStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return computerId + " | " + name + " | " + room + " | " + status;
    }
}
