package ac.uk.southampton.sddp.group45.application;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.collections.FXCollections;

import java.util.List;

// BookingController - Handles User Story #1
// Allows users to view available slots and book appointments
public class BookingController extends Controller {

    @FXML
    private ListView<TimeSlot> slotListView;

    @FXML
    private TextField patientNameField;

    @FXML
    private TextField appointmentTypeField;

    private BookingManager bookingManager;

    // Constructor
    public BookingController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
        this.bookingManager = BookingManager.getInstance();
    }

    // Called when FXML loads
    @FXML
    public void initialize() {
        // Set default patient name (in real app, get from logged-in user)
        patientNameField.setText("Patient User");
        appointmentTypeField.setText("Initial Consultation");

        // Load available slots
        refreshSlots();
    }

    // Refresh the list of available slots
    @FXML
    private void refreshSlots() {
        List<TimeSlot> availableSlots = bookingManager.getAvailableSlots();
        slotListView.setItems(FXCollections.observableArrayList(availableSlots));

        if (availableSlots.isEmpty()) {
            showAlert("Info", "No available slots at the moment", Alert.AlertType.INFORMATION);
        }
    }

    // Book selected slot button handler
    @FXML
    private void onBookSlot() {
        // Get selected slot
        TimeSlot selected = slotListView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert("Error", "Please select a time slot first", Alert.AlertType.WARNING);
            return;
        }

        // Get patient info
        String patientName = patientNameField.getText().trim();
        String type = appointmentTypeField.getText().trim();

        if (patientName.isEmpty() || type.isEmpty()) {
            showAlert("Error", "Please fill in patient name and appointment type", Alert.AlertType.ERROR);
            return;
        }

        // Attempt booking
        boolean success = bookingManager.bookSlot(selected.getId(), patientName, type);

        if (success) {
            showAlert("Success",
                    "Appointment booked successfully!\n" +
                            "Time: " + selected.formatTime() + "\n" +
                            "Doctor: " + selected.getDoctorName(),
                    Alert.AlertType.INFORMATION);

            // Refresh the list
            refreshSlots();
        } else {
            showAlert("Error",
                    "Booking failed. The slot may have been booked by someone else.",
                    Alert.AlertType.ERROR);
            refreshSlots();
        }
    }

    // View my bookings button handler
    @FXML
    private void onViewMyBookings() {
        String patientName = patientNameField.getText().trim();
        List<TimeSlot> myBookings = bookingManager.getPatientBookings(patientName);

        if (myBookings.isEmpty()) {
            showAlert("Info", "You have no bookings yet", Alert.AlertType.INFORMATION);
        } else {
            StringBuilder message = new StringBuilder("Your bookings:\n\n");
            for (TimeSlot slot : myBookings) {
                message.append("• ").append(slot.formatTime())
                        .append(" with ").append(slot.getDoctorName())
                        .append("\n");
            }
            showAlert("My Bookings", message.toString(), Alert.AlertType.INFORMATION);
        }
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