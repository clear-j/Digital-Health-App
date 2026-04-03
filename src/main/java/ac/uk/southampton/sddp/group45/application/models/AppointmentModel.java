package ac.uk.southampton.sddp.group45.application.models;

import ac.uk.southampton.sddp.group45.application.controllers.APIController;
import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class AppointmentModel extends Model {
    private final ObservableList<Appointment> availableAppointments = FXCollections.observableArrayList();

    @Getter
    @Setter
    private Appointment selectedAppointment = null;

    @Getter
    private Appointment currentAppointment;
    @Getter
    private Appointment nextAppointment;

    public AppointmentModel(APIController apiController) {
        super(apiController);
    }

    public ObservableList<Appointment> availableAppointments() {
        return availableAppointments;
    }

    public void update() {
        List<Appointment> appointments = apiController.getAvailableAppointments().getResponse();

        availableAppointments.clear();
        availableAppointments.addAll(appointments);
    }

    public void updateCurrentAppointment() {
        currentAppointment = apiController.getActiveAppointment().getResponse();
    }

    public void updateNextAppointment() {
        nextAppointment = apiController.getNextAppointment().getResponse();
    }

    public void updateByDate(LocalDate date) {
        List<Appointment> appointments = apiController.getAvailableAppointmentsByDate(date).getResponse();

        availableAppointments.clear();
        availableAppointments.addAll(appointments);
    }

    public void clear() {
        availableAppointments.clear();
    }
}
