package ac.uk.southampton.sddp.group45.application;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;

import java.util.List;
import java.util.Optional;

// BookingController - Handles User Story #1, allows users to view and book appointments
public class BookingController extends Controller {

    @FXML
    private ListView<TimeSlot> slotListView;

    @FXML
    private TextField patientNameField;

    @FXML
    private ComboBox<String> appointmentTypeComboBox;

    private BookingManager bookingManager;

    // Constructor
    public BookingController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
        this.bookingManager = BookingManager.getInstance();
    }

    // Called when FXML loads
    @FXML
    public void initialize() {
        // Set default patient name
        patientNameField.setText("Patient User");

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

        // Load available slots
        refreshSlots();
    }

    // Refresh the list of available slots
    @FXML
    private void refreshSlots() {
        List<TimeSlot> availableSlots = bookingManager.getAvailableSlots();
        slotListView.setItems(FXCollections.observableArrayList(availableSlots));

        if (availableSlots.isEmpty()) {
            showAlert("Info", "No available slots at the moment.\nPlease check back later.", Alert.AlertType.INFORMATION);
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
        String type = appointmentTypeComboBox.getValue();

        // Validate inputs
        if (patientName.isEmpty() || type == null) {
            showAlert("Error", "Please fill in patient name and select appointment type", Alert.AlertType.ERROR);
            return;
        }

        // Try to book the slot
        int slotId = selected.getId();
        boolean success = bookingManager.bookSlot(slotId, patientName, type);

        if (success) {
            // Build confirmation message
            String confirmMsg = String.format(
                    "Appointment Confirmed!\n\n" +
                            "Patient: %s\n" +
                            "Type: %s\n" +
                            "Date: %s\n" +
                            "Time: %s\n" +
                            "Doctor: %s\n\n" +
                            "Please arrive 10 minutes early.",
                    patientName,
                    type,
                    selected.formatDate(),
                    selected.formatTimeOnly(),
                    selected.getDoctorName()
            );
            showAlert("Success", confirmMsg, Alert.AlertType.INFORMATION);

            // Refresh the list to show updated availability
            refreshSlots();
        } else {
            showAlert("Error",
                    "Booking failed.\nThe slot may have been booked by someone else.\n\nPlease select another slot.",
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
            showAlert("Info", "You have no bookings yet.", Alert.AlertType.INFORMATION);
        } else {
            StringBuilder message = new StringBuilder("Your Bookings:\n\n");
            for (TimeSlot slot : myBookings) {
                 message.append("- ").append(slot.formatDate())
                        .append(" at ").append(slot.formatTimeOnly())
                        .append(" with ").append(slot.getDoctorName())
                        .append("\n  Type: ").append(slot.getType())
                        .append("\n\n");
            }
            showAlert("My Bookings", message.toString(), Alert.AlertType.INFORMATION);
        }
    }

    // Cancel booking button handler
    @FXML
    private void onCancelBooking() {
        String patientName = patientNameField.getText().trim();
        List<TimeSlot> myBookings = bookingManager.getPatientBookings(patientName);

        if (myBookings.isEmpty()) {
            showAlert("Info", "You have no bookings to cancel.", Alert.AlertType.INFORMATION);
            return;
        }

        // Show dialog to select which booking to cancel
        ChoiceDialog<TimeSlot> dialog = new ChoiceDialog<>(myBookings.get(0), myBookings);
        dialog.setTitle("Cancel Booking");
        dialog.setHeaderText("Select a booking to cancel:");
        dialog.setContentText("Booking:");

        Optional<TimeSlot> result = dialog.showAndWait();
        result.ifPresent(slot -> {
            boolean success = bookingManager.cancelBooking(slot.getId());
            if (success) {
                showAlert("Success", "Booking cancelled successfully.", Alert.AlertType.INFORMATION);
                refreshSlots();
            } else {
                showAlert("Error", "Failed to cancel booking.", Alert.AlertType.ERROR);
            }
        });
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