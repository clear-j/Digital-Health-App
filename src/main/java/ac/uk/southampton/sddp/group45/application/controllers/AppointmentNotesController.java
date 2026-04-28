package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.APIResponse;
import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
import ac.uk.southampton.sddp.group45.application.jsonobjects.Booking;
import ac.uk.southampton.sddp.group45.application.models.BookingModel;
import ac.uk.southampton.sddp.group45.application.models.UserModel;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.text.Text;

import static ac.uk.southampton.sddp.group45.application.Utils.showAlert;

public class AppointmentNotesController extends Controller {
    public AppointmentNotesController(ViewController viewController, APIController apiController, UserModel userModel, BookingModel bookingModel) {
        super(viewController, apiController);
        this.userModel = userModel;
        this.bookingModel = bookingModel;
    }

    private UserModel userModel;
    private BookingModel bookingModel;
    private Booking booking;

    @FXML
    private Text patientName;
    @FXML
    private Text physicianName;
    @FXML
    private Text start;
    @FXML
    private Text end;
    @FXML
    private TextArea appointmentNotesC;
    @FXML
    private TextArea appointmentNotesP;
    @FXML
    private Button saveButton;

    @Override
    public void load() {
        booking = bookingModel.getSelectedBooking();
        patientName.setText(booking.getPatient().getName());
        physicianName.setText(booking.getAppointment().getPhysician().getName());
        start.setText(booking.getAppointment().getStart().toString());
        end.setText(booking.getAppointment().getEnd().toString());
        appointmentNotesC.setText(booking.getAppointment().getNotes());
        appointmentNotesP.setText(booking.getAppointment().getNotes());
    }

    @Override
    protected void unload() {}

    @FXML
    private void initialize() {
        //Notes are only editable by a clinician
        saveButton.visibleProperty().bind(
                Bindings.createBooleanBinding(() -> userModel.getType() == 1, userModel.typeProperty())
        );
        saveButton.managedProperty().bind(saveButton.visibleProperty());

        appointmentNotesC.visibleProperty().bind(
                Bindings.createBooleanBinding(() -> userModel.getType() == 1, userModel.typeProperty())
        );
        appointmentNotesC.managedProperty().bind(appointmentNotesC.visibleProperty());

        appointmentNotesP.visibleProperty().bind(
                Bindings.createBooleanBinding(() -> userModel.getType() == 0, userModel.typeProperty())
        );
        appointmentNotesP.managedProperty().bind(appointmentNotesP.visibleProperty());

        appointmentNotesC.setWrapText(true);
        appointmentNotesP.setWrapText(true);
        appointmentNotesP.setEditable(false);

    }

    @FXML
    private void save() {
        APIResponse<Appointment> notesResponse = apiController.updateAppointmentNotes(booking.getAppointment().getId(), appointmentNotesC.getText());

        if (notesResponse.isSuccessful()) {
            showAlert("Success", "Appointment notes saved", Alert.AlertType.INFORMATION);
            booking.getAppointment().setNotes(appointmentNotesC.getText());
        } else {
            showAlert("Error", notesResponse.getErrorMessage(), Alert.AlertType.ERROR);
        }

    }

}