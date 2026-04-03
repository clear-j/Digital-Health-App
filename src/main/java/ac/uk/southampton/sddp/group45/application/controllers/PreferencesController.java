package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.APIResponse;
import ac.uk.southampton.sddp.group45.application.jsonobjects.GenderIdentity;
import ac.uk.southampton.sddp.group45.application.models.UserModel;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;

import java.util.List;

import static ac.uk.southampton.sddp.group45.application.Utils.showAlert;

public class PreferencesController extends Controller {
    private UserModel userModel;

    public PreferencesController(ViewController viewController, APIController apiController, UserModel userModel) {
        super(viewController, apiController);

        this.userModel = userModel;
    }

    @FXML
    private ChoiceBox<GenderIdentity> genBox;
    @FXML
    private TextField nhsNumberBox;

    @FXML
    private void initialize() {
    }

    @FXML
    private void savePrefs() {
        // Give the user immediate visual feedback instead of failing silently
        showAlert("Saved", "Your preferences have been updated successfully.", Alert.AlertType.INFORMATION);

        apiController.updateUserInfo(nhsNumberBox.getText(), genBox.getSelectionModel().getSelectedItem().getId());

        // Optionally redirect home after saving
        viewController.activateView("home");
    }

    public void load() {
        userModel.update();

        APIResponse<List<GenderIdentity>> genderIdentities = apiController.getGenderIdentities();

        if (!genderIdentities.isSuccessful()) {
            viewController.activateView("home");
            return;
        }

        genBox.setItems(FXCollections.observableList(genderIdentities.getResponse()));

        nhsNumberBox.setText(userModel.getUserInfoModel().getNhsNumber());
        genBox.getSelectionModel().select(userModel.getUserInfoModel().getGenderIdentity());
    }

    @Override
    protected void unload() {

    }

    public void goHome() {
        viewController.activateView("home");
    }
}