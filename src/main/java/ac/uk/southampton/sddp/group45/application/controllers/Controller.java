package ac.uk.southampton.sddp.group45.application.controllers;

public abstract class Controller {
    protected ViewController viewController;
    protected APIController apiController;

    public Controller(ViewController viewController, APIController apiController) {
        this.viewController = viewController;
        this.apiController = apiController;
    }

    protected abstract void load();

    protected abstract void unload();
}
