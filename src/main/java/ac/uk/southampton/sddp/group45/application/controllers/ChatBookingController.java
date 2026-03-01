package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
import ac.uk.southampton.sddp.group45.application.models.AppointmentModel;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListView;
import javafx.scene.text.Text;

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
    private Text bookingStatus;

    @FXML
    private void book() {
        Appointment appointment = bookingsList.getSelectionModel().getSelectedItem();

        // Prevent NPE by checking if a slot is actually selected before proceeding
        if (appointment == null) {
            showAlert("No Selection", "Please select a time slot to book.", Alert.AlertType.WARNING);
            return;
        }

        if (apiController.bookAppointment(appointment.getId())) {
            bookingStatus.setText("Appointment booked");
            showAlert("Success", "Your chat appointment is confirmed.", Alert.AlertType.INFORMATION);
        }
        else {
            bookingStatus.setText("Appointment unavailable");
            showAlert("Error", "Failed to book the appointment. Please try again.", Alert.AlertType.ERROR);
        }

        load();
        getDate();
    }

    @FXML
    private void getDate() {
        bookingsList.getItems().clear();

        // Minor null check just in case datePicker has no value yet
        if (datePicker.getValue() == null) return;

        for (Appointment appointment : appointmentModel.availableAppointments()) {
            if (appointment.getStart().toLocalDateTime().toLocalDate().equals(datePicker.getValue())) {
                bookingsList.getItems().add(appointment);
            }
        }
    }

    @FXML
    private void initialize() {
        bookingStatus.setText("");
    }

    @Override
    public void load() {
        appointmentModel.update();
    }

    @FXML
    private void goHome() {
        viewController.activateView("home");
    }

    // Quick helper method for standard dialogs
    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}