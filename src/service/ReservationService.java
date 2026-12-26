package service;

import model.Computer;
import model.ComputerStatus;
import model.Reservation;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

// Handles creating and cancelling computer reservations
public class ReservationService implements Serializable {
    private static final long serialVersionUID = 1L;

    private ArrayList<Reservation> allReservations = new ArrayList<>();
    private HashMap<String, ArrayList<Reservation>> reservationsByComputer = new HashMap<>();
    private int nextId = 1;

    // Store a time range in minutes from midnight, or null if the text is not a valid range
    private static int[] parseRange(String slot) {
        if (slot == null) {
            return null;
        }
        String text = slot.trim();
        String[] parts = text.split("-");
        if (parts.length != 2) {
            return null;
        }
        int start = parseTime(parts[0].trim());
        int end = parseTime(parts[1].trim());
        if (start < 0 || end < 0) {
            return null;
        }
        return new int[]{start, end};
    }

    // Convert HH:MM to minutes, or -1 if it is not a valid time
    private static int parseTime(String text) {
        String[] p = text.split(":");
        if (p.length != 2) {
            return -1;
        }
        try {
            int hour = Integer.parseInt(p[0].trim());
            int minute = Integer.parseInt(p[1].trim());
            if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
                return -1;
            }
            return hour * 60 + minute;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // Reserve a computer if there is no time conflict
    public String reserveComputer(Computer pc, String username, String timeSlot) {
        if (pc == null) {
            return "Computer not found.";
        }
        for (Reservation r : allReservations) {
            if (r.isActive() && r.getUsername() != null && r.getUsername().equalsIgnoreCase(username)) {
                return "You already have a reservation for " + r.getComputerId()
                        + ". Cancel it first before making a new one.";
            }
        }
        if (pc.getStatus() == ComputerStatus.FAILED || pc.getStatus() == ComputerStatus.UNDER_MAINTENANCE) {
            return "Cannot reserve " + pc.getComputerId() + " because it is " + pc.getStatus() + ".";
        }

        int[] newRange = parseRange(timeSlot);
        if (newRange != null && newRange[0] >= newRange[1]) {
            return "Time slot must start before it ends (example: 09:00-11:00).";
        }

        ArrayList<Reservation> list = reservationsByComputer.get(pc.getComputerId());
        if (list != null) {
            for (Reservation r : list) {
                if (!r.isActive()) {
                    continue;
                }
                int[] oldRange = parseRange(r.getTimeSlot());
                boolean clash;
                if (newRange != null && oldRange != null && oldRange[0] < oldRange[1]) {
                    // Both slots are real time ranges: check real overlap
                    clash = newRange[0] < oldRange[1] && oldRange[0] < newRange[1];
                } else {
                    // Fall back to the old exact-text check
                    clash = r.getTimeSlot().equalsIgnoreCase(timeSlot.trim());
                }
                if (clash) {
                    return "Sorry, " + pc.getComputerId() + " is already reserved for " + r.getTimeSlot()
                            + ", which clashes with " + timeSlot.trim() + ".";
                }
            }
        } else {
            list = new ArrayList<>();
            reservationsByComputer.put(pc.getComputerId(), list);
        }

        String resId = "RES-" + nextId;
        nextId++;
        Reservation reservation = new Reservation(resId, pc.getComputerId(), username, timeSlot.trim());
        list.add(reservation);
        allReservations.add(reservation);
        pc.setStatus(ComputerStatus.RESERVED);

        return "Reservation confirmed! Your ID is " + resId + " for " + pc.getComputerId() + " (" + timeSlot.trim() + ").";
    }

    // Replace all reservations with the given list and continue IDs after the highest one
    public void loadReservations(ArrayList<Reservation> loaded) {
        allReservations.clear();
        reservationsByComputer.clear();
        int maxId = 0;
        if (loaded != null) {
            for (Reservation r : loaded) {
                if (r == null) {
                    continue;
                }
                allReservations.add(r);
                ArrayList<Reservation> list = reservationsByComputer.get(r.getComputerId());
                if (list == null) {
                    list = new ArrayList<>();
                    reservationsByComputer.put(r.getComputerId(), list);
                }
                list.add(r);
                int number = idNumber(r.getReservationId(), "RES-");
                if (number > maxId) {
                    maxId = number;
                }
            }
        }
        nextId = maxId + 1;
    }

    // Read the number part of an ID like RES-3
    private static int idNumber(String id, String prefix) {
        if (id == null) {
            return 0;
        }
        String text = id.trim();
        if (text.startsWith(prefix)) {
            text = text.substring(prefix.length());
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public ArrayList<Reservation> getReservationsForStudent(String username) {
        ArrayList<Reservation> mine = new ArrayList<>();
        for (Reservation r : allReservations) {
            if (r.getUsername().equalsIgnoreCase(username) && r.isActive()) {
                mine.add(r);
            }
        }
        return mine;
    }

    public ArrayList<Reservation> getAllReservations() {
        return allReservations;
    }

    public int getActiveReservationCount() {
        int count = 0;
        for (Reservation r : allReservations) {
            if (r.isActive()) {
                count++;
            }
        }
        return count;
    }

    // Cancel all active reservations for one computer (used when the computer is removed)
    public int cancelAllForComputer(String computerId) {
        if (computerId == null) {
            return 0;
        }
        int cancelled = 0;
        ArrayList<Reservation> list = reservationsByComputer.get(computerId.trim().toUpperCase());
        if (list != null) {
            for (Reservation r : list) {
                if (r.isActive()) {
                    r.cancel();
                    cancelled++;
                }
            }
        }
        return cancelled;
    }

    // Cancel an active reservation owned by the student
    public boolean cancelReservation(String reservationId, String username, LabService labService) {
        for (Reservation r : allReservations) {
            if (r.getReservationId().equalsIgnoreCase(reservationId.trim())
                    && r.getUsername().equalsIgnoreCase(username)
                    && r.isActive()) {
                r.cancel();
                Computer pc = labService.findById(r.getComputerId());
                if (pc != null && pc.getStatus() == ComputerStatus.RESERVED) {
                    pc.setStatus(ComputerStatus.AVAILABLE);
                }
                return true;
            }
        }
        return false;
    }
}
