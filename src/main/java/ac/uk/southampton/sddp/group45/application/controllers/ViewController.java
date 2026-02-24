package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.SceneControllerPair;
import javafx.stage.Stage;

import java.util.HashMap;

public class ViewController {
    private final HashMap<String, SceneControllerPair> views = new HashMap<>();
    private final Stage stage;
    private final APIController apiController;
    private String prevScene;

    public ViewController(Stage stage, APIController apiController) {
        this.stage = stage;
        this.apiController = apiController;
    }

    public void addView(String name, SceneControllerPair view) {
        views.put(name, view);
    }

    public void back() {
        if (views.containsKey(prevScene)) {
            stage.setScene(views.get(prevScene).getScene());
        }
    }

    public void activateView(String name) {
        if (!name.equals("login") && !name.equals("register")) {
            String token = apiController.getToken();
            if (token == null || token.isEmpty()) {
                System.out.println("[AUTH] No token, redirecting to login");
                name = "login";
            }
        }

        SceneControllerPair view = views.get(name);
        if (view != null) {
            stage.setScene(view.getScene());
            view.getController().load();
            stage.show();
            prevScene = name;
        } else {
            System.err.println("[ERROR] View not found: " + name);
        }
    }
}