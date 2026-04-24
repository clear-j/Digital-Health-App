package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
import ac.uk.southampton.sddp.group45.application.jsonobjects.Booking;
import ac.uk.southampton.sddp.group45.application.models.AppointmentModel;
import ac.uk.southampton.sddp.group45.application.models.BookingModel;
import javafx.fxml.FXML;
import javafx.scene.text.Text;

import java.time.temporal.ChronoUnit;

public class AppointmentInformationController extends Controller {
    @FXML
    private Text type;

    @FXML
    private Text physician;

    @FXML
    private Text start;

    @FXML
    private Text end;

    @FXML
    private Text duration;

    private final BookingModel bookingModel;

    public AppointmentInformationController(ViewController viewController, APIController apiController, BookingModel bookingModel) {
        super(viewController, apiController);

        this.bookingModel = bookingModel;
    }

    @Override
    protected void load() {
        Booking selectedAppointment = bookingModel.getSelectedBooking();

        type.setText(selectedAppointment.getBookingType().getName());
        physician.setText(selectedAppointment.getAppointment().getPhysician().getName());
        start.setText(selectedAppointment.getAppointment().getStart().toString());
        end.setText(selectedAppointment.getAppointment().getEnd().toString());
        duration.setText(ChronoUnit.MINUTES.between(selectedAppointment.getAppointment().getStart(), selectedAppointment.getAppointment().getEnd()) + " minutes");
    }

    @Override
    protected void unload() {

    }
}
