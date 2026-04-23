package ac.uk.southampton.sddp.group45.application;
import ac.uk.southampton.sddp.group45.application.models.BookingModel;
import ac.uk.southampton.sddp.group45.application.controllers.*;
import ac.uk.southampton.sddp.group45.application.models.AppointmentModel;
import ac.uk.southampton.sddp.group45.application.models.UserModel;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.io.IOException;
import java.net.CookieHandler;
import java.net.CookieManager;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        CookieManager cookieManager = new CookieManager();
        CookieHandler.setDefault(cookieManager);

        APIController apiController = new APIController();
        ViewController viewController = new ViewController(stage, apiController);
        UserModel userModel = new UserModel(apiController);
        BookingModel bookingModel = new BookingModel(apiController);
        AppointmentModel appointmentModel = new AppointmentModel(apiController);

        Callback<Class<?>, Object> controllerFactory = type -> {
            if (type == MenuController.class) {
                return new MenuController(viewController, apiController);
            } else if (type == LoginController.class) {
                return new LoginController(viewController, apiController);
            } else if (type == RegisterController.class) {
                return new RegisterController(viewController, apiController);
            } else if (type == HomeController.class) {
                return new HomeController(viewController, apiController, userModel, bookingModel);
            } else if (type == BookingController.class) {
                return new BookingController(viewController, apiController, userModel, appointmentModel);
            } else if (type == ClinicianController.class) {
                return new ClinicianController(viewController, apiController, userModel);
            } else if (type == CalendarController.class) {
                return new CalendarController(viewController, apiController, userModel, appointmentModel, bookingModel);
            } else if (type == PreferencesController.class) {
                return new PreferencesController(viewController, apiController, userModel);
            } else if (type == PatientInfoController.class) {
                return new PatientInfoController(viewController, apiController);
            } else if (type == ChatController.class) {
                return new ChatController(viewController, apiController, userModel, appointmentModel, bookingModel);
            } else if (type == AppointmentInformationController.class) {
                return new AppointmentInformationController(viewController, apiController, bookingModel);
            }else if (type == AdminController.class) {
                return new AdminController(viewController, apiController, userModel, appointmentModel, bookingModel);
            } else {
                try {
                    return type.getConstructor().newInstance();
                } catch (Exception ex) {
                    throw new RuntimeException();
                }
            }
        };

        // Load FXML views and register them with the ViewController
        FXMLLoader loginLoader = new FXMLLoader(getClass().getResource("login-view.fxml"));
        loginLoader.setControllerFactory(controllerFactory);
        viewController.addView("login", new SceneControllerPair(new Scene(loginLoader.load(), 500, 550), loginLoader.getController()));

        // Register View
        FXMLLoader registerLoader = new FXMLLoader(getClass().getResource("register-view.fxml"));
        registerLoader.setControllerFactory(controllerFactory);
        viewController.addView("register", new SceneControllerPair(new Scene(registerLoader.load(), 500, 550), registerLoader.getController()));

        // Home View
        FXMLLoader homeLoader = new FXMLLoader(getClass().getResource("home-view.fxml"));
        homeLoader.setControllerFactory(controllerFactory);
        viewController.addView("home", new SceneControllerPair(new Scene(homeLoader.load(), 500, 550), homeLoader.getController()));


        // Sprint 1: User Booking View (User Story #1)
        FXMLLoader userBookingLoader = new FXMLLoader(getClass().getResource("user-booking-view.fxml"));
        userBookingLoader.setControllerFactory(controllerFactory);
        viewController.addView("user-booking", new SceneControllerPair(new Scene(userBookingLoader.load(), 500, 550), userBookingLoader.getController()));


        // Sprint 1: Clinician Availability View (User Story #5)
        FXMLLoader clinicianLoader = new FXMLLoader(getClass().getResource("clinician-availability-view.fxml"));
        clinicianLoader.setControllerFactory(controllerFactory);
        viewController.addView("clinician-availability", new SceneControllerPair(new Scene(clinicianLoader.load(), 500, 550), clinicianLoader.getController()));

        FXMLLoader calendarLoader = new FXMLLoader(getClass().getResource("calendar-view.fxml"));
        calendarLoader.setControllerFactory(controllerFactory);
        viewController.addView("calendar", new SceneControllerPair(new Scene(calendarLoader.load(), 500, 650), calendarLoader.getController()));

        FXMLLoader preferencesLoader = new FXMLLoader(getClass().getResource("preferences-view.fxml"));
        preferencesLoader.setControllerFactory(controllerFactory);
        viewController.addView("preferences", new SceneControllerPair(new Scene(preferencesLoader.load(), 500, 500), preferencesLoader.getController()));

        FXMLLoader chatLoader = new FXMLLoader(getClass().getResource("chat-view.fxml"));
        chatLoader.setControllerFactory(controllerFactory);
        viewController.addView("chat", new SceneControllerPair(new Scene(chatLoader.load(), 500, 400), chatLoader.getController()));


        FXMLLoader patientInfoLoader = new FXMLLoader(getClass().getResource("patient-info-view.fxml"));
        patientInfoLoader.setControllerFactory(controllerFactory);
        viewController.addView("patient-info", new SceneControllerPair(new Scene(patientInfoLoader.load(), 500, 500), patientInfoLoader.getController()));

        FXMLLoader appointmentInfoLoader = new FXMLLoader(getClass().getResource("appointment-info-view.fxml"));
        appointmentInfoLoader.setControllerFactory(controllerFactory);
        viewController.addView("appointment-info", new SceneControllerPair(new Scene(appointmentInfoLoader.load(), 500, 500), appointmentInfoLoader.getController()));

        FXMLLoader adminLoader = new FXMLLoader(getClass().getResource("admin-view.fxml"));
        adminLoader.setControllerFactory(controllerFactory);
        viewController.addView("admin", new SceneControllerPair(new Scene(adminLoader.load(), 500, 500), adminLoader.getController()));

        // Send user to login page
        viewController.activateView("login");
    }
}
