package ac.uk.southampton.sddp.group45.application;

import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Objects;

public class ViewController {
    private HashMap<String, Scene> views = new HashMap<>();
    private Stage stage;
    private APIController apiController;
    private String prevScene;

    public ViewController(Stage stage, APIController apiController) {
        this.stage = stage;
        this.apiController = apiController;
    }

    public void addView(String name, Scene scene) {
        views.put(name, scene);
    }

    public void back() {
        if (views.containsKey(prevScene)) {
            stage.setScene(views.get(prevScene));
        }
    }

    public void activateView(String name) {
        if (!name.equals("login") && apiController.isAuthenticated()) {
            stage.setScene(views.get(name));
            stage.show();

            prevScene = name;
        } else {
            stage.setScene(views.get("login"));
            stage.show();
            prevScene = null;
        }
    }
}
