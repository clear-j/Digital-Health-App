package ac.uk.southampton.sddp.group45.application.models;

import ac.uk.southampton.sddp.group45.application.controllers.APIController;
import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class AppointmentModel extends Model {
    private ObservableList<Appointment> availableAppointments = FXCollections.observableArrayList();

    public Appointment currentAppointment;

    public AppointmentModel(APIController apiController) {
        super(apiController);
    }

    public ObservableList<Appointment> availableAppointments() {
        return availableAppointments;
    }

    public void update() {
        List<Appointment> appointments = apiController.getAvailableAppointments();

        availableAppointments.clear();
        availableAppointments.addAll(appointments);

        currentAppointment = apiController.getActiveAppointment();
    }

    public void updateByDate(LocalDate date) {
        List<Appointment> appointments = apiController.getAvailableAppointmentsByDate(date);
        availableAppointments.clear();
        availableAppointments.addAll(appointments);
    }

    public void clear() {
        availableAppointments.clear();
    }
}
