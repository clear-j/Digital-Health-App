package ac.uk.southampton.sddp.group45.application.controllers;

import javafx.fxml.FXML;

import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookieStore;

public class MenuController extends Controller {
    public MenuController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
    }

    @FXML
    private void logout() {
        apiController.setToken(null);

        CookieHandler cookieHandler = CookieHandler.getDefault();
        if (cookieHandler instanceof CookieManager) {
            CookieStore cookieStore = ((CookieManager) cookieHandler).getCookieStore();
            cookieStore.removeAll();
        }

        viewController.activateView("login");
    }

    @FXML
    private void goBack() {
        viewController.back();
    }

    @Override
    public void load() {}

    @Override
    protected void unload() {}
}
