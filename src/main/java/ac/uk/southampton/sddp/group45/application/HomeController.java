package ac.uk.southampton.sddp.group45.application;

import javafx.fxml.FXML;

public class HomeController extends Controller {

    public HomeController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
    }

    @FXML
    public void initialize() {
        // TODO: Add welcome message for logged-in user
        // TODO: Display user's upcoming appointments on home screen
    }

    @FXML
    private void clearToken() {
        apiController.setToken(null);
        viewController.activateView("login");
    }

    @FXML
    private void goHome() {
        viewController.activateView("home");
    }

    @FXML
    private void goToBooking() {
        // TODO: Check if user has permission to book appointments
        viewController.activateView("user-booking");
    }

    @FXML
    private void goToClinicianAvailability() {
        // TODO: Verify user is a clinician before allowing access
        viewController.activateView("clinician-availability");
    }
}