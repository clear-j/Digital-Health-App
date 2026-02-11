package ac.uk.southampton.sddp.group45.application;

import ac.uk.southampton.sddp.group45.application.controllers.Controller;
import javafx.scene.Scene;

public class SceneControllerPair {
    private Scene scene;
    private Controller controller;

    public SceneControllerPair(Scene scene, Controller controller) {
        this.scene = scene;
        this.controller = controller;
    }

    public Scene getScene() {
        return scene;
    }

    public void setScene(Scene scene) {
        this.scene = scene;
    }

    public Controller getController() {
        return controller;
    }

    public void setController(Controller controller) {
        this.controller = controller;
    }
}
