package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.models.UserModel;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.text.Text;

import java.io.IOException;
import java.net.CookieHandler;
import java.net.CookieManager;
import java.sql.Date;

public class HomeController extends Controller {
    @FXML
    private Text name;

    @FXML
    private Text email;

    @FXML
    private Text nhsNumber;

    @FXML
    private Button availabilityButton;

    @FXML
    private Button bookingButton;

    private final UserModel userModel;

    public HomeController(ViewController viewController, APIController apiController, UserModel userModel) {
        super(viewController, apiController);

        this.userModel = userModel;
    }

    @FXML
    private void initialize() {
        bookingButton.visibleProperty().bind(
                Bindings.createBooleanBinding(() -> userModel.getType() == 0)
        );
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
    private void goToCalendar() {
        viewController.activateView("calendar");
    }

    @FXML
    private void goToClinicianAvailability() {
        // TODO: Verify user is a clinician before allowing access
        viewController.activateView("clinician-availability");
    }

    @FXML
    private void goToChatBooking() {
        viewController.activateView("chat-booking");
    }

    @FXML
    private void goToPreferences() {
        viewController.activateView("preferences");
    }

    public void load() {
        userModel.setValues(apiController.getUser(), apiController.getUserInfo());
    }
}
