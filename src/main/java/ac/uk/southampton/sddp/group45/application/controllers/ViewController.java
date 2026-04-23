package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.SceneControllerPair;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import static ac.uk.southampton.sddp.group45.application.Utils.showAlert;

public class ViewController {
    private final HashMap<String, SceneControllerPair> views = new HashMap<>();
    private final Stage stage;
    private final APIController apiController;
    private final List<String> prevScene = new ArrayList<>();
    private String currentScene;
    private final Stage secondStage = new Stage();

    public ViewController(Stage stage, APIController apiController) {
        this.stage = stage;
        this.apiController = apiController;
        stage.setOnHidden(e -> {secondStage.close();});
    }

    public void addView(String name, SceneControllerPair view) {
        views.put(name, view);
    }

    public void back() {
        if (prevScene.isEmpty()) return;

        // Remove current from history, don't add to history again
        String target = prevScene.getLast();
        prevScene.removeLast();

        if (views.containsKey(target) && !target.equals("login")) {
            currentScene = target;
            SceneControllerPair view = views.get(target);
            stage.setScene(view.getScene());
            view.getController().load();
            stage.show();
        }
    }

    public void activateView(String name) {
        if (!apiController.isAuthenticated() && !name.equals("login")) {
           name = "login";
        }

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

    public void secondWindow(String name) {
        // Checks if the second window is already showing
        if (secondStage.isShowing()) {
            Optional<ButtonType> result = showAlert("Confirmation", "Appointment notes is already open, if you open a new page you will lose any unsaved notes.", Alert.AlertType.CONFIRMATION);

            if(result.isEmpty() || !result.get().equals(ButtonType.OK)) {
                return;
            }
        }

        SceneControllerPair view = views.get(name);
        secondStage.setScene(view.getScene());
        view.getController().load();

        secondStage.show();

    }

    public SceneControllerPair getView(String name) {
        return views.get(name);
    }
}
