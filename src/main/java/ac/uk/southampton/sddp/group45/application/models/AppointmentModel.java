package ac.uk.southampton.sddp.group45.application.models;

import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;

public class AppointmentModel {
    private ObservableList<Appointment> availableAppointments = FXCollections.observableArrayList();

    public ObservableList<Appointment> availableAppointments() {
        return availableAppointments;
    }

    public void setValues(List<Appointment> availableAppointments) {
        this.availableAppointments.clear();
        this.availableAppointments.addAll(availableAppointments);
    }
}
