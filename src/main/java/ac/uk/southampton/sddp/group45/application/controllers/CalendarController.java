package ac.uk.southampton.sddp.group45.application.controllers;

import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;

import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class CalendarController extends Controller{

    public CalendarController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
    }

    @FXML
    private Label monthLabel;

    @FXML
    private VBox appointments;

    @FXML
    private GridPane calendarGrid;

    @FXML
    private Label dateLabel;

    private YearMonth selectedMonth = YearMonth.now();
    private int selectedDay = 1;

    @FXML
    private void initialize(){
        fillCalendar(selectedMonth);
    }

    @FXML
    private void prevMonth(){
        selectedMonth = selectedMonth.minusMonths(1);
        selectedDay = 1;
        fillCalendar(selectedMonth);
        updateInfo(selectedMonth, selectedDay);
    }

    @FXML
    private void nextMonth(){
        selectedMonth = selectedMonth.plusMonths(1);
        selectedDay = 1;
        fillCalendar(selectedMonth);
        updateInfo(selectedMonth, selectedDay);
    }

    private void fillCalendar(YearMonth yearMonth){

        List<Appointment> apts = apiController.getAppointments();
        if (apts == null) apts = new ArrayList<>();

        System.out.println(apts);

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

        // Fill calendar with dates
        for (int day = 1; day <= daysInMonth; day++) {
            Button dayButton = new Button(String.valueOf(day));
            dayButton.setStyle("-fx-border-color: black; -fx-border-width: 0.5;");
            dayButton.setMaxWidth(Double.MAX_VALUE);
            dayButton.setMaxHeight(Double.MAX_VALUE);
            dayButton.setAlignment(Pos.CENTER);

            LocalDate date = yearMonth.atDay(day);
            for (Appointment apt : apts) {
                if(apt.getStart().toLocalDateTime().toLocalDate().equals(date)){
                    dayButton.setStyle("-fx-background-color: lightblue;");
                }
                else {
                    dayButton.setStyle("-fx-background-color: lightgrey;");
                }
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

        appointments.getChildren().clear();

        Timestamp date = Timestamp.valueOf(LocalDateTime.of(yearMonth.getYear(), yearMonth.getMonthValue(), day, 0, 0));

        System.out.println(date);

        List<Appointment> patientAppointments = apiController.getAppointmentsByDate(date);

        System.out.println(patientAppointments);

        for (Appointment patientAppointment : patientAppointments) {
            appointments.getChildren().addAll(new Label(patientAppointment.getStart().toString()));
        }
    }

    @FXML
    private void goBack(){
        viewController.activateView("home");
    }

    public void load()  {
        fillCalendar(selectedMonth);
        updateInfo(selectedMonth, selectedDay);
    }
}
