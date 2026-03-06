package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
import ac.uk.southampton.sddp.group45.application.models.UserModel;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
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

    // Create spinners for start and end time
    private void setupTimeSpinners() {
        createSpinner(startTimeSpinner, "09:00");
        createSpinner(endTimeSpinner, "09:30");
    }

    // Setup time spinner with 30-minute intervals
    private void createSpinner(Spinner<String> spinner, String defaultValue) {
        // Create value factory for string times
        SpinnerValueFactory<String> timeFactory = new SpinnerValueFactory<String>() {

            // Decrement by 30 minutes
            @Override
            public void decrement(int steps) {
                try {
                    LocalTime current = LocalTime.parse(getValue(), DateTimeFormatter.ofPattern("HH:mm"));
                    LocalTime updated = current.minusMinutes(30 * steps);

                    // Keep it within your 08:00 - 18:00 bounds and handle lunch break
                    if (!updated.isBefore(LocalTime.of(8, 0)) && !updated.isAfter(LocalTime.of(18, 0))) {
                        if (updated.isAfter(LocalTime.of(12, 0)) && updated.isBefore(LocalTime.of(14, 0))) {
                            setValue("12:00");
                        }
                        else {
                            setValue(updated.format(DateTimeFormatter.ofPattern("HH:mm")));
                        }
                    }
                } catch (Exception e) {
                    // Reset on incorrect format
                    setValue(defaultValue);
                }
            }

            // Increment by 30 minutes
            @Override
            public void increment(int steps) {
                try {
                    LocalTime current = LocalTime.parse(getValue(), DateTimeFormatter.ofPattern("HH:mm"));
                    LocalTime updated = current.plusMinutes(30 * steps);

                    // Keep it within your 08:00 - 18:00 bounds and handle lunch break
                    if (!updated.isBefore(LocalTime.of(8, 0)) && !updated.isAfter(LocalTime.of(18, 0))) {
                        if (updated.isAfter(LocalTime.of(12, 0)) && updated.isBefore(LocalTime.of(14, 0))) {
                            setValue("14:00");
                        }
                        else {
                            setValue(updated.format(DateTimeFormatter.ofPattern("HH:mm")));
                        }
                    }
                } catch (Exception e) {
                    // Reset on incorrect format
                    setValue(defaultValue);
                }
            }
        };
        // Converter to handle return to last value
        timeFactory.setConverter(new StringConverter<String>() {
            @Override
            public String toString(String s) { return s == null ? "" : s; }

            @Override
            public String fromString(String string) {
                try {
                    // Check if typed text is a valid time
                    LocalTime.parse(string, DateTimeFormatter.ofPattern("HH:mm"));
                    return string; // Accept it (non-30 min interval value)
                } catch (Exception e) {
                    // Incorrect format, return the last valid value
                    return timeFactory.getValue();
                }
            }
        });

        timeFactory.setValue(defaultValue);
        spinner.setValueFactory(timeFactory);

      // On enter press commit
      spinner.getEditor().setOnAction(event -> {
          commitEditorText(spinner);
      });

      // On focus lost commit
      spinner.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
          if (!isNowFocused) {
              commitEditorText(spinner);
          }
      });
    }

    // Ensure everything lines up on reset
    private void commitEditorText(Spinner<String> spinner) {
        String text = spinner.getEditor().getText();
        SpinnerValueFactory<String> factory = spinner.getValueFactory();
        StringConverter<String> converter = factory.getConverter();
        // Trigger reset
        String value = converter.fromString(text);
        factory.setValue(value);
        spinner.getEditor().setText(factory.getValue());
    }


    // Add availability button handler
    @FXML
    private void onAddAvailability() {
        LocalDate date = datePicker.getValue();

        LocalTime startTime;
        LocalTime endTime;

        // Ensure correct time format
        try {
            startTime = LocalTime.parse(startTimeSpinner.getValue(), DateTimeFormatter.ofPattern("HH:mm"));
            endTime = LocalTime.parse(endTimeSpinner.getValue(), DateTimeFormatter.ofPattern("HH:mm"));
        } catch (Exception e) {
            showAlert("Error", "Invalid time format", Alert.AlertType.ERROR);
            return;
        }

        // Ensure times are within working hours
        if (startTime.isBefore(LocalTime.of(8, 0)) || startTime.isAfter(LocalTime.of(18, 0))) {
            showAlert("Error", "Start time must be between 08:00 and 18:00", Alert.AlertType.ERROR);
            return;
        }

        if (endTime.isBefore(LocalTime.of(8, 0)) || endTime.isAfter(LocalTime.of(18, 0))) {
            showAlert("Error", "End time must be between 08:00 and 18:00", Alert.AlertType.ERROR);
            return;
        }

        // Ensure end time is after start time
        if (MINUTES.between(startTime, endTime) <= 0) {
            showAlert("Error", "End time must be after start time", Alert.AlertType.ERROR);
            return;
        }

        // Ensure duration is at least 5 minutes
        if (MINUTES.between(startTime, endTime) < 5) {
            showAlert("Error", "Appointment duration must be at least 5 minutes", Alert.AlertType.ERROR);
            return;
        }

        List<Appointment> apts = apiController.getClinicianAppointmentsByDate(date);
        System.out.println(apts);
        for (Appointment apt : apts) {
            LocalTime aptStart = apt.getStart().toLocalTime();
            LocalTime aptEnd = apt.getStart().plusMinutes(apt.getDuration()).toLocalTime();

            System.out.println(startTime + " " + endTime + "/" + aptStart + " " + aptEnd);
            if (startTime.isBefore(aptEnd) && endTime.isAfter(aptStart)) {
                showAlert("Error", "Appointment already exists for this time", Alert.AlertType.ERROR);
                return;
            }
        }

        LocalDateTime startDateTime = LocalDateTime.of(date, startTime);

        // Create appointment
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