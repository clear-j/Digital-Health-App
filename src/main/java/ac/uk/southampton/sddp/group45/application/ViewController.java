package ac.uk.southampton.sddp.group45.application;

import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.HashMap;

public class ViewController {
    private HashMap<String, Scene> views = new HashMap<>();
    private Stage stage;
    private String prevScene;

    public ViewController(Stage stage) {
        this.stage = stage;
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
        stage.setScene(views.get(name));
        stage.show();

        prevScene = name;
    }
}
