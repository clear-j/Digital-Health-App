package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
import ac.uk.southampton.sddp.group45.application.models.AppointmentModel;
import ac.uk.southampton.sddp.group45.application.models.UserModel;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;

// BookingController - Handles User Story #1, allows users to view and book appointments
public class BookingController extends Controller {

    @FXML
    private ListView<Appointment> slotListView;

    @FXML
    private Label patientNameField;

    @FXML
    private ComboBox<String> appointmentTypeComboBox;

    private AppointmentModel appointmentModel;
    private UserModel userModel;

    // Constructor
    public BookingController(ViewController viewController, APIController apiController, UserModel userModel, AppointmentModel appointmentModel) {
        super(viewController, apiController);
        this.appointmentModel = appointmentModel;
        this.userModel = userModel;
    }

    @Override
    protected void load() {
        appointmentModel.update();
        userModel.update();
    }

    @Override
    protected void unload() {}

    // Called when FXML loads
    @FXML
    public void initialize() {
        // Setup appointment types with ComboBox for better UX
        appointmentTypeComboBox.setItems(FXCollections.observableArrayList(
                "Initial Consultation",
                "Follow-up Visit",
                "STI Screening",
                "Contraception Consultation",
                "PrEP Assessment",
                "General Check-up"
        ));
        appointmentTypeComboBox.setValue("Initial Consultation");

        slotListView.setItems(appointmentModel.availableAppointments());
        patientNameField.textProperty().bind(userModel.nameProperty());
    }

    // Refresh the list of available slots
    @FXML
    private void refreshSlots() {
        load();
    }

    // Book selected slot button handler
    @FXML
    private void onBookSlot() {
        Appointment selected = slotListView.getSelectionModel().getSelectedItem();

        // Prevent NPE if the user clicks 'Book' without picking a slot first
        if (selected == null) {
            showAlert("No Selection", "Please select a time slot first.", Alert.AlertType.WARNING);
            return;
        }

        // Notify of appointment booking
        if (apiController.bookAppointment(selected.getId())) {
            showAlert("Success", "Booking succeeded", Alert.AlertType.INFORMATION);
        } else {
            showAlert("Error", "Booking failed", Alert.AlertType.ERROR);
        }

        load();
    }

    // View my bookings button handler
    @FXML
    private void onViewMyBookings() {
        viewController.activateView("calendar");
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