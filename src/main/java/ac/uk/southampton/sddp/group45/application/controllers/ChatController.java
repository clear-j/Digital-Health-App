package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.jsonobjects.ChatMessage;
import ac.uk.southampton.sddp.group45.application.models.AppointmentModel;
import ac.uk.southampton.sddp.group45.application.models.UserModel;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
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

    UserModel userModel;
    AppointmentModel appointmentModel;

    public ChatController(ViewController viewController, APIController apiController, UserModel userModel, AppointmentModel appointmentModel) {
        super(viewController, apiController);

        this.userModel = userModel;
        this.appointmentModel = appointmentModel;
    }

    @FXML
    private void initialize() {
        chatMessages.setItems(messages);
    }

    @FXML
    private void onSend() {
        String from;
        String to;

        // Decide who to send messages to based on whether the user is a physician or patient
        if (userModel.getType() == 0) {
            from = appointmentModel.getCurrentAppointment().getBooking().getPatient().getId();
            to = appointmentModel.getCurrentAppointment().getPhysician().getId();
        } else {
            from = appointmentModel.getCurrentAppointment().getPhysician().getId();
            to = appointmentModel.getCurrentAppointment().getBooking().getPatient().getId();
        }

        // Send chat message to other user
        session.send("/app/chat", new ChatMessage(message.getText(), from, to));

        // Display the sent message
        messages.add(userModel.getName() + " - " + message.getText());

        // Clear message box ready for next message
        message.clear();
    }

    @Override
    protected void load() {
        // Update models
        userModel.update();
        appointmentModel.updateCurrentAppointment();

        // If the user is not currently in an appointment, send them back to the home screen
        if (appointmentModel.getCurrentAppointment() == null) {
            viewController.activateView("home");
            showAlert("No active appointment", "You do not have an active appointment at the moment", Alert.AlertType.INFORMATION);
            return;
        }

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
                    name = appointmentModel.getCurrentAppointment().getBooking().getPatient().getName();
                } else {
                    name = appointmentModel.getCurrentAppointment().getPhysician().getName();
                }

                // Display received message
                Platform.runLater(() -> messages.add(name + " - " + message.getContent()));
            }
        });
    }

    @Override
    protected void unload() {
        appointmentModel.updateCurrentAppointment();

        // Disconnect from websocket session on exit from chat
        if (appointmentModel.getCurrentAppointment() != null && session != null) {
            session.disconnect();
            session = null;

            messages.clear();
        }
    }
}
