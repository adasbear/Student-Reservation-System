package service;

import model.Computer;
import model.ComputerStatus;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

// Manages all 120 computers in the lab
public class LabService implements Serializable {
    private static final long serialVersionUID = 1L;

    private ArrayList<Computer> computers = new ArrayList<>();
    private HashMap<String, Computer> computerMap = new HashMap<>();

    public LabService() {
        // Create 120 computers across Lab-A, Lab-B, and Lab-C
        for (int i = 1; i <= 120; i++) {
            String id = String.format("PC-%03d", i);
            String name = "LabPC-" + i;
            String room;
            if (i <= 40) {
                room = "Lab-A";
            } else if (i <= 80) {
                room = "Lab-B";
            } else {
                room = "Lab-C";
            }

            ComputerStatus status = ComputerStatus.AVAILABLE;
            if (i % 25 == 0) {
                status = ComputerStatus.FAILED;
            } else if (i % 19 == 0) {
                status = ComputerStatus.UNDER_MAINTENANCE;
            } else if (i % 15 == 0) {
                status = ComputerStatus.OCCUPIED;
            }

            Computer pc = new Computer(id, name, room, status);
            pc.addSoftware("MS Office");
            if (i % 2 == 0) {
                pc.addSoftware("Java");
            }
            if (i % 3 == 0) {
                pc.addSoftware("Python");
            }
            if (i % 5 == 0) {
                pc.addSoftware("MATLAB");
            }
            computers.add(pc);
            computerMap.put(id, pc);
        }
    }

    // Replace all computers with the given list (used when loading from the database)
    public void loadComputers(ArrayList<Computer> loaded) {
        computers.clear();
        computerMap.clear();
        if (loaded == null) {
            return;
        }
        for (Computer pc : loaded) {
            if (pc != null && pc.getComputerId() != null) {
                computers.add(pc);
                computerMap.put(pc.getComputerId(), pc);
            }
        }
    }

    public ArrayList<Computer> getAllComputers() {
        return computers;
    }

    // Return only computers that are available right now
    public ArrayList<Computer> getAvailableComputers() {
        ArrayList<Computer> list = new ArrayList<>();
        for (Computer pc : computers) {
            if (pc.getStatus() == ComputerStatus.AVAILABLE) {
                list.add(pc);
            }
        }
        return list;
    }

    // Find available computers that have the given software
    public ArrayList<Computer> searchBySoftware(String software) {
        ArrayList<Computer> matches = new ArrayList<>();
        for (Computer pc : computers) {
            if (pc.getStatus() == ComputerStatus.AVAILABLE && pc.hasSoftware(software)) {
                matches.add(pc);
            }
        }
        return matches;
    }

    public Computer findById(String id) {
        if (id == null) {
            return null;
        }
        return computerMap.get(id.trim().toUpperCase());
    }

    public boolean addComputer(String id, String name, String room) {
        String key = id.trim().toUpperCase();
        if (computerMap.containsKey(key)) {
            return false;
        }
        Computer pc = new Computer(key, name.trim(), room.trim(), ComputerStatus.AVAILABLE);
        computers.add(pc);
        computerMap.put(key, pc);
        return true;
    }

    // Remove a computer from the lab by id
    public boolean removeComputer(String id) {
        Computer pc = findById(id);
        if (pc == null) {
            return false;
        }
        computers.remove(pc);
        computerMap.remove(pc.getComputerId());
        return true;
    }

    // Change the name and room of a computer by id
    public boolean editComputer(String id, String newName, String newRoom) {
        Computer pc = findById(id);
        if (pc == null || newName == null || newRoom == null) {
            return false;
        }
        if (newName.trim().isEmpty() || newRoom.trim().isEmpty()) {
            return false;
        }
        pc.setName(newName.trim());
        pc.setRoom(newRoom.trim());
        return true;
    }

    // Add software to a computer (ignores case and does not add duplicates)
    public boolean addSoftware(String id, String sw) {
        Computer pc = findById(id);
        if (pc == null || sw == null || sw.trim().isEmpty()) {
            return false;
        }
        if (pc.hasSoftware(sw)) {
            return false;
        }
        pc.addSoftware(sw.trim());
        return true;
    }

    // Remove software from a computer (ignores case)
    public boolean removeSoftware(String id, String sw) {
        Computer pc = findById(id);
        if (pc == null || sw == null || sw.trim().isEmpty()) {
            return false;
        }
        java.util.Iterator<String> it = pc.getInstalledSoftware().iterator();
        while (it.hasNext()) {
            String existing = it.next();
            if (existing.equalsIgnoreCase(sw.trim())) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    // Change the status of a computer by id
    public boolean updateComputerStatus(String id, ComputerStatus status) {
        Computer pc = findById(id);
        if (pc == null || status == null) {
            return false;
        }
        pc.setStatus(status);
        return true;
    }

    public int countByStatus(ComputerStatus status) {
        int count = 0;
        for (Computer pc : computers) {
            if (pc.getStatus() == status) {
                count++;
            }
        }
        return count;
    }
}
