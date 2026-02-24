package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.models.UserModel;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class HomeController extends Controller {

    @FXML private Label nameLabel;
    @FXML private Label roleLabel;
    @FXML private Label emailLabel;
    @FXML private Label nhsLabel;
    @FXML private Button bookingButton;
    @FXML private Button availabilityButton;

    private final UserModel userModel;

    public HomeController(ViewController viewController, APIController apiController, UserModel userModel) {
        super(viewController, apiController);
        this.userModel = userModel;
    }

    @FXML
    private void initialize() {
        if (nameLabel != null)
            nameLabel.textProperty().bind(userModel.nameProperty());

        if (roleLabel != null)
            roleLabel.textProperty().bind(
                    Bindings.when(userModel.typeProperty().isEqualTo(0))
                            .then("Patient")
                            .otherwise(
                                    Bindings.when(userModel.typeProperty().isEqualTo(1))
                                            .then("Clinician")
                                            .otherwise(""))
            );

        if (emailLabel != null)
            emailLabel.textProperty().bind(userModel.emailProperty());

        if (nhsLabel != null)
            nhsLabel.textProperty().bind(userModel.nhsNumberProperty());

        if (bookingButton != null) {
            bookingButton.visibleProperty().bind(userModel.typeProperty().isEqualTo(0));
            bookingButton.managedProperty().bind(bookingButton.visibleProperty());
        }

        if (availabilityButton != null) {
            availabilityButton.visibleProperty().bind(userModel.typeProperty().isEqualTo(1));
            availabilityButton.managedProperty().bind(availabilityButton.visibleProperty());
        }
    }

    @FXML private void goToBooking() { viewController.activateView("user-booking"); }
    @FXML private void goHome() { viewController.activateView("home"); }
    @FXML private void goToCalendar() { viewController.activateView("calendar"); }
    @FXML private void goToClinicianAvailability() { viewController.activateView("clinician-availability"); }

    @FXML
    private void clearToken() {
        apiController.setToken(null);
        viewController.activateView("login");
    }

    @Override
    public void load() {
        userModel.setName("Loading...");
        userModel.setEmail("—");
        userModel.setNhsNumber("—");

        new Thread(() -> {
            try {
                var user = apiController.getUser();
                var userInfo = apiController.getUserInfo();
                Platform.runLater(() -> {
                    if (user != null && userInfo != null) {
                        userModel.setValues(user, userInfo);
                    } else {
                        userModel.setName("User");
                        userModel.setEmail("(unavailable)");
                        userModel.setNhsNumber("(unavailable)");
                    }
                });
            } catch (Exception e) {
                System.err.println("[HomeController] Error: " + e.getMessage());
                Platform.runLater(() -> {
                    userModel.setName("User");
                    userModel.setEmail("(unavailable)");
                    userModel.setNhsNumber("(unavailable)");
                });
            }
        }).start();
    }
}