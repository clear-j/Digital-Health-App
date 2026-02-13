package ac.uk.southampton.sddp.group45.application.controllers;

import javafx.fxml.FXML;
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
        System.out.println(patientInfo.getText());
    }

    @FXML
    private void goHome() {
        viewController.activateView("home");
    }

    public void load() {}
}
