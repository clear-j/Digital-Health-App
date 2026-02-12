package ac.uk.southampton.sddp.group45.application.controllers;

import javafx.fxml.FXML;
import java.security.NoSuchAlgorithmException;

public class LoginController extends Controller {
    public LoginController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
    }

    @Override
    protected void load() {

    }

    @FXML
    private void login() throws NoSuchAlgorithmException {
        apiController.authenticate().thenRun(() -> {
            viewController.activateView("home");
        });
    }
}