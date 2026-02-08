package ac.uk.southampton.sddp.group45.application;

import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.HashMap;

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
        // TEMPORARY: Skip authentication for Sprint 1 frontend testing
        // TODO: Restore authentication check when backend is ready
        stage.setScene(views.get(name));
        stage.show();
        prevScene = name;

        /* PRODUCTION CODE (restore when backend is ready):
        if (name.equals("login") || name.equals("register")) {
            stage.setScene(views.get(name));
            stage.show();
            prevScene = name;
        } else if (apiController.isAuthenticated()) {
            stage.setScene(views.get(name));
            stage.show();
            prevScene = name;
        } else {
            stage.setScene(views.get("login"));
            stage.show();
            prevScene = null;
        }
        */
    }
}