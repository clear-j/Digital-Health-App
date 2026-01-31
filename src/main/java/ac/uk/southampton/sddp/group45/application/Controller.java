package ac.uk.southampton.sddp.group45.application;

import javafx.scene.Scene;

public abstract class Controller {
    protected ViewController viewController;
    protected APIController apiController;

    public Controller(ViewController viewController, APIController apiController) {
        this.viewController = viewController;
        this.apiController = apiController;
    }
}
