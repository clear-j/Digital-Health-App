package ac.uk.southampton.sddp.group45.application.controllers;

import javafx.fxml.FXML;
import java.security.NoSuchAlgorithmException;

public class LoginController extends Controller {
    public LoginController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
    }

    @Override
    protected void load() {}

    @Override
    protected void unload() {}

    @FXML
    private void login() {
        // 临时注释掉原本的 API 请求
        /*
        apiController.authenticate().thenRun(() -> {
            if (apiController.getUser().getResponse().getUserInfo() == null) {
                viewController.activateView("register");
            } else {
                viewController.activateView("home");
            }
        });
        */

        // 直接暴力跳转到主页
        viewController.activateView("home");
    }
}