package ac.uk.southampton.sddp.group45.application;
import ac.uk.southampton.sddp.group45.application.models.BookingModel;
import ac.uk.southampton.sddp.group45.application.controllers.*;
import ac.uk.southampton.sddp.group45.application.models.AppointmentModel;
import ac.uk.southampton.sddp.group45.application.models.UserModel;
import ac.uk.southampton.sddp.group45.application.services.ThemeManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.io.IOException;
import java.net.CookieHandler;
import java.net.CookieManager;

public class Main extends Application {
    final int WIDTH = 500;
    final int HEIGHT = 500;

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
                return new CalendarController(viewController, apiController, userModel, bookingModel);
            } else if (type == PreferencesController.class) {
                return new PreferencesController(viewController, apiController, userModel);
            } else if (type == AppointmentNotesController.class) {
                return new AppointmentNotesController(viewController, apiController, userModel, bookingModel);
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

        ThemeManager themeManager = ThemeManager.getInstance();

        // Load FXML views, register each Scene with the ThemeManager so
        // accessibility settings (theme, font size, spacing) apply to all pages.

        FXMLLoader loginLoader = new FXMLLoader(getClass().getResource("login-view.fxml"));
        loginLoader.setControllerFactory(controllerFactory);
        Scene loginScene = new Scene(loginLoader.load(), WIDTH, 550);
        themeManager.register(loginScene);
        viewController.addView("login", new SceneControllerPair(loginScene, loginLoader.getController()));

        FXMLLoader registerLoader = new FXMLLoader(getClass().getResource("register-view.fxml"));
        registerLoader.setControllerFactory(controllerFactory);
        Scene registerScene = new Scene(registerLoader.load(), WIDTH, 550);
        themeManager.register(registerScene);
        viewController.addView("register", new SceneControllerPair(registerScene, registerLoader.getController()));

        FXMLLoader homeLoader = new FXMLLoader(getClass().getResource("home-view.fxml"));
        homeLoader.setControllerFactory(controllerFactory);
        Scene homeScene = new Scene(homeLoader.load(), WIDTH, 500);
        themeManager.register(homeScene);
        viewController.addView("home", new SceneControllerPair(homeScene, homeLoader.getController()));

        // Sprint 1: User Booking View (User Story #1)
        FXMLLoader userBookingLoader = new FXMLLoader(getClass().getResource("user-booking-view.fxml"));
        userBookingLoader.setControllerFactory(controllerFactory);
        Scene userBookingScene = new Scene(userBookingLoader.load(), WIDTH, 550);
        themeManager.register(userBookingScene);
        viewController.addView("user-booking", new SceneControllerPair(userBookingScene, userBookingLoader.getController()));

        // Sprint 1: Clinician Availability View (User Story #5)
        FXMLLoader clinicianLoader = new FXMLLoader(getClass().getResource("clinician-availability-view.fxml"));
        clinicianLoader.setControllerFactory(controllerFactory);
        Scene clinicianScene = new Scene(clinicianLoader.load(), WIDTH, 650);
        themeManager.register(clinicianScene);
        viewController.addView("clinician-availability", new SceneControllerPair(clinicianScene, clinicianLoader.getController()));

        FXMLLoader calendarLoader = new FXMLLoader(getClass().getResource("calendar-view.fxml"));
        calendarLoader.setControllerFactory(controllerFactory);
        Scene calendarScene = new Scene(calendarLoader.load(), WIDTH, 750);
        themeManager.register(calendarScene);
        viewController.addView("calendar", new SceneControllerPair(calendarScene, calendarLoader.getController()));

        FXMLLoader preferencesLoader = new FXMLLoader(getClass().getResource("preferences-view.fxml"));
        preferencesLoader.setControllerFactory(controllerFactory);
        Scene preferencesScene = new Scene(preferencesLoader.load(), WIDTH, 900);
        themeManager.register(preferencesScene);
        viewController.addView("preferences", new SceneControllerPair(preferencesScene, preferencesLoader.getController()));

        FXMLLoader chatLoader = new FXMLLoader(getClass().getResource("chat-view.fxml"));
        chatLoader.setControllerFactory(controllerFactory);
        Scene chatScene = new Scene(chatLoader.load(), WIDTH, 500);
        themeManager.register(chatScene);
        viewController.addView("chat", new SceneControllerPair(chatScene, chatLoader.getController()));

        FXMLLoader appointmentNotesLoader = new FXMLLoader(getClass().getResource("appointment-notes-view.fxml"));
        appointmentNotesLoader.setControllerFactory(controllerFactory);
        Scene appointmentNotesScene = new Scene(appointmentNotesLoader.load(), 500, 600);
        themeManager.register(appointmentNotesScene);
        viewController.addView("appointment-notes", new SceneControllerPair(appointmentNotesScene, appointmentNotesLoader.getController()));

        FXMLLoader appointmentInfoLoader = new FXMLLoader(getClass().getResource("appointment-info-view.fxml"));
        appointmentInfoLoader.setControllerFactory(controllerFactory);
        Scene appointmentInfoScene = new Scene(appointmentInfoLoader.load(), WIDTH, 600);
        themeManager.register(appointmentInfoScene);
        viewController.addView("appointment-info", new SceneControllerPair(appointmentInfoScene, appointmentInfoLoader.getController()));

        // Apply the saved accessibility settings before the first Scene is shown
        themeManager.applyAll();

        FXMLLoader adminLoader = new FXMLLoader(getClass().getResource("admin-view.fxml"));
        adminLoader.setControllerFactory(controllerFactory);
        viewController.addView("admin", new SceneControllerPair(new Scene(adminLoader.load(), WIDTH, 500), adminLoader.getController()));

        // Send user to login page
        viewController.activateView("login");
    }
}
