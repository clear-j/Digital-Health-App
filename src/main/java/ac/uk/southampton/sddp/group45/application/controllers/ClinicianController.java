package ac.uk.southampton.sddp.group45.application.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

// ClinicianController - Handles User Story #5, allows clinicians to add availability
public class ClinicianController extends Controller {

    @FXML
    private DatePicker datePicker;

    @FXML
    private Spinner<String> startTimeSpinner;

    @FXML
    private Spinner<String> endTimeSpinner;

    @FXML
    private TextField doctorNameField;

//    private BookingManager bookingManager;

    // Constructor
    public ClinicianController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
//        this.bookingManager = BookingManager.getInstance();
    }

    @Override
    protected void load() {

    }

    // Called when FXML loads
    @FXML
    public void initialize() {
        // Set default doctor name
        doctorNameField.setText("Dr. CurrentUser");

        // Set default date to tomorrow
        datePicker.setValue(LocalDate.now().plusDays(1));

        // Initialize time spinners with working hours (excluding lunch break)
        setupTimeSpinners();
    }

    // Setup time spinners with 30-minute intervals, excluding lunch break
    private void setupTimeSpinners() {
        List<String> timeSlots = new ArrayList<>();

        // Morning shift: 8am to 12pm
        for (int hour = 8; hour < 12; hour++) {
            timeSlots.add(String.format("%02d:00", hour));
            timeSlots.add(String.format("%02d:30", hour));
        }

        // Lunch break: 12:00 - 14:00 (skipped)

        // Afternoon shift: 2pm to 6pm
        for (int hour = 14; hour <= 18; hour++) {
            timeSlots.add(String.format("%02d:00", hour));
            if (hour < 18) {  // Don't add 18:30
                timeSlots.add(String.format("%02d:30", hour));
            }
        }

        ObservableList<String> times = FXCollections.observableArrayList(timeSlots);

        // Setup start time spinner
        SpinnerValueFactory<String> startValueFactory =
                new SpinnerValueFactory.ListSpinnerValueFactory<>(times);
        startValueFactory.setValue("09:00");  // Default to 9am
        startTimeSpinner.setValueFactory(startValueFactory);

        // Setup end time spinner
        SpinnerValueFactory<String> endValueFactory =
                new SpinnerValueFactory.ListSpinnerValueFactory<>(times);
        endValueFactory.setValue("09:30");  // Default to 30 min appointment
        endTimeSpinner.setValueFactory(endValueFactory);
    }

    // Add availability button handler
    @FXML
    private void onAddAvailability() {
//        try {
//            // Get inputs
//            LocalDate date = datePicker.getValue();
//            String startTimeStr = startTimeSpinner.getValue();
//            String endTimeStr = endTimeSpinner.getValue();
//            String doctorName = doctorNameField.getText().trim();
//
//            // Validate
//            if (date == null || startTimeStr == null || endTimeStr == null || doctorName.isEmpty()) {
//                showAlert("Error", "Please fill all fields", Alert.AlertType.ERROR);
//                return;
//            }
//
//            // Parse time
//            LocalTime startTime = LocalTime.parse(startTimeStr);
//            LocalTime endTime = LocalTime.parse(endTimeStr);
//
//            // Validate time order
//            if (!endTime.isAfter(startTime)) {
//                showAlert("Error", "End time must be after start time", Alert.AlertType.ERROR);
//                return;
//            }
//
//            // Combine date and time
//            LocalDateTime startDateTime = LocalDateTime.of(date, startTime);
//            LocalDateTime endDateTime = LocalDateTime.of(date, endTime);
//
//            // Add to booking manager
////            boolean success = bookingManager.addSlot(startDateTime, endDateTime, doctorName);
//
//            if (success) {
//                showAlert("Success",
//                        "Availability added successfully!\n\n" +
//                                "Date: " + date + "\n" +
//                                "Time: " + startTimeStr + " - " + endTimeStr + "\n" +
//                                "Doctor: " + doctorName,
//                        Alert.AlertType.INFORMATION);
//                clearFields();
//            } else {
//                showAlert("Error",
//                        "Failed to add availability.\n\nPossible reasons:\n" +
//                                "- Time conflict with existing slot\n" +
//                                "- Time is in the past\n" +
//                                "- Duration exceeds maximum allowed",
//                        Alert.AlertType.ERROR);
//            }
//
//        } catch (Exception e) {
//            showAlert("Error", "Invalid input: " + e.getMessage(), Alert.AlertType.ERROR);
//        }
    }

    // Clear input fields
    private void clearFields() {
        datePicker.setValue(LocalDate.now().plusDays(1));
        startTimeSpinner.getValueFactory().setValue("09:00");
        endTimeSpinner.getValueFactory().setValue("09:30");
        // Doctor name is preserved to maintain user context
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