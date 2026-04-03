package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
import ac.uk.southampton.sddp.group45.application.models.AppointmentModel;
import ac.uk.southampton.sddp.group45.application.models.UserModel;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.text.Text;

public class HomeController extends Controller {
    @FXML
    private Text name;

    @FXML
    private Text email;

    @FXML
    private Text nhsNumber;

    @FXML
    private Button availabilityButton;

    @FXML
    private Button bookingButton;

    @FXML
    private Button preferencesButton;

    @FXML
    private Button chatButton;

    @FXML
    private Button bookedAppointmentsButton;

    @FXML
    private MenuController menuController;

    @FXML
    private Button clinicianBookedAppointmentsButton;

    @FXML
    private Button patientInfoButton;

    @FXML
    private Text nextAppointmentInfo;

    private final UserModel userModel;
    private final AppointmentModel appointmentModel;

    public HomeController(ViewController viewController, APIController apiController, UserModel userModel, AppointmentModel appointmentModel) {
        super(viewController, apiController);

        this.userModel = userModel;
        this.appointmentModel = appointmentModel;
    }

    @FXML
    private void initialize() {
        if (menuController != null) {
            menuController.hideBackButton();
        }

        // Set visibility of buttons based on user type
        bookingButton.visibleProperty().bind(
                Bindings.createBooleanBinding(() -> userModel.getType() == 0, userModel.typeProperty())
        );
        bookingButton.managedProperty().bind(bookingButton.visibleProperty());

        bookedAppointmentsButton.visibleProperty().bind(
                Bindings.createBooleanBinding(() -> userModel.getType() == 0, userModel.typeProperty())
        );
        bookedAppointmentsButton.managedProperty().bind(bookedAppointmentsButton.visibleProperty());

        availabilityButton.visibleProperty().bind(
                Bindings.createBooleanBinding(() -> userModel.getType() == 1, userModel.typeProperty())
        );
        availabilityButton.managedProperty().bind(availabilityButton.visibleProperty());

        preferencesButton.visibleProperty().bind(
                Bindings.createBooleanBinding(() -> userModel.getType() == 0, userModel.typeProperty())
        );
        preferencesButton.managedProperty().bind(preferencesButton.visibleProperty());

        clinicianBookedAppointmentsButton.visibleProperty().bind(
                Bindings.createBooleanBinding(() -> userModel.getType() == 1, userModel.typeProperty())
        );
        clinicianBookedAppointmentsButton.managedProperty().bind(clinicianBookedAppointmentsButton.visibleProperty());

        patientInfoButton.visibleProperty().bind(
                Bindings.createBooleanBinding(() -> userModel.getType() == 1, userModel.typeProperty())
        );
        patientInfoButton.managedProperty().bind(patientInfoButton.visibleProperty());

        name.textProperty().bind(userModel.nameProperty());
        email.textProperty().bind(userModel.emailProperty());
        nhsNumber.textProperty().bind(userModel.getUserInfoModel().nhsNumberProperty());
    }

    @FXML
    private void goToBooking() {
        // TODO: Check if user has permission to book appointments
        viewController.activateView("user-booking");
    }

    @FXML
    private void goToCalendar() {
        viewController.activateView("calendar");
    }

    @FXML
    private void goToClinicianAvailability() {
        // TODO: Verify user is a clinician before allowing access
        viewController.activateView("clinician-availability");
    }

    @FXML
    private void goToClinicianCalendar() { viewController.activateView("clinician-calendar");}

    @FXML
    private void goToChat() {
        viewController.activateView("chat");
    }

    @FXML
    private void goToPreferences() {
        viewController.activateView("preferences");
    }

    @FXML
    private void goToPatientInfo() { viewController.activateView("patient-info"); }


    protected void load() {
        userModel.update();
        appointmentModel.updateNextAppointment();

        if (appointmentModel.getNextAppointment() != null) {
            String name;
            if (userModel.getType() == 1) {
                name = appointmentModel.getNextAppointment().getPatient().getName();
            } else {
                name = appointmentModel.getNextAppointment().getPhysician().getName();
            }

            nextAppointmentInfo.setText(String.format("Your next appointment is at %s with %s", appointmentModel.getNextAppointment().getStart(), name));
        } else {
            nextAppointmentInfo.setText("You have no upcoming appointments");
        }
    }

    protected void unload() {}
}
