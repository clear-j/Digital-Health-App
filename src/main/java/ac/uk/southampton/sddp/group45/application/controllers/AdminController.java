package ac.uk.southampton.sddp.group45.application.controllers;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import ac.uk.southampton.sddp.group45.application.APIResponse;
import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
import ac.uk.southampton.sddp.group45.application.jsonobjects.AppointmentType;
import ac.uk.southampton.sddp.group45.application.jsonobjects.Booking;
import ac.uk.southampton.sddp.group45.application.models.AppointmentModel;
import ac.uk.southampton.sddp.group45.application.models.BookingModel;
import ac.uk.southampton.sddp.group45.application.models.UserModel;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.util.Callback;
import org.springframework.beans.PropertyValue;

import static ac.uk.southampton.sddp.group45.application.Utils.showAlert;

public class AdminController extends Controller{

    @FXML
    private TableView<Appointment> appointmentTable;

    @FXML
    private TableColumn<Appointment, Integer> appointmentIdColumn;

    @FXML
    private TableColumn<Appointment, String> physicianColumn;

    @FXML
    private TableColumn<Appointment, LocalDateTime> startTimeColumn;

    @FXML
    private TableColumn<Appointment, LocalDateTime> endTimeColumn;

    @FXML
    private TableColumn<Appointment, String> bookedColumn;

    @FXML
    private Button moreInfoButton;

    @FXML
    private Button cancelButton;

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    private final AppointmentModel appointmentModel;
    private final UserModel userModel;
    private final BookingModel bookingModel;
    private List<Booking> bookings = new ArrayList<>();

    public AdminController(ViewController viewController, APIController apiController, UserModel userModel, AppointmentModel appointmentModel, BookingModel bookingModel) {
        super(viewController, apiController);

        this.appointmentModel = appointmentModel;
        this.userModel = userModel;
        this.bookingModel = bookingModel;
    }

    @FXML
    private void initialize() {
        appointmentIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        physicianColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPhysician().getName()));
        startTimeColumn.setCellValueFactory(new PropertyValueFactory<>("start"));
        endTimeColumn.setCellValueFactory(new PropertyValueFactory<>("end"));
        bookedColumn.setCellValueFactory(data -> {
            for (Booking booking : bookings) {
                if (booking.getAppointment().getId().equals(data.getValue().getId())) {
                    return new SimpleStringProperty("Booked");
                }
            }
            return new SimpleStringProperty("Available");
        });

        startTimeColumn.setCellFactory(_ -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                if (item != null) {
                    setText(item.format(formatter));
                }
            }
        });

        endTimeColumn.setCellFactory(_ -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                if (item != null) {
                    setText(item.format(formatter));
                }
            }
        });

        startTimeColumn.setComparator(LocalDateTime::compareTo);
        physicianColumn.setComparator(String::compareTo);

        moreInfoButton.setDisable(true);
        cancelButton.setDisable(true);

        appointmentTable.getSelectionModel().selectedItemProperty().addListener(
                (_, _, newSelection) -> {
                    moreInfoButton.setDisable(newSelection == null);
                    if (newSelection != null) {
                        boolean found = false;
                        for (Booking booking : bookings) {
                            if (booking.getAppointment().getId() == newSelection.getId()) {
                                bookingModel.setSelectedBooking(booking);
                                found = true;
                                break;
                            }
                        }
                        if (!found) {
                            bookingModel.setSelectedBooking(null);
                        }
                    } else {
                        bookingModel.setSelectedBooking(null);
                    }
                    moreInfoButton.setDisable(bookingModel.getSelectedBooking() == null);
                    cancelButton.setDisable(bookingModel.getSelectedBooking() == null);
                }
        );
    }

    @FXML
    private void goToMoreInfo() {
        if (bookingModel.getSelectedBooking() == null) {
            showAlert("Error", "No appointment selected", Alert.AlertType.ERROR);
            return;
        }

        viewController.activateView("appointment-info");
    }

    @FXML
    private void cancelAppointment() {
        if (bookingModel.getSelectedBooking() == null) {
            showAlert("Error", "No appointment selected", Alert.AlertType.ERROR);
            return;
        }

        Optional<ButtonType> result = showAlert("Confirmation", "Are you sure you want to cancel this appointment?", Alert.AlertType.CONFIRMATION);

        if(result.isEmpty() || !result.get().equals(ButtonType.OK)) {
            return;
        }

        APIResponse<Void> response = apiController.cancelBooking(bookingModel.getSelectedBooking().getId());

        if (!response.isSuccessful()) {
            showAlert("Error", response.getErrorMessage(), Alert.AlertType.ERROR);
        }

        load();
    }

    private void fillTable() {
        APIResponse<List<Appointment>> appointmentsResponse = apiController.getAvailableAppointments();
        APIResponse<List<Booking>> bookingResponse = apiController.getAllBookings();

        if (!appointmentsResponse.isSuccessful() || !bookingResponse.isSuccessful()) {
            viewController.activateView("home");
            showAlert("Error", "Failed to load appointments", Alert.AlertType.ERROR);
        }

        List<Appointment> appointments = appointmentsResponse.getResponse();
        if (appointments == null) appointments = new ArrayList<>();
        bookings = bookingResponse.getResponse();
        if (bookings == null) bookings = new ArrayList<>();

        List<Appointment> allAppointments = new ArrayList<>(appointments);
        for (Booking booking : bookings) {
            allAppointments.add(booking.getAppointment());
        }

        SortedList<Appointment> sortedAppointments = new SortedList<>(FXCollections.observableList(allAppointments));
        sortedAppointments.comparatorProperty().bind(appointmentTable.comparatorProperty());
        appointmentTable.setItems(sortedAppointments);
        appointmentTable.sort();
        appointmentModel.update();
    }

    public void load()  {
        userModel.update();
        fillTable();
    }

    protected void unload() {}
}
