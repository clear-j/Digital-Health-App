package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
import ac.uk.southampton.sddp.group45.application.jsonobjects.ChatMessage;
import ac.uk.southampton.sddp.group45.application.models.AppointmentModel;
import ac.uk.southampton.sddp.group45.application.models.UserModel;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import org.jspecify.annotations.Nullable;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;

import java.lang.reflect.Type;
import java.util.concurrent.ExecutionException;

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

        if (userModel.getType() == 0) {
            from = appointmentModel.currentAppointment.getPatientId();
            to = appointmentModel.currentAppointment.getPhysicianId();
        } else {
            from = appointmentModel.currentAppointment.getPhysicianId();
            to = appointmentModel.currentAppointment.getPatientId();
        }

        session.send("/app/chat", new ChatMessage(message.getText(), from, to));
        messages.add(userModel.getName() + " - " + message.getText());

        message.clear();
    }

    @Override
    protected void load() {
        messages.clear();

        userModel.update();
        appointmentModel.update();

        if (appointmentModel.currentAppointment == null) {
            return;
        }

        session = apiController.connectWebsocket();

        session.subscribe("/user/queue/reply", new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return ChatMessage.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                ChatMessage message = (ChatMessage) payload;
                Platform.runLater(() -> messages.add(message.getFrom() + " - " + message.getContent()));
            }
        });
    }

    @Override
    protected void unload() {
        if (session != null) {
            session.disconnect();
            session = null;
        }
    }
}
