package ac.uk.southampton.sddp.group45.application;

import ac.uk.southampton.sddp.group45.application.controllers.*;
import ac.uk.southampton.sddp.group45.application.models.UserModel;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.CookieHandler;
import java.net.CookieManager;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        CookieHandler.setDefault(new CookieManager());

        APIController apiController = new APIController();
        ViewController viewController = new ViewController(stage, apiController);
        UserModel userModel = new UserModel();

        FXMLLoader loginLoader = new FXMLLoader(getClass().getResource("login-view.fxml"));
        loginLoader.setControllerFactory(_ -> new LoginController(viewController, apiController));
        viewController.addView("login", new SceneControllerPair(new Scene(loginLoader.load(), 500, 400), loginLoader.getController()));

        FXMLLoader registerLoader = new FXMLLoader(getClass().getResource("register-view.fxml"));
        registerLoader.setControllerFactory(_ -> new RegisterController(viewController, apiController));
        viewController.addView("register", new SceneControllerPair(new Scene(registerLoader.load(), 500, 400), registerLoader.getController()));

        FXMLLoader homeLoader = new FXMLLoader(getClass().getResource("home-view.fxml"));
        homeLoader.setControllerFactory(_ -> new HomeController(viewController, apiController, userModel));
        viewController.addView("home", new SceneControllerPair(new Scene(homeLoader.load(), 500, 400), homeLoader.getController()));

        FXMLLoader userBookingLoader = new FXMLLoader(getClass().getResource("user-booking-view.fxml"));
        userBookingLoader.setControllerFactory(_ -> new BookingController(viewController, apiController));
        viewController.addView("user-booking", new SceneControllerPair(new Scene(userBookingLoader.load(), 500, 600), userBookingLoader.getController()));

        FXMLLoader clinicianLoader = new FXMLLoader(getClass().getResource("clinician-availability-view.fxml"));
        clinicianLoader.setControllerFactory(_ -> new ClinicianController(viewController, apiController));
        viewController.addView("clinician-availability", new SceneControllerPair(new Scene(clinicianLoader.load(), 500, 500), clinicianLoader.getController()));

        FXMLLoader calendarLoader = new FXMLLoader(getClass().getResource("calendar-view.fxml"));
        calendarLoader.setControllerFactory(_ -> new CalendarController(viewController, apiController));
        viewController.addView("calendar", new SceneControllerPair(new Scene(calendarLoader.load(), 500, 400), calendarLoader.getController()));

        viewController.activateView("login");
    }
}