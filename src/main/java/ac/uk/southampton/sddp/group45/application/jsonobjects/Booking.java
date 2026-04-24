package ac.uk.southampton.sddp.group45.application.jsonobjects;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@EqualsAndHashCode
public class Booking {
    private Integer id;
    private Appointment appointment;
    private Integer type;
    private User patient;
    private BookingType bookingType;

    public Booking(User patient, Integer type) {
        this.patient = patient;
        this.type = type;
    }

    public Booking(Integer id, User patient, Integer type) {
        this.id = id;
        this.patient = patient;
        this.type = type;
    }

    public String toString() {
        return bookingType.getName() + " starting at " + appointment.getStart().toLocalTime() + " with " + appointment.getPhysician().getName();
    }
}

