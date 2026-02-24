package ac.uk.southampton.sddp.group45.application;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class TimeSlot {
    private static int nextId = 1;
    private int id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String doctorName;
    private boolean booked;
    private String patientName;
    private String type;

    public TimeSlot(LocalDateTime startTime, LocalDateTime endTime, String doctorName) {
        this.id = nextId++;
        this.startTime = startTime;
        this.endTime = endTime;
        this.doctorName = doctorName;
        this.booked = false;
    }

    public synchronized boolean book(String patientName, String type) {
        if (booked) return false;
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

    public boolean isAvailable() { return !booked; }
    public boolean isBooked() { return booked; }
    public int getId() { return id; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public String getDoctorName() { return doctorName; }
    public String getPatientName() { return patientName; }
    public String getType() { return type; }

    public boolean conflictsWith(TimeSlot other) {
        return this.startTime.isBefore(other.endTime) && this.endTime.isAfter(other.startTime);
    }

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

    @Override
    public String toString() {
        String status = booked ? "[BOOKED]" : "[AVAILABLE]";
        return startTime.format(DateTimeFormatter.ofPattern("MMM dd", Locale.ENGLISH)) + " " + formatTimeOnly() + " - " + doctorName + " " + status;
    }
}