package ac.uk.southampton.sddp.group45.application.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

import java.io.IOException;

public class RegisterController extends Controller {
    @FXML
    private TextField nhsNumber;

    @FXML
    private ComboBox<String> genderSelection;

    public RegisterController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
    }

    @FXML
    private void register() {
        if (apiController.updateUserInfo(nhsNumber.getText()).isSuccessful()) {
            viewController.activateView("home");
        } else {
            viewController.activateView("login");
        }
    }

    @FXML
    public void initialize() {
        ObservableList<String> genderOptions = FXCollections.observableArrayList(
                "Male", "Female", "Non-binary", "Prefer not to say"
        );

        genderSelection.setItems(genderOptions);
    }

    @Override
    protected void load() {}

    @Override
    protected void unload() {}
}
