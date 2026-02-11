package ac.uk.southampton.sddp.group45.application;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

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

    // Main booking methods
    public synchronized boolean book(String patientName, String type) {
        if (booked) {
            return false;
        }
        this.booked = true;
        this.patientName = patientName;
        this.type = type;
        return true;
    }

    public synchronized void cancel() {
        this.booked = false;
        this.patientName = null;
        this.type = null;
    }

    // Status check methods
    public boolean isAvailable() {
        return !booked;
    }

    public boolean isBooked() {
        return booked;
    }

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

    public String getPatientName() {
        return patientName;
    }

    public String getType() {
        return type;
    }

    // Formatting methods
    public String formatTime() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return startTime.format(fmt) + " - " + endTime.format(fmt);
    }

    public String formatTimeOnly() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        return startTime.format(fmt) + " - " + endTime.format(fmt);
    }

    public String formatDate() {
        return startTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    public String formatDateShort() {
        // Force English locale for consistent date format across all systems
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd", Locale.ENGLISH);
        return startTime.format(fmt);
    }

    @Override
    public String toString() {
        String status = booked ? "[BOOKED]" : "[AVAILABLE]";
        String date = formatDateShort();
        String time = formatTimeOnly();
        String doctor = "Dr. " + doctorName;

        // Combine all parts
        return date + " " + time + " - " + doctor + " " + status;
    }
}