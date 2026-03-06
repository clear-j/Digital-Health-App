package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.SceneControllerPair;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ViewController {
    private final HashMap<String, SceneControllerPair> views = new HashMap<>();
    private final Stage stage;
    private final APIController apiController;
    private List<String> prevScene = new ArrayList<>();
    private String currentScene;

    public ViewController(Stage stage, APIController apiController) {
        this.stage = stage;
        this.apiController = apiController;
    }

    public void addView(String name, SceneControllerPair view) {
        views.put(name, view);
    }

    public void back() {
        if (views.containsKey(prevScene.getLast()) && !prevScene.getLast().equals("login")) {
            activateView(prevScene.getLast());
            if (prevScene.size() > 2) {
                prevScene.subList(prevScene.size() - 2, prevScene.size()).clear();
            }
        }
    }

    public void activateView(String name) {
        if (!apiController.isAuthenticated() && !name.equals("login")) {
            name = "login";
        }

        prevScene.add(currentScene);
        currentScene = name;

        SceneControllerPair view = views.get(name);
        stage.setScene(view.getScene());
        view.getController().load();

        stage.show();
    }

    // Open second window with patient info
    // Currently non-functional
    public void openPatientView(String id) {
        Stage newStage = new Stage();

        SceneControllerPair view = views.get("patient-info");
        newStage.setScene(view.getScene());

    }
}
