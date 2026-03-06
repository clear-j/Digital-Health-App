package ac.uk.southampton.sddp.group45.application.jsonobjects;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class Appointment {
    private Integer id;

    private String physicianId;

    private String patientId;

    private LocalDateTime start;

    private Integer duration;

    private User physician;

    private User patient;

    public LocalDateTime getStart() {
        return start;
    }

    public void setStart(LocalDateTime start) {
        this.start = start;
    }

    public Integer getId() {
        return id;
    }

    public String getPhysicianId() {
        return physicianId;
    }

    public void setPhysicianId(String physicianId) {
        this.physicianId = physicianId;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public Integer getDuration() {
        return duration;
    }

    public Integer duration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public User getPhysician() {
        return physician;
    }

    public void setPhysician(User physician) {
        this.physician = physician;
    }

    public User getPatient() {
        return patient;
    }

    public void setPatient(User patient) {
        this.patient = patient;
    }

    public String toString() {
        return physician.name()+ " - " + start + " - " + duration;
    }
}
