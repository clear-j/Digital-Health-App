package ac.uk.southampton.sddp.group45.application.jsonobjects;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString(exclude = "patient")
@NoArgsConstructor
@EqualsAndHashCode
public class Booking {
    private Integer id;

    private Appointment appointment;

    private Integer type;

    private User patient;

    public Booking(User patient, Integer type) {
        this.patient = patient;
        this.type = type;
    }

    public Booking(Integer id, User patient, Integer type) {
        this.id = id;
        this.patient = patient;
        this.type = type;
    }
}

