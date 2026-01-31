package ac.uk.southampton.sddp.group45.application;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;

public class RegisterController extends Controller {
    @FXML
    private TextField name;
    @FXML
    private TextField username;
    @FXML
    private TextField password;

    public RegisterController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
    }
}
