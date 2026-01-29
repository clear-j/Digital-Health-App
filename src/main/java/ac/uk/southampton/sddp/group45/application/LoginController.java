package ac.uk.southampton.sddp.group45.application;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;

public class LoginController extends Controller {
    @FXML
    private TextField username;
    @FXML
    private TextField password;

    @FXML
    private void login() {
        System.out.println("Hello");
    }
}
