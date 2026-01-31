package ac.uk.southampton.sddp.group45.application;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

import java.net.URI;
import java.net.URL;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.ExecutionException;

public class LoginController extends Controller {
    @FXML
    private TextField username;
    @FXML
    private TextField password;

    public LoginController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
    }

    @FXML
    private void login() throws NoSuchAlgorithmException, ExecutionException, InterruptedException {
        Authentication auth = new Authentication();
        auth.oauthLogin().thenAccept(token -> {
            apiController.setToken(token);
            viewController.activateView("home");
        });
    }
}
