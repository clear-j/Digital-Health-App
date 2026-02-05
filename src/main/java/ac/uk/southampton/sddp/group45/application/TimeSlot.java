package ac.uk.southampton.sddp.group45.application;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// TimeSlot class - Represents a bookable appointment slot (User Story #1 & #5)
public class TimeSlot {
    // Auto-increment ID
    private static int nextId = 1;

    // Basic information
    private int id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String doctorName;

    // Booking information
    private boolean booked;
    private String patientName;
    private String type;

    // Constructor - Used when clinician creates availability
    public TimeSlot(LocalDateTime startTime, LocalDateTime endTime, String doctorName) {
        this.id = nextId++;
        this.startTime = startTime;
        this.endTime = endTime;
        this.doctorName = doctorName;
        this.booked = false;
        this.patientName = null;
        this.type = null;
    }

    // Book this time slot (synchronized for thread safety)
    public synchronized boolean book(String patientName, String type) {
        if (booked) {
            return false;
        }
        this.booked = true;
        this.patientName = patientName;
        this.type = type;
        return true;
    }

    // Cancel booking
    public synchronized void cancel() {
        this.booked = false;
        this.patientName = null;
        this.type = null;
    }

    // Check if available
    public boolean isAvailable() {
        return !booked;
    }

    // Check if this slot conflicts with another
    public boolean conflictsWith(TimeSlot other) {
        return this.startTime.isBefore(other.endTime) &&
                this.endTime.isAfter(other.startTime);
    }

    // Getters
    public int getId() {
        return id;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public boolean isBooked() {
        return booked;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getType() {
        return type;
    }

    // Format time for display (e.g., "2025-02-04 14:00 - 15:00")
    public String formatTime() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return startTime.format(fmt) + " - " + endTime.format(fmt);
    }

    // Format time only (e.g., "14:00 - 15:00")
    public String formatTimeOnly() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        return startTime.format(fmt) + " - " + endTime.format(fmt);
    }

    // Format date only (e.g., "2025-02-04")
    public String formatDate() {
        return startTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    // Override toString for ListView display in JavaFX
    @Override
    public String toString() {
        String status = booked ? "[BOOKED]" : "[AVAILABLE]";
        return formatTimeOnly() + " - Dr. " + doctorName + " " + status;
    }
}
