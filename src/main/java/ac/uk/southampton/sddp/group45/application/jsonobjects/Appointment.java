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
    private Integer duration;
    private User physician;
    private Booking booking;

    public String toString() {
        return physician.getName() +
                " - " +
                start.toString() +
                " - " +
                start.plusMinutes(duration).toString();
    }
}
