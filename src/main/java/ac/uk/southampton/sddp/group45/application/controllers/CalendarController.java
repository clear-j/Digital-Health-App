package ac.uk.southampton.sddp.group45.application.controllers;

import java.time.LocalDate;
import java.time.YearMonth;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.layout.GridPane;
import javafx.scene.control.Label;

public class CalendarController extends Controller{

    public CalendarController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
    }

    @FXML
    private Label monthLabel;

    @FXML
    private GridPane calendarGrid;

    @FXML
    private void initialize(){
        fillCalendar(YearMonth.now());
    }

    private void fillCalendar(YearMonth yearMonth){
        int daysInMonth = yearMonth.lengthOfMonth();
        monthLabel.setText(yearMonth.getMonth().toString());
        calendarGrid.getChildren().clear();

        // Readd day names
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
        for (int day = 1; day <= daysInMonth; day++){
            Label dayLabel = new Label(String.valueOf(day));
            dayLabel.setStyle("-fx-border-color: black; -fx-border-width: 0.5;");
            dayLabel.setMaxWidth(Double.MAX_VALUE);
            dayLabel.setMaxHeight(Double.MAX_VALUE);
            dayLabel.setAlignment(Pos.CENTER);


            int column = (monthStartDay + day - 2) % 7;
            int row = ((monthStartDay + day - 2) / 7) + 1;

            calendarGrid.add(dayLabel, column, row);
        }

    }

    public void load(){}
}
