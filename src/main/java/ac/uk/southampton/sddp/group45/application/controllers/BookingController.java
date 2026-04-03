package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.APIResponse;
import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
import ac.uk.southampton.sddp.group45.application.jsonobjects.AppointmentType;
import ac.uk.southampton.sddp.group45.application.models.AppointmentModel;
import ac.uk.southampton.sddp.group45.application.models.UserModel;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.scene.control.skin.DatePickerSkin;
import javafx.util.Callback;
import com.sun.javafx.scene.control.DatePickerContent;

import java.lang.reflect.Method;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.MonthDay;
import java.time.YearMonth;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static ac.uk.southampton.sddp.group45.application.Utils.showAlert;

// BookingController - Handles User Story #1, allows users to view and book appointments
public class BookingController extends Controller {

    @FXML
    private ListView<Appointment> slotListView;

    @FXML
    private Label patientNameField;

    @FXML
    private ComboBox<AppointmentType> appointmentTypeComboBox;

    @FXML
    private DatePicker datePicker;

    private List<LocalDate> datesWithAppointments;

    private final AppointmentModel appointmentModel;
    private final UserModel userModel;

    private Callback<DatePicker, DateCell> dayCellFactory;

    // Constructor
    public BookingController(ViewController viewController, APIController apiController, UserModel userModel, AppointmentModel appointmentModel) {
        super(viewController, apiController);
        this.appointmentModel = appointmentModel;
        this.userModel = userModel;
    }

    private void updateDatePickerAppointments(YearMonth date) {
        APIResponse<List<Appointment>> response = apiController.getAppointmentsByMonthYear(date);

        datesWithAppointments = response.getResponse().stream().map(a -> LocalDate.from(a.getStart())).distinct().toList();
    }

    @Override
    protected void load() {
        updateDatePickerAppointments(YearMonth.now());

        APIResponse<List<AppointmentType>> typesResponse = apiController.getAppointmentTypes();

        if (!typesResponse.isSuccessful()) {
            viewController.activateView("home");
            showAlert("Error", typesResponse.getErrorMessage(), Alert.AlertType.ERROR);
            return;
        }

        appointmentTypeComboBox.setItems(FXCollections.observableList(typesResponse.getResponse()));

        datePicker.setValue(null);
        appointmentModel.clear();
        userModel.update();
    }

    @Override
    protected void unload() {}

    // Called when FXML loads
    @FXML
    public void initialize() {
        slotListView.setItems(appointmentModel.availableAppointments());
        patientNameField.textProperty().bind(userModel.nameProperty());
        appointmentTypeComboBox.setPromptText("Select an appointment type");

        dayCellFactory = new Callback<DatePicker, DateCell>() {
            public DateCell call(final DatePicker datePicker) {
                return new DateCell() {
                    @Override public void updateItem(LocalDate item, boolean empty) {
                        super.updateItem(item, empty);

                        if (datesWithAppointments.contains(item)) {
                            setStyle("-fx-background-color: #00a03c;");
                        }

                        if (item.isBefore(LocalDate.now())) {
                            setDisable(true);
                        }
                    }
                };
            }
        };

        datePicker.setDayCellFactory(dayCellFactory);

        datePicker.showingProperty().addListener((obs, wasShowing, isShowing) -> {
            if (isShowing) {
                DatePickerSkin skin = (DatePickerSkin) datePicker.getSkin();
                DatePickerContent content = (DatePickerContent) skin.getPopupContent();

                content.displayedYearMonthProperty().addListener((o, oldMonth, newMonth) -> {
                    updateDatePickerAppointments(content.displayedYearMonthProperty().get());
                    datePicker.setDayCellFactory(dayCellFactory);
                    content.updateValues();
                });
            }
        });
    }

    // Refresh the list of available slots
    @FXML
    private void refreshSlots() {
        getDate();
    }

    // Book selected slot button handler
    @FXML
    private void onBookSlot() {
        Appointment selectedAppointment = slotListView.getSelectionModel().getSelectedItem();
        AppointmentType selectedAppointmentType = appointmentTypeComboBox.getSelectionModel().getSelectedItem();

        if (selectedAppointmentType == null) {
            showAlert("Error", "Please select an appointment type", Alert.AlertType.ERROR);
            return;
        }

        if (selectedAppointment == null) {
            showAlert("Error", "Please select a booking slot", Alert.AlertType.ERROR);
            return;
        }

        APIResponse<Appointment> bookingResponse = apiController.bookAppointment(selectedAppointment.getId(), selectedAppointmentType.getId());

        if (bookingResponse.isSuccessful()) {
            showAlert("Success", "Booking succeeded", Alert.AlertType.INFORMATION);
        } else {
            showAlert("Error", bookingResponse.getErrorMessage(), Alert.AlertType.ERROR);
        }

        getDate();
    }

    // View my bookings button handler
    @FXML
    private void onViewMyBookings() {
        viewController.activateView("calendar");
    }

    // Gets selected date and shows available appointments on that date
    @FXML
    private void getDate() {
        LocalDate date = datePicker.getValue();
        if (date != null) {
            appointmentModel.updateByDate(date);
        }
    }
}