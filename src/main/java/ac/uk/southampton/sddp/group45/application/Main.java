package ac.uk.southampton.sddp.group45.application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        ViewController viewController = new ViewController(stage);
        UserModel userModel = new UserModel();

        FXMLLoader loginLoader = new FXMLLoader(getClass().getResource("login-view.fxml"));
        loginLoader.setControllerFactory(_ -> new LoginController(viewController));
        Scene loginScene =  new Scene(loginLoader.load(), 320, 240);
        viewController.addView("login", loginScene);

        FXMLLoader registerLoader = new FXMLLoader(getClass().getResource("register-view.fxml"));
        registerLoader.setControllerFactory(_ -> new RegisterController(viewController));
        Scene registerScene =  new Scene(registerLoader.load(), 320, 240);
        viewController.addView("register", registerScene);

        FXMLLoader homeLoader = new FXMLLoader(getClass().getResource("home-view.fxml"));
        homeLoader.setControllerFactory(_ -> new HomeController(viewController));
        Scene homeScene =  new Scene(homeLoader.load(), 320, 240);
        viewController.addView("home", homeScene);

        viewController.activateView("login");
    }
}
