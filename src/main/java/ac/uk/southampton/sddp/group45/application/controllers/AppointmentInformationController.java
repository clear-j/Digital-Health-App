package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
import ac.uk.southampton.sddp.group45.application.jsonobjects.Booking;
import ac.uk.southampton.sddp.group45.application.models.AppointmentModel;
import javafx.fxml.FXML;
import javafx.scene.text.Text;

public class AppointmentInformationController extends Controller {
    @FXML
    private Text physician;

    @FXML
    private Text start;

    @FXML
    private Text end;

    @FXML
    private Text duration;

    private final AppointmentModel appointmentModel;

    public AppointmentInformationController(ViewController viewController, APIController apiController, AppointmentModel appointmentModel) {
        super(viewController, apiController);

        this.appointmentModel = appointmentModel;
    }

    @Override
    protected void load() {
        Appointment selectedAppointment = appointmentModel.getSelectedAppointment();

        physician.setText(selectedAppointment.getPhysician().getName());
        start.setText(selectedAppointment.getStart().toString());
        end.setText(selectedAppointment.getStart().plusMinutes(selectedAppointment.getDuration()).toString());
        duration.setText(selectedAppointment.getDuration() + " minutes");
    }

    @Override
    protected void unload() {

    }
}
