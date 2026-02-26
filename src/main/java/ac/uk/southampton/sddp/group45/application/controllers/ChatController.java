package ac.uk.southampton.sddp.group45.application.controllers;

import javafx.beans.property.ListProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

public class ChatController extends Controller {
    ObservableList<String> messages = FXCollections.observableArrayList();

    @FXML
    ListView<String> chatMessages;

    @FXML
    TextField message;

    public ChatController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
    }

    @FXML
    private void initialize() {
        chatMessages.setItems(messages);
    }

    @FXML
    private void onSend() {
        messages.add(message.getText());
        message.setText("");
    }

    @Override
    protected void load() {
        messages.clear();
    }
}
