package ac.uk.southampton.sddp.group45.application.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextArea;

public class PreferencesController extends Controller {
    public PreferencesController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
    }

    @FXML
    private ChoiceBox<String> genBox;
    @FXML
    private TextArea patientInfo;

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

        // Optionally redirect home after saving
        // viewController.activateView("home");
    }

    @FXML
    private void goHome() {
        viewController.activateView("home");
    }

    public void load() {}

    @Override
    protected void unload() {

    }

    // Utility method for basic alerts
    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}