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

public class LoginController extends Controller {
    @FXML
    private TextField username;
    @FXML
    private TextField password;

    public LoginController(ViewController viewController) {
        super(viewController);
    }

    @FXML
    private void login() throws NoSuchAlgorithmException {
        Authentication auth = new Authentication();
        auth.oauthLogin();
    }
}
