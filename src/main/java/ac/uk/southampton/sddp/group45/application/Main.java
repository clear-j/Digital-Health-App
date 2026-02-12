package ac.uk.southampton.sddp.group45.application;

import ac.uk.southampton.sddp.group45.application.controllers.*;
import ac.uk.southampton.sddp.group45.application.models.AppointmentModel;
import ac.uk.southampton.sddp.group45.application.controllers.*;
import ac.uk.southampton.sddp.group45.application.models.UserModel;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.CookieHandler;
import java.net.CookieManager;
import java.security.NoSuchAlgorithmException;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        CookieManager cookieManager = new CookieManager();
        CookieHandler.setDefault(cookieManager);

        APIController apiController = new APIController();
        ViewController viewController = new ViewController(stage, apiController);
        UserModel userModel = new UserModel();
        AppointmentModel appointmentModel = new AppointmentModel();

        // Load FXML views and register them with the ViewController
        FXMLLoader loginLoader = new FXMLLoader(getClass().getResource("login-view.fxml"));
        loginLoader.setControllerFactory(_ -> new LoginController(viewController, apiController));
        viewController.addView("login", new SceneControllerPair(new Scene(loginLoader.load(), 500, 400), loginLoader.getController()));


        // Register View
        FXMLLoader registerLoader = new FXMLLoader(getClass().getResource("register-view.fxml"));
        registerLoader.setControllerFactory(_ -> new RegisterController(viewController, apiController));
        viewController.addView("register", new SceneControllerPair(new Scene(registerLoader.load(), 500, 400), registerLoader.getController()));


        // Home View
        FXMLLoader homeLoader = new FXMLLoader(getClass().getResource("home-view.fxml"));
        homeLoader.setControllerFactory(_ -> new HomeController(viewController, apiController, userModel));
        viewController.addView("home", new SceneControllerPair(new Scene(homeLoader.load(), 500, 400), homeLoader.getController()));


        // Sprint 1: User Booking View (User Story #1)
        FXMLLoader userBookingLoader = new FXMLLoader(getClass().getResource("user-booking-view.fxml"));
        userBookingLoader.setControllerFactory(param -> new BookingController(viewController, apiController, appointmentModel));
        viewController.addView("user-booking", new SceneControllerPair(new Scene(userBookingLoader.load(), 500, 400), userBookingLoader.getController()));


        // Sprint 1: Clinician Availability View (User Story #5)
        FXMLLoader clinicianLoader = new FXMLLoader(getClass().getResource("clinician-availability-view.fxml"));
        clinicianLoader.setControllerFactory(param -> new ClinicianController(viewController, apiController));
        viewController.addView("clinician-availability", new SceneControllerPair(new Scene(clinicianLoader.load(), 500, 400), clinicianLoader.getController()));


        FXMLLoader calendarLoader = new FXMLLoader(getClass().getResource("calendar-view.fxml"));
        calendarLoader.setControllerFactory(_ -> new CalendarController(viewController, apiController));
        viewController.addView("calendar", new SceneControllerPair(new Scene(calendarLoader.load(), 500, 400), calendarLoader.getController()));

        FXMLLoader chatBookingLoader = new FXMLLoader(getClass().getResource("chat-booking-view.fxml"));
        chatBookingLoader.setControllerFactory(_ -> new ChatBookingController(viewController, apiController, appointmentModel));
        viewController.addView("chat-booking", new SceneControllerPair(new Scene(chatBookingLoader.load(), 500, 400), chatBookingLoader.getController()));

        FXMLLoader preferencesLoader = new FXMLLoader(getClass().getResource("preferences-view.fxml"));
        preferencesLoader.setControllerFactory(_ -> new PreferencesController(viewController, apiController));
        viewController.addView("preferences", new SceneControllerPair(new Scene(preferencesLoader.load(), 500, 400), preferencesLoader.getController()));

        // Send user to login page
        viewController.activateView("login");
    }
}
