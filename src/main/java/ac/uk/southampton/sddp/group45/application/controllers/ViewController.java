package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.SceneControllerPair;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ViewController {
    private final HashMap<String, SceneControllerPair> views = new HashMap<>();
    private final Stage stage;
    private final APIController apiController;
    private final List<String> prevScene = new ArrayList<>();
    private String currentScene;

    public ViewController(Stage stage, APIController apiController) {
        this.stage = stage;
        this.apiController = apiController;
    }

    public void addView(String name, SceneControllerPair view) {
        views.put(name, view);
    }

    public void back() {
        if (prevScene.isEmpty()) return;

        // Remove current from history, don't add to history again
        String target = prevScene.get(prevScene.size() - 1);
        prevScene.remove(prevScene.size() - 1);

        if (views.containsKey(target) && !target.equals("login")) {
            currentScene = target;
            SceneControllerPair view = views.get(target);
            stage.setScene(view.getScene());
            view.getController().load();
            stage.show();
        }
    }

    public void activateView(String name) {
//        if (!apiController.isAuthenticated() && !name.equals("login")) {
//            name = "login";
//        }

        if (currentScene != null) {
            views.get(currentScene).getController().unload();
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
