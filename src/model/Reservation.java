package model;

// Stores a computer reservation made by a student
public class Reservation {
    private String reservationId;
    private String computerId;
    private String username;
    private String timeSlot;
    private boolean active;

    public Reservation(String reservationId, String computerId, String username, String timeSlot) {
        this.reservationId = reservationId;
        this.computerId = computerId;
        this.username = username;
        this.timeSlot = timeSlot;
        this.active = true;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getComputerId() {
        return computerId;
    }

    public String getUsername() {
        return username;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public boolean isActive() {
        return active;
    }

    public void cancel() {
        this.active = false;
    }

    @Override
    public String toString() {
        String state = active ? "Active" : "Cancelled";
        return reservationId + " | " + computerId + " | Student: " + username + " | " + timeSlot + " | " + state;
    }
}
