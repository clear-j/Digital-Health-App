package ac.uk.southampton.sddp.group45.application.controllers;

import javafx.application.Platform;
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
            Platform.runLater(() -> {
                viewController.activateView("home");
            });
        }).exceptionally(ex -> {
            System.err.println("Authentication error: " + ex.getMessage());
            Platform.runLater(() -> {
                // Still go to home even if there is an error
                viewController.activateView("home");
            });
            return null;
        });
    }
}