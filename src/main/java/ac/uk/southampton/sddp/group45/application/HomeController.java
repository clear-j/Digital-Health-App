package ac.uk.southampton.sddp.group45.application;

import javafx.fxml.FXML;

public class HomeController extends Controller {
    public HomeController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
    }

    @FXML
    private void clearToken() {
        apiController.setToken(null);
        viewController.activateView("home");
    }

    @FXML
    private void goHome() {
        viewController.activateView("home");
    }
}
