package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;

public class ClinicianCalendarController extends Controller{
    @FXML
    private Label monthLabel;

    @FXML
    private ListView<Appointment> appointments;

    @FXML
    private GridPane calendarGrid;

    @FXML
    private Label dateLabel;

    private YearMonth selectedMonth = YearMonth.now();
    private int selectedDay = 1;

    public ClinicianCalendarController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
    }

    @FXML
    private void initialize(){
        fillCalendar(selectedMonth);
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
        List<Appointment> apts = apiController.getClinicianAppointments();
        if (apts == null) apts = new ArrayList<>();

        int daysInMonth = yearMonth.lengthOfMonth();
        String monthName = yearMonth.getMonth().getDisplayName(TextStyle.SHORT, java.util.Locale.getDefault())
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
            for (Appointment apt : apts) {
                if(apt.getStart().toLocalDate().equals(date)){
                    dayButton.getStyleClass().add("green-button");
                }
            }

            if (!dayButton.getStyleClass().contains("green-button")) {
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

    private void updateInfo(YearMonth yearMonth, int day){
        dateLabel.setText(String.format("%d %s %d", day,
                yearMonth.getMonth().getDisplayName(TextStyle.SHORT, java.util.Locale.getDefault()), yearMonth.getYear()));

        appointments.getItems().clear();

        LocalDateTime date = LocalDateTime.of(yearMonth.getYear(), yearMonth.getMonthValue(), day, 0, 0);

        List<Appointment> clinicianAppointments = apiController.getClinicianAppointmentsByDate(date);

        appointments.setItems(FXCollections.observableList(clinicianAppointments));
    }

    @FXML
    private void getInfo() {
        Appointment selected = appointments.getSelectionModel().getSelectedItem();
        if (selected != null) {
            System.out.println(selected.getPatientId());
        } else {
            showAlert("Error", "Please select an appointment", Alert.AlertType.ERROR);
        }
    }

    // Show alert dialog
    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public void load()  {
        fillCalendar(selectedMonth);
        updateInfo(selectedMonth, selectedDay);
    }

    protected void unload() {}
}
