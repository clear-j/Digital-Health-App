package ac.uk.southampton.sddp.group45.application.jsonobjects;

import lombok.*;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Appointment {
    private Integer id;
    private LocalDateTime start;
    private LocalDateTime end;
    private User physician;
    private String notes;

    public String toString() {
        return "Appointment with " + physician.getName() + " starting at " + start.toLocalTime().toString();
    }
}
