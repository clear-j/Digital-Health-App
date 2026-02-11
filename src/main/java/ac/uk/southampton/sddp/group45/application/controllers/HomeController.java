package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.models.UserModel;
import javafx.fxml.FXML;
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

    private final UserModel userModel;

    public HomeController(ViewController viewController, APIController apiController, UserModel userModel) {
        super(viewController, apiController);

        this.userModel = userModel;
    }

    @FXML
    private void logout() {
        apiController.setToken(null);
        CookieHandler handler = CookieHandler.getDefault();

        if (handler instanceof CookieManager cm) {
            cm.getCookieStore().removeAll();
        }
        viewController.activateView("home");
    }

    @FXML
    private void getUserInfo() throws IOException {
        System.out.println(apiController.getAvailableAppointmentsByDate(new Date(126, 2, 11)));
    }

    @FXML
    private void initialize() {
        name.textProperty().bind(userModel.nameProperty());
        email.textProperty().bind(userModel.emailProperty());
        nhsNumber.textProperty().bind(userModel.nhsNumberProperty());
    }

    public void load() {
        userModel.setValues(apiController.getUser(), apiController.getUserInfo());
    }
}
