package ac.uk.southampton.sddp.group45.application.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;

import java.io.IOException;

public class RegisterController extends Controller {
    @FXML
    private TextField nhsNumber;

    public RegisterController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
    }

    @FXML
    private void register() {
        if (apiController.registerUser(nhsNumber.getText())) {
            viewController.activateView("home");
        } else {
            viewController.activateView("login");
        }
    }

    public void load() {}
}
