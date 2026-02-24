package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.BookingManager;
import ac.uk.southampton.sddp.group45.application.TimeSlot;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.scene.input.MouseButton;
import java.util.List;
import java.util.Optional;

public class BookingController extends Controller {
    @FXML private ListView<TimeSlot> slotListView;
    @FXML private TextField patientNameField;
    @FXML private ComboBox<String> appointmentTypeComboBox;
    private BookingManager bookingManager;

    public BookingController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
        this.bookingManager = BookingManager.getInstance();
    }

    @Override
    protected void load() { refreshSlots(); }

    @FXML
    public void initialize() {
        patientNameField.setText("Patient User");
        appointmentTypeComboBox.setItems(FXCollections.observableArrayList(
                "Initial Consultation", "Follow-up Visit", "STI Screening",
                "Contraception Consultation", "PrEP Assessment", "General Check-up"));
        appointmentTypeComboBox.setValue("Initial Consultation");
        refreshSlots();

        // 双击时间段直接预约
        slotListView.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY
                    && event.getClickCount() == 2
                    && slotListView.getSelectionModel().getSelectedItem() != null) {
                onBookSlot();
            }
        });
    }

    @FXML
    private void refreshSlots() {
        List<TimeSlot> available = bookingManager.getAvailableSlots();
        slotListView.setItems(FXCollections.observableArrayList(available));
        if (available.isEmpty()) showAlert("Info", "No available slots at the moment.", Alert.AlertType.INFORMATION);
    }

    @FXML
    private void onBookSlot() {
        TimeSlot selected = slotListView.getSelectionModel().getSelectedItem();
        if (selected == null) { showAlert("Error", "Please select a time slot first", Alert.AlertType.WARNING); return; }

        String patientName = patientNameField.getText().trim();
        String type = appointmentTypeComboBox.getValue();
        if (patientName.isEmpty() || type == null) { showAlert("Error", "Please fill in all fields", Alert.AlertType.ERROR); return; }

        if (bookingManager.bookSlot(selected.getId(), patientName, type)) {
            showAlert("Success", "Appointment Confirmed!\n\nPatient: " + patientName + "\nType: " + type +
                    "\nDate: " + selected.formatDate() + "\nTime: " + selected.formatTimeOnly() +
                    "\nDoctor: " + selected.getDoctorName(), Alert.AlertType.INFORMATION);
            refreshSlots();
        } else {
            showAlert("Error", "Booking failed. Please select another slot.", Alert.AlertType.ERROR);
            refreshSlots();
        }
    }

    @FXML
    private void onViewMyBookings() {
        String patientName = patientNameField.getText().trim();
        List<TimeSlot> myBookings = bookingManager.getPatientBookings(patientName);
        if (myBookings.isEmpty()) { showAlert("Info", "You have no bookings yet.", Alert.AlertType.INFORMATION); return; }

        StringBuilder msg = new StringBuilder("Your Bookings:\n\n");
        for (TimeSlot slot : myBookings) {
            msg.append("- ").append(slot.formatDate()).append(" at ").append(slot.formatTimeOnly())
                    .append(" with ").append(slot.getDoctorName()).append("\n  Type: ").append(slot.getType()).append("\n\n");
        }
        showAlert("My Bookings", msg.toString(), Alert.AlertType.INFORMATION);
    }

    @FXML
    private void onCancelBooking() {
        String patientName = patientNameField.getText().trim();
        List<TimeSlot> myBookings = bookingManager.getPatientBookings(patientName);
        if (myBookings.isEmpty()) { showAlert("Info", "You have no bookings to cancel.", Alert.AlertType.INFORMATION); return; }

        ChoiceDialog<TimeSlot> dialog = new ChoiceDialog<>(myBookings.get(0), myBookings);
        dialog.setTitle("Cancel Booking");
        dialog.setHeaderText("Select a booking to cancel:");
        Optional<TimeSlot> result = dialog.showAndWait();
        result.ifPresent(slot -> {
            if (bookingManager.cancelBooking(slot.getId())) {
                showAlert("Success", "Booking cancelled successfully.", Alert.AlertType.INFORMATION);
                refreshSlots();
            } else showAlert("Error", "Failed to cancel booking.", Alert.AlertType.ERROR);
        });
    }

    @FXML private void onGoBack() { viewController.activateView("home"); }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type); alert.setTitle(title); alert.setHeaderText(null); alert.setContentText(content); alert.showAndWait();
    }
}