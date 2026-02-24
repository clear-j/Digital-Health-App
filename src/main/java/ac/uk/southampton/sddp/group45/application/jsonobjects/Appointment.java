package ac.uk.southampton.sddp.group45.application.jsonobjects;

import java.sql.Timestamp;

public class Appointment {
    private Integer id;
    private String physicianId;
    private String patientId;
    private Timestamp start;
    private Integer duration;

    // UI-specific fields for local mock mode
    private Timestamp end;
    private String clinicianName;
    private String patientName;

    public Appointment() {}

    // --- Setters (Critical for Controller mapping) ---
    public void setId(Integer id) { this.id = id; }
    public void setStart(Timestamp start) { this.start = start; }

    // UI needs end time, not just duration
    public void setEnd(Timestamp end) { this.end = end; }

    // Allow setting doctor name directly for UI display
    public void setClinicianName(String name) {
        this.clinicianName = name;
        this.physicianId = name; // Fallback compatibility
    }

    public void setPatientName(String name) { this.patientName = name; }
    public void setDuration(Integer duration) { this.duration = duration; }
    public void setPhysicianId(String id) { this.physicianId = id; }
    public void setPatientId(String id) { this.patientId = id; }

    // --- Getters ---
    public Integer getId() { return id; }
    public Timestamp getStart() { return start; }
    public Timestamp getEnd() { return end; }
    public String getClinicianName() { return clinicianName; }
    public String getPatientName() { return patientName; }
    public Integer getDuration() { return duration; }
    public String getPhysicianId() { return physicianId; }
    public String getPatientId() { return patientId; }

    @Override
    public String toString() {
        // Format for ListView display
        String timeStr = (start != null) ? start.toString().substring(0, 16) : "?";
        String docStr = (clinicianName != null) ? clinicianName : "Unknown Dr";
        return timeStr + " - " + docStr;
    }
}