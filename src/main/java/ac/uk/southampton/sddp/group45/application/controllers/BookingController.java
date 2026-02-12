package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
import ac.uk.southampton.sddp.group45.application.models.AppointmentModel;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;

// BookingController - Handles User Story #1, allows users to view and book appointments
public class BookingController extends Controller {

    @FXML
    private ListView<Appointment> slotListView;

    @FXML
    private TextField patientNameField;

    @FXML
    private ComboBox<String> appointmentTypeComboBox;

    private AppointmentModel appointmentModel;

    // Constructor
    public BookingController(ViewController viewController, APIController apiController, AppointmentModel appointmentModel) {
        super(viewController, apiController);
        this.appointmentModel = appointmentModel;
    }

    @Override
    protected void load() {
        patientNameField.setText(apiController.getUser().name());

        appointmentModel.setValues(apiController.getAvailableAppointments());
    }

    // Called when FXML loads
    @FXML
    public void initialize() {
        // Setup appointment types with ComboBox for better UX
        appointmentTypeComboBox.setItems(FXCollections.observableArrayList(
                "Initial Consultation",
                "Follow-up Visit",
                "STI Screening",
                "Contraception Consultation",
                "PrEP Assessment",
                "General Check-up"
        ));
        appointmentTypeComboBox.setValue("Initial Consultation");

        slotListView.setItems(appointmentModel.availableAppointments());
    }

    // Refresh the list of available slots
    @FXML
    private void refreshSlots() {
        load();
    }

    // Book selected slot button handler
    @FXML
    private void onBookSlot() {
        Appointment selected = slotListView.getSelectionModel().getSelectedItem();

        if (apiController.bookAppointment(selected.getId())) {
            showAlert("Success", "Booking succeeded", Alert.AlertType.INFORMATION);
        } else {
            showAlert("Error", "Booking failed", Alert.AlertType.ERROR);
        }

        load();
    }

    // View my bookings button handler
    @FXML
    private void onViewMyBookings() {
        viewController.activateView("calendar");
    }

    // Cancel booking button handler
    @FXML
    private void onCancelBooking() {
//        String patientName = patientNameField.getText().trim();
//        List<Appointment> myBookings = bookingManager.getPatientBookings(patientName);
//
//        if (myBookings.isEmpty()) {
//            showAlert("Info", "You have no bookings to cancel.", Alert.AlertType.INFORMATION);
//            return;
//        }
//
//        // Show dialog to select which booking to cancel
//        ChoiceDialog<Appointment> dialog = new ChoiceDialog<>(myBookings.get(0), myBookings);
//        dialog.setTitle("Cancel Booking");
//        dialog.setHeaderText("Select a booking to cancel:");
//        dialog.setContentText("Booking:");
//
//        Optional<Appointment> result = dialog.showAndWait();
//        result.ifPresent(slot -> {
//            boolean success = bookingManager.cancelBooking(slot.getId());
//            if (success) {
//                showAlert("Success", "Booking cancelled successfully.", Alert.AlertType.INFORMATION);
//                refreshSlots();
//            } else {
//                showAlert("Error", "Failed to cancel booking.", Alert.AlertType.ERROR);
//            }
//        });
    }

    // Go back button handler
    @FXML
    private void onGoBack() {
        viewController.activateView("home");
    }

    // Show alert dialog
    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}