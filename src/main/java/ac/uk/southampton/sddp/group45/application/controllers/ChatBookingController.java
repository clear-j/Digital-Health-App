package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
import ac.uk.southampton.sddp.group45.application.models.AppointmentModel;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListView;


public class ChatBookingController extends Controller {
    public ChatBookingController(ViewController viewController, APIController apiController, AppointmentModel appointmentModel) {
        super(viewController, apiController);

        this.appointmentModel = appointmentModel;
    }

    private AppointmentModel appointmentModel;

    @FXML
    private DatePicker datePicker;
    @FXML
    private ListView<Appointment> bookingsList;

    @FXML
    private void book() {
        System.out.println(bookingsList.getSelectionModel().getSelectedItem());
    }

    @FXML
    private void getDate() {
        for (Appointment appointment : appointmentModel.availableAppointments()) {
            if (appointment.getStart().toLocalDateTime().toLocalDate().equals(datePicker.getValue())) {
                bookingsList.getItems().add(appointment);
            }
        }
    }

    @Override
    public void load() {
        appointmentModel.setValues(apiController.getAvailableAppointments());
    }


    @FXML
    private void goHome() {
        viewController.activateView("home");
    }
}
