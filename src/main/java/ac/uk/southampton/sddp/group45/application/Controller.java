package ac.uk.southampton.sddp.group45.application;

import javafx.scene.Scene;

public abstract class Controller {
    protected ViewController viewController;

    public Controller(ViewController viewController) {
        this.viewController = viewController;
    }
}
