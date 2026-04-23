package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.jsonobjects.Booking;
import ac.uk.southampton.sddp.group45.application.jsonobjects.ChatMessage;
import ac.uk.southampton.sddp.group45.application.models.AppointmentModel;
import ac.uk.southampton.sddp.group45.application.models.BookingModel;
import ac.uk.southampton.sddp.group45.application.models.UserModel;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;

import java.lang.reflect.Type;

import static ac.uk.southampton.sddp.group45.application.Utils.showAlert;

public class ChatController extends Controller {
    ObservableList<String> messages = FXCollections.observableArrayList();

    StompSession session;

    @FXML
    ListView<String> chatMessages;

    @FXML
    TextField message;

    @FXML
    private Button appointmentNotesButton;

    private UserModel userModel;
    private AppointmentModel appointmentModel;
    private BookingModel bookingModel;

    public ChatController(ViewController viewController, APIController apiController, UserModel userModel, AppointmentModel appointmentModel, BookingModel bookingModel) {
        super(viewController, apiController);

        this.userModel = userModel;
        this.appointmentModel = appointmentModel;
        this.bookingModel = bookingModel;
    }

    @FXML
    private void initialize() {
        chatMessages.setItems(messages);

        appointmentNotesButton.visibleProperty().bind(
                Bindings.createBooleanBinding(() -> userModel.getType() == 1, userModel.typeProperty())
        );
        appointmentNotesButton.managedProperty().bind(appointmentNotesButton.visibleProperty());
    }

    @FXML
    private void onSend() {
        String from;
        String to;

        // Decide who to send messages to based on whether the user is a physician or patient
        if (userModel.getType() == 0) {
            from = bookingModel.getCurrentBooking().getPatient().getId();
            to = bookingModel.getCurrentBooking().getAppointment().getPhysician().getId();
        } else {
            from = bookingModel.getCurrentBooking().getAppointment().getPhysician().getId();
            to = bookingModel.getCurrentBooking().getPatient().getId();
        }

        // Send chat message to other user
        session.send("/app/chat", new ChatMessage(message.getText(), from, to));

        // Display the sent message
        messages.add(userModel.getName() + " - " + message.getText());

        // Clear message box ready for next message
        message.clear();

        // Scroll to bottom od messages
        chatMessages.scrollTo(messages.size());
    }

    @Override
    protected void load() {
        viewController.getView("chat").getScene().setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                onSend();
            }
        });

        // Update models
        userModel.update();
        bookingModel.updateCurrentBooking();

        // If the user is not currently in an appointment, send them back to the home screen
        if (bookingModel.getCurrentBooking() == null) {
            viewController.activateView("home");
            showAlert("No active appointment", "You do not have an active appointment at the moment", Alert.AlertType.INFORMATION);
            return;
        }

        // To allow AppointmentNotesController to select correct appointment
        bookingModel.setSelectedBooking(bookingModel.getCurrentBooking());

        // Handle websocket connection
        session = apiController.connectWebsocket();

        session.subscribe("/user/queue/reply", new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return ChatMessage.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                ChatMessage message = (ChatMessage) payload;

                String name;

                // Decide whether to label received messages with the physician's or the patient's name
                if (userModel.getType() == 1) {
                    name = bookingModel.getCurrentBooking().getPatient().getName();
                } else {
                    name = bookingModel.getCurrentBooking().getAppointment().getPhysician().getName();
                }

                // Display received message
                Platform.runLater(() -> {
                    messages.add(name + " - " + message.getContent());
                    chatMessages.scrollTo(messages.size());
                });
            }
        });
    }

    @FXML
    private void goToAppointmentNotes() {
        viewController.secondWindow("appointment-notes");
    }

    @Override
    protected void unload() {
        bookingModel.updateCurrentBooking();

        // Disconnect from websocket session on exit from chat
        if (bookingModel.getCurrentBooking() != null && session != null) {
            session.disconnect();
            session = null;

            messages.clear();
        }
    }
}
