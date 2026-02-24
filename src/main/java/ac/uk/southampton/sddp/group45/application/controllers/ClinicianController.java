package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.BookingManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ClinicianController extends Controller {
    @FXML private DatePicker datePicker;
    @FXML private Spinner<String> startTimeSpinner;
    @FXML private Spinner<String> endTimeSpinner;
    @FXML private TextField doctorNameField;
    private BookingManager bookingManager;

    public ClinicianController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
        this.bookingManager = BookingManager.getInstance();
    }

    @Override protected void load() {}

    @FXML
    public void initialize() {
        doctorNameField.setText("Dr. CurrentUser");
        datePicker.setValue(LocalDate.now().plusDays(1));
        setupTimeSpinners();
    }

    private void setupTimeSpinners() {
        List<String> times = new ArrayList<>();
        for (int h = 8; h < 12; h++) { times.add(String.format("%02d:00", h)); times.add(String.format("%02d:30", h)); }
        for (int h = 14; h <= 18; h++) { times.add(String.format("%02d:00", h)); if (h < 18) times.add(String.format("%02d:30", h)); }
        ObservableList<String> timeList = FXCollections.observableArrayList(times);
        startTimeSpinner.setValueFactory(new SpinnerValueFactory.ListSpinnerValueFactory<>(timeList));
        startTimeSpinner.getValueFactory().setValue("09:00");
        endTimeSpinner.setValueFactory(new SpinnerValueFactory.ListSpinnerValueFactory<>(FXCollections.observableArrayList(times)));
        endTimeSpinner.getValueFactory().setValue("09:30");
    }

    @FXML
    private void onAddAvailability() {
        try {
            LocalDate date = datePicker.getValue();
            String startStr = startTimeSpinner.getValue();
            String endStr = endTimeSpinner.getValue();
            String doctor = doctorNameField.getText().trim();

            if (date == null || startStr == null || endStr == null || doctor.isEmpty()) {
                showAlert("Error", "Please fill all fields", Alert.AlertType.ERROR); return;
            }

            LocalTime startTime = LocalTime.parse(startStr);
            LocalTime endTime = LocalTime.parse(endStr);
            if (!endTime.isAfter(startTime)) { showAlert("Error", "End time must be after start time", Alert.AlertType.ERROR); return; }

            LocalDateTime start = LocalDateTime.of(date, startTime);
            LocalDateTime end = LocalDateTime.of(date, endTime);

            if (bookingManager.addSlot(start, end, doctor)) {
                showAlert("Success", "Availability added!\n\nDate: " + date + "\nTime: " + startStr + " - " + endStr + "\nDoctor: " + doctor, Alert.AlertType.INFORMATION);
                datePicker.setValue(LocalDate.now().plusDays(1));
                startTimeSpinner.getValueFactory().setValue("09:00");
                endTimeSpinner.getValueFactory().setValue("09:30");
            } else {
                showAlert("Error", "Failed to add availability.\n\nPossible reasons:\n- Time conflict\n- Time is in the past\n- Duration exceeds 4 hours", Alert.AlertType.ERROR);
            }
        } catch (Exception e) { showAlert("Error", "Invalid input: " + e.getMessage(), Alert.AlertType.ERROR); }
    }

    @FXML private void onGoBack() { viewController.activateView("home"); }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type); alert.setTitle(title); alert.setHeaderText(null); alert.setContentText(content); alert.showAndWait();
    }
}