package ac.uk.southampton.sddp.group45.application;

import javafx.fxml.FXML;
import java.security.NoSuchAlgorithmException;

public class LoginController extends Controller {
    public LoginController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
    }

    @FXML
    private void login() throws NoSuchAlgorithmException {
        // TEMPORARY: Skip backend authentication for Sprint 1 frontend testing
        // TODO: Restore authentication when backend is ready
        viewController.activateView("home");

        /* PRODUCTION CODE (restore when backend is ready):
        apiController.authenticate().thenRun(() -> {
            viewController.activateView("home");
        });
        */
    }
}