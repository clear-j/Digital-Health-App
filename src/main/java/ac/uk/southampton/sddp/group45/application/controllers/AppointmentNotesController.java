package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
import ac.uk.southampton.sddp.group45.application.models.AppointmentModel;
import ac.uk.southampton.sddp.group45.application.models.UserModel;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class AppointmentNotesController extends Controller {
    public AppointmentNotesController(ViewController viewController, APIController apiController, UserModel userModel, AppointmentModel appointmentModel) {
        super(viewController, apiController);
        this.userModel = userModel;
        this.appointmentModel = appointmentModel;
    }

    private UserModel userModel;
    private AppointmentModel appointmentModel;
    private Appointment appointment;

    @FXML
    private Label patientName;
    @FXML
    private Label clinicianName;
    @FXML
    private Label date;
    @FXML
    private TextArea appointmentNotes;
    @FXML
    private Button saveButton;

    @Override
    public void load() {
        appointment = appointmentModel.getSelectedAppointment();
        patientName.setText(appointment.getBooking().getPatient().getName());
        clinicianName.setText(appointment.getPhysician().getName());
        date.setText(appointment.getStart().toString());
        appointmentNotes.clear();
    }

    @Override
    protected void unload() {}

    @FXML
    private void initialize() {
        saveButton.visibleProperty().bind(
                Bindings.createBooleanBinding(() -> userModel.getType() == 1, userModel.typeProperty())
        );
        saveButton.managedProperty().bind(saveButton.visibleProperty());

        appointmentNotes.editableProperty().bind(
                Bindings.createBooleanBinding(() -> userModel.getType() == 1, userModel.typeProperty())
        );
        appointmentNotes.managedProperty().bind(appointmentNotes.editableProperty());
    }

    @FXML
    private void save() {}

}