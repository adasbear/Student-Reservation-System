package service;

import model.Computer;
import model.ComputerStatus;
import model.Reservation;

import java.util.ArrayList;
import java.util.HashMap;

// Handles creating and cancelling computer reservations
public class ReservationService {
    private ArrayList<Reservation> allReservations = new ArrayList<>();
    private HashMap<String, ArrayList<Reservation>> reservationsByComputer = new HashMap<>();
    private int nextId = 1;

    // Reserve a computer if there is no time conflict
    public String reserveComputer(Computer pc, String username, String timeSlot) {
        if (pc == null) {
            return "Computer not found.";
        }
        if (pc.getStatus() == ComputerStatus.FAILED || pc.getStatus() == ComputerStatus.UNDER_MAINTENANCE) {
            return "Cannot reserve " + pc.getComputerId() + " because it is " + pc.getStatus() + ".";
        }

        ArrayList<Reservation> list = reservationsByComputer.get(pc.getComputerId());
        if (list != null) {
            for (Reservation r : list) {
                if (r.isActive() && r.getTimeSlot().equalsIgnoreCase(timeSlot.trim())) {
                    return "Sorry, " + pc.getComputerId() + " is already reserved for " + timeSlot.trim() + ".";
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
