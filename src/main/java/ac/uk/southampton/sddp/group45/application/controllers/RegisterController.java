package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.APIResponse;
import ac.uk.southampton.sddp.group45.application.jsonobjects.GenderIdentity;
import ac.uk.southampton.sddp.group45.application.jsonobjects.UserInfo;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

import java.io.IOException;

import static ac.uk.southampton.sddp.group45.application.Utils.showAlert;

public class RegisterController extends Controller {
    @FXML
    private TextField nhsNumber;

    @FXML
    private ComboBox<GenderIdentity> genderSelection;

    public RegisterController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
    }

    @FXML
    private void register() {
        GenderIdentity selectedGender = genderSelection.getSelectionModel().getSelectedItem();

        if (selectedGender == null) {
            showAlert("Selection Error", "Please select a gender identity", Alert.AlertType.INFORMATION);
            return;
        }

        APIResponse<UserInfo> response = apiController.updateUserInfo(nhsNumber.getText(), selectedGender.getId());

        if (response.isSuccessful()) {
            genderSelection.getSelectionModel().clearSelection();
            nhsNumber.clear();
            viewController.activateView("home");
        } else {
            showAlert("Error", response.getErrorMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void initialize() {}

    @Override
    protected void load() {
        genderSelection.setItems(FXCollections.observableList(apiController.getGenderIdentities().getResponse()));
    }

    @Override
    protected void unload() {}
}
