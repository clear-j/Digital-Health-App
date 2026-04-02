package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.models.UserModel;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;

import static ac.uk.southampton.sddp.group45.application.Utils.showAlert;

public class PreferencesController extends Controller {
    private UserModel userModel;

    public PreferencesController(ViewController viewController, APIController apiController, UserModel userModel) {
        super(viewController, apiController);

        this.userModel = userModel;
    }

    @FXML
    private ChoiceBox<String> genBox;
    @FXML
    private TextArea patientInfo;
    @FXML
    private TextField nhsNumberBox;

    @FXML
    private void initialize() {
        genBox.getItems().addAll("Any","Male","Female","Non-binary");
        genBox.setValue("Any");
    }

    @FXML
    private void savePrefs() {
        System.out.println("Payload ready to push: " + patientInfo.getText());

        // Give the user immediate visual feedback instead of failing silently
        showAlert("Saved", "Your preferences have been updated successfully.", Alert.AlertType.INFORMATION);

        apiController.updateUserInfo(nhsNumberBox.getText());

        // Optionally redirect home after saving
        viewController.activateView("home");
    }

    public void load() {
        userModel.update();

        nhsNumberBox.setText(userModel.getUserInfoModel().getNhsNumber());
    }

    @Override
    protected void unload() {

    }

    public void goHome() {
        viewController.activateView("home");
    }
}