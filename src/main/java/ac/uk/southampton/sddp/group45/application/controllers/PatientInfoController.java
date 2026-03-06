package ac.uk.southampton.sddp.group45.application.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;

public class PatientInfoController extends Controller {
    public PatientInfoController(ViewController viewController, APIController apiController) {
        super(viewController, apiController);
    }

    private String patientId;

    @FXML
    private Label patientName;
    @FXML
    private Label patientGender;
    @FXML
    private Label nhsNum;
    @FXML
    private TextArea patientNotes;

    @Override
    public void load() {}

    @Override
    protected void unload() {

    }

    public void setPatientId(String id) {
        patientId = id;
    }

    @FXML
    private void initialize() {}

    @FXML
    private void save() {}

}