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

        FXMLLoader loginLoader = new FXMLLoader(LoginController.class.getResource("login-view.fxml"));
        Scene loginScene =  new Scene(loginLoader.load(), 320, 240);
        viewController.addView("login", loginScene);

        viewController.activateView("login");
    }
}
