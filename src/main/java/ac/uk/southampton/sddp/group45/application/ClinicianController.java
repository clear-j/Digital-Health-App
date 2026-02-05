package ac.uk.southampton.sddp.group45.application;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

// ClinicianController - Handles User Story #5
// Allows clinicians to add their availability to the system
public class ClinicianController extends Controller {

    @FXML
    private DatePicker datePicker;

    @FXML
    private TextField startTimeField;  // Format: "HH:mm" e.g., "14:00"

    @FXML
    private TextField endTimeField;    // Format: "HH:mm" e.g., "15:00"

    @FXML
    private TextField doctorNameField;

    private BookingManager bookingManager;

    // Constructor
    public ClinicianController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
        this.bookingManager = BookingManager.getInstance();
    }

    // Called when FXML loads
    @FXML
    public void initialize() {
        // Set default doctor name (in real app, get from logged-in user)
        doctorNameField.setText("Dr. CurrentUser");

        // Set default date to tomorrow
        datePicker.setValue(LocalDate.now().plusDays(1));
    }

    // Add availability button handler
    @FXML
    private void onAddAvailability() {
        try {
            // Parse inputs
            LocalDate date = datePicker.getValue();
            String startTimeStr = startTimeField.getText().trim();
            String endTimeStr = endTimeField.getText().trim();
            String doctorName = doctorNameField.getText().trim();

            // Validate
            if (date == null || startTimeStr.isEmpty() || endTimeStr.isEmpty() || doctorName.isEmpty()) {
                showAlert("Error", "Please fill all fields", Alert.AlertType.ERROR);
                return;
            }

            // Parse time (expecting "HH:mm" format)
            LocalTime startTime = LocalTime.parse(startTimeStr);
            LocalTime endTime = LocalTime.parse(endTimeStr);

            // Combine date and time
            LocalDateTime startDateTime = LocalDateTime.of(date, startTime);
            LocalDateTime endDateTime = LocalDateTime.of(date, endTime);

            // Add to booking manager
            boolean success = bookingManager.addSlot(startDateTime, endDateTime, doctorName);

            if (success) {
                showAlert("Success", "Availability added successfully!", Alert.AlertType.INFORMATION);
                clearFields();
            } else {
                showAlert("Error", "Failed to add (time conflict or invalid time)", Alert.AlertType.ERROR);
            }

        } catch (Exception e) {
            showAlert("Error", "Invalid input format. Time format: HH:mm (e.g., 14:00)", Alert.AlertType.ERROR);
        }
    }

    // Clear input fields
    private void clearFields() {
        startTimeField.clear();
        endTimeField.clear();
        datePicker.setValue(LocalDate.now().plusDays(1));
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