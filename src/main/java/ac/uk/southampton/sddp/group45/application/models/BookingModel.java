package ac.uk.southampton.sddp.group45.application.models;

import ac.uk.southampton.sddp.group45.application.controllers.APIController;
import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
import ac.uk.southampton.sddp.group45.application.jsonobjects.Booking;
import lombok.Getter;
import lombok.Setter;

public class BookingModel extends Model {
    @Getter
    @Setter
    private Booking selectedBooking = null;

    @Getter
    private Booking currentBooking;
    @Getter
    private Booking nextBooking;

    public BookingModel(APIController apiController) {
        super(apiController);
    }

    public void updateCurrentBooking() {
        currentBooking = apiController.getActiveBooking().getResponse();
    }

    public void updateNextBooking() {
        nextBooking = apiController.getNextBooking().getResponse();
    }
}
