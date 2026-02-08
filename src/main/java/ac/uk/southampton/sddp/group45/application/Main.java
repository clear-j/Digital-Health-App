package ac.uk.southampton.sddp.group45.application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException, NoSuchAlgorithmException {
        APIController apiController = new APIController();
        ViewController viewController = new ViewController(stage, apiController);
        UserModel userModel = new UserModel();

        // Login View
        FXMLLoader loginLoader = new FXMLLoader(getClass().getResource("login-view.fxml"));
        loginLoader.setControllerFactory(param -> new LoginController(viewController, apiController));
        Scene loginScene = new Scene(loginLoader.load(), 320, 240);
        viewController.addView("login", loginScene);


        // Register View
        FXMLLoader registerLoader = new FXMLLoader(getClass().getResource("register-view.fxml"));
        registerLoader.setControllerFactory(param -> new RegisterController(viewController, apiController));
        Scene registerScene = new Scene(registerLoader.load(), 320, 240);
        viewController.addView("register", registerScene);


        // Home View
        FXMLLoader homeLoader = new FXMLLoader(getClass().getResource("home-view.fxml"));
        homeLoader.setControllerFactory(param -> new HomeController(viewController, apiController));
        Scene homeScene = new Scene(homeLoader.load(), 600, 700);
        viewController.addView("home", homeScene);


        // Sprint 1: User Booking View (User Story #1)
        FXMLLoader userBookingLoader = new FXMLLoader(getClass().getResource("user-booking-view.fxml"));
        userBookingLoader.setControllerFactory(param -> new BookingController(viewController, apiController));
        Scene userBookingScene = new Scene(userBookingLoader.load(), 450, 600);
        viewController.addView("user-booking", userBookingScene);


        // Sprint 1: Clinician Availability View (User Story #5)
        FXMLLoader clinicianLoader = new FXMLLoader(getClass().getResource("clinician-availability-view.fxml"));
        clinicianLoader.setControllerFactory(param -> new ClinicianController(viewController, apiController));
        Scene clinicianScene = new Scene(clinicianLoader.load(), 450, 550);
        viewController.addView("clinician-availability", clinicianScene);


        viewController.activateView("login");

    }
}