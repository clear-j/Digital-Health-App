package ac.uk.southampton.sddp.group45.application;

import javafx.scene.control.TextField;

public class LoginModel extends Model {
    public TextField username;
    public TextField password;

    public LoginModel(ViewController viewController) {
        super(viewController);
    }

    public void login() {
        System.out.println(username.getText());
    }
}
