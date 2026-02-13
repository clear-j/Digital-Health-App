package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.SceneControllerPair;
import javafx.stage.Stage;

import java.util.HashMap;

public class ViewController {
    private final HashMap<String, SceneControllerPair> views = new HashMap<>();
    private final Stage stage;
    private final APIController apiController;
    private String prevScene;
    private String currentScene;

    public ViewController(Stage stage, APIController apiController) {
        this.stage = stage;
        this.apiController = apiController;
    }

    public void addView(String name, SceneControllerPair view) {
        views.put(name, view);
    }

    public void back() {
        if (views.containsKey(prevScene)) {
            activateView(prevScene);
        }
    }

    public void activateView(String name) {
        if (!apiController.isAuthenticated() && !name.equals("login")) {
            name = "login";
        }

        prevScene = currentScene;
        currentScene = name;

        SceneControllerPair view = views.get(name);
        stage.setScene(view.getScene());
        view.getController().load();

        stage.show();
    }
}
