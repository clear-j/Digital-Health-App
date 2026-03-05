package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.models.UserModel;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static java.time.temporal.ChronoUnit.MINUTES;

// ClinicianController - Handles User Story #5, allows clinicians to add availability
public class ClinicianController extends Controller {

    @FXML
    private DatePicker datePicker;

    @FXML
    private Spinner<String> startTimeSpinner;

    @FXML
    private Spinner<String> endTimeSpinner;

    @FXML
    private Label doctorNameField;

    private UserModel userModel;

    // Constructor
    public ClinicianController(ViewController viewController, APIController apiController, UserModel userModel) {
        super(viewController, apiController);
        this.userModel = userModel;
    }

    @Override
    protected void load() {
        userModel.update();
    }

    @Override
    protected void unload() {}

    // Called when FXML loads
    @FXML
    public void initialize() {
        // Set default doctor name
        doctorNameField.textProperty().bind(userModel.nameProperty());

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
        LocalDate date = datePicker.getValue();
        LocalTime startTime = LocalTime.parse(startTimeSpinner.getValue());
        LocalTime endTime = LocalTime.parse(endTimeSpinner.getValue());

        // Fix: reject 0-duration appointments by checking for <= 0 instead of just < 0
        if (MINUTES.between(startTime, endTime) <= 0) {
            showAlert("Error", "End time must be after start time", Alert.AlertType.ERROR);
            return;
        }

        LocalDateTime startDateTime = LocalDateTime.of(date, startTime);

        if (apiController.addAppointment(startDateTime, (int) MINUTES.between(startTime, endTime))) {
            showAlert("Success", "Appointment successfully added", Alert.AlertType.INFORMATION);
        } else {
            showAlert("Failure", "Appointment could not be added", Alert.AlertType.ERROR);
        }

        clearFields();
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