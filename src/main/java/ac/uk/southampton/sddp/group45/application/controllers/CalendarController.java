package ac.uk.southampton.sddp.group45.application.controllers;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import ac.uk.southampton.sddp.group45.application.APIResponse;
import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
import ac.uk.southampton.sddp.group45.application.models.AppointmentModel;
import ac.uk.southampton.sddp.group45.application.models.UserModel;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.util.Callback;

import static ac.uk.southampton.sddp.group45.application.Utils.showAlert;

public class CalendarController extends Controller{
    @FXML
    private Label monthLabel;

    @FXML
    private ListView<Appointment> appointments;

    @FXML
    private GridPane calendarGrid;

    @FXML
    private Label dateLabel;

    @FXML
    private Button moreInfoButton;

    @FXML
    private Button cancelButton;

    private final AppointmentModel appointmentModel;
    private final UserModel userModel;

    private YearMonth selectedMonth = YearMonth.now();
    private int selectedDay = 1;

    public CalendarController(ViewController viewController, APIController apiController, UserModel userModel, AppointmentModel appointmentModel) {
        super(viewController, apiController);

        this.appointmentModel = appointmentModel;
        this.userModel = userModel;
    }

    @FXML
    private void initialize(){
        HBox.setHgrow(moreInfoButton, Priority.ALWAYS);
        HBox.setHgrow(cancelButton, Priority.ALWAYS);

        appointments.setCellFactory(new Callback<ListView<Appointment>, ListCell<Appointment>>() {
            @Override
            public ListCell<Appointment> call(ListView<Appointment> param) {
                return new ListCell<Appointment>() {
                    @Override
                    public void updateItem(Appointment item, boolean empty) {
                        super.updateItem(item, empty);

                        if (!empty) {
                            setText("Test");
                        } else {
                            setText("");
                        }
                    }
                };
            }
        });

        appointments.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> appointmentModel.setSelectedAppointment(newValue));
    }

    @FXML
    private void prevMonth(){
        // Turn calendar back a month
        selectedMonth = selectedMonth.minusMonths(1);
        selectedDay = 1;
        fillCalendar(selectedMonth);
        updateInfo(selectedMonth, selectedDay);
    }

    @FXML
    private void nextMonth(){
        // Turn calendar forward a month
        selectedMonth = selectedMonth.plusMonths(1);
        selectedDay = 1;
        fillCalendar(selectedMonth);
        updateInfo(selectedMonth, selectedDay);
    }

    private void fillCalendar(YearMonth yearMonth){
        // Fill calendar with dates and appointments
        APIResponse<List<Appointment>> appointmentsResponse;

        if (userModel.getType() == 1) {
            appointmentsResponse = apiController.getClinicianAppointments();
        } else {
            appointmentsResponse = apiController.getAppointments();
        }

        if (!appointmentsResponse.isSuccessful()) {
            viewController.activateView("home");
            showAlert("Error", appointmentsResponse.getErrorMessage(), Alert.AlertType.ERROR);
        }

        List<Appointment> appointments = appointmentsResponse.getResponse();
        if (appointments == null) appointments = new ArrayList<>();

        int daysInMonth = yearMonth.lengthOfMonth();
        String monthName = yearMonth.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                + " " + yearMonth.getYear();
        monthLabel.setText(monthName);
        calendarGrid.getChildren().clear();

        // Re-add day names
        String[] dayNames = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        for (int i = 0; i < dayNames.length; i++) {
            Label dayLabel = new Label(dayNames[i]);
            dayLabel.setStyle("-fx-border-color: black; -fx-border-width: 0.5;");
            dayLabel.setMaxWidth(Double.MAX_VALUE);
            dayLabel.setAlignment(Pos.CENTER);
            calendarGrid.add(dayLabel, i, 0);
        }

        // Find current month start and day of week
        LocalDate monthStart = yearMonth.atDay(1);
        int monthStartDay = monthStart.getDayOfWeek().getValue();

        // Populate calendar with dates
        for (int day = 1; day <= daysInMonth; day++) {
            Button dayButton = new Button(String.valueOf(day));
            dayButton.setMaxWidth(Double.MAX_VALUE);
            dayButton.setMaxHeight(Double.MAX_VALUE);
            dayButton.setAlignment(Pos.CENTER);

            LocalDate date = yearMonth.atDay(day);

            // Check if there's any appointment on this specific day
            boolean hasAppointment = appointments.stream()
                    .anyMatch(apt -> apt.getStart().toLocalDate().equals(date));

            // Apply styles based on availability (avoiding the alarming red color for empty days)
            if (hasAppointment) {
                dayButton.getStyleClass().add("green-button");
            } else {
                dayButton.getStyleClass().add("red-button");
            }

            dayButton.setOnAction(_ -> {
                selectedDay = Integer.parseInt(dayButton.getText());
                updateInfo(selectedMonth, selectedDay);
            });

            int column = (monthStartDay + day - 2) % 7;
            int row = ((monthStartDay + day - 2) / 7) + 1;

            calendarGrid.add(dayButton, column, row);
        }
    }

    // Update information of day clicked
    private void updateInfo(YearMonth yearMonth, int day){
        dateLabel.setText(String.format("%d %s %d", day,
                yearMonth.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH), yearMonth.getYear()));

        appointments.getItems().clear();

        LocalDate date = LocalDate.of(yearMonth.getYear(), yearMonth.getMonthValue(), day);

        APIResponse<List<Appointment>> appointmentsResponse;
        if (userModel.getType() == 1) {
            appointmentsResponse = apiController.getClinicianAppointmentsByDate(date);
        } else {
            appointmentsResponse = apiController.getAppointmentsByDate(date);
        }


        if (!appointmentsResponse.isSuccessful()) {
            viewController.activateView("home");
            showAlert("Error", appointmentsResponse.getErrorMessage(), Alert.AlertType.ERROR);
            return;
        }

        appointments.setItems(FXCollections.observableList(appointmentsResponse.getResponse()));
    }

    @FXML
    private void goToMoreInfo() {
        if (appointmentModel.getSelectedAppointment() == null) {
            showAlert("Error", "No appointment selected", Alert.AlertType.ERROR);
            return;
        }

        viewController.activateView("appointment-info");
    }

    @FXML
    private void cancelAppointment() {
        if (appointmentModel.getSelectedAppointment() == null) {
            showAlert("Error", "No appointment selected", Alert.AlertType.ERROR);
            return;
        }

        Optional<ButtonType> result = showAlert("Confirmation", "Are you sure you want to cancel this appointment?", Alert.AlertType.CONFIRMATION);

        if(result.isEmpty() || !result.get().equals(ButtonType.OK)) {
            return;
        }

        APIResponse<Appointment> response = apiController.cancelAppointment(appointmentModel.getSelectedAppointment().getId());

        if (!response.isSuccessful()) {
            showAlert("Error", response.getErrorMessage(), Alert.AlertType.ERROR);
        }

        load();
    }

    public void load()  {
        userModel.update();
        fillCalendar(selectedMonth);
        updateInfo(selectedMonth, selectedDay);
    }

    protected void unload() {}
}
