package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.APIResponse;
import ac.uk.southampton.sddp.group45.application.jsonobjects.GenderIdentity;
import ac.uk.southampton.sddp.group45.application.jsonobjects.User;
import ac.uk.southampton.sddp.group45.application.models.UserModel;
import ac.uk.southampton.sddp.group45.application.services.AccessibilitySettings;
import ac.uk.southampton.sddp.group45.application.services.AccessibilitySettings.FontScale;
import ac.uk.southampton.sddp.group45.application.services.AccessibilitySettings.Spacing;
import ac.uk.southampton.sddp.group45.application.services.AccessibilitySettings.Theme;
import ac.uk.southampton.sddp.group45.application.services.ThemeManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;

import java.util.List;

import static ac.uk.southampton.sddp.group45.application.Utils.showAlert;

// PreferencesController - User Story #21, accessibility settings page.
public class PreferencesController extends Controller {

    @FXML
    private TextField nhsNumberBox;

    @FXML
    private ChoiceBox<GenderIdentity> genBox;

    @FXML
    private ChoiceBox<FontScale> fontScaleBox;

    @FXML
    private ChoiceBox<Spacing> spacingBox;

    @FXML
    private ChoiceBox<Theme> themeBox;

    @FXML
    private CheckBox dyslexiaCheck;

    @FXML
    private CheckBox enhancedFocusCheck;

    @FXML
    private CheckBox reduceMotionCheck;

    private final UserModel userModel;
    private final ThemeManager themeManager = ThemeManager.getInstance();
    private final AccessibilitySettings settings = AccessibilitySettings.getInstance();

    public PreferencesController(ViewController viewController, APIController apiController, UserModel userModel) {
        super(viewController, apiController);
        this.userModel = userModel;
    }

    @FXML
    private void initialize() {
        fontScaleBox.setItems(FXCollections.observableArrayList(FontScale.values()));
        spacingBox.setItems(FXCollections.observableArrayList(Spacing.values()));
        themeBox.setItems(FXCollections.observableArrayList(Theme.values()));

        // apply each change live so the user can see it straight away
        fontScaleBox.setOnAction(e -> {
            FontScale selected = fontScaleBox.getValue();
            if (selected != null) themeManager.setFontScale(selected);
        });
        spacingBox.setOnAction(e -> {
            Spacing selected = spacingBox.getValue();
            if (selected != null) themeManager.setSpacing(selected);
        });
        themeBox.setOnAction(e -> {
            Theme selected = themeBox.getValue();
            if (selected != null) themeManager.setTheme(selected);
        });
        dyslexiaCheck.setOnAction(e -> themeManager.setDyslexiaFont(dyslexiaCheck.isSelected()));
        enhancedFocusCheck.setOnAction(e -> themeManager.setEnhancedFocus(enhancedFocusCheck.isSelected()));
        reduceMotionCheck.setOnAction(e -> themeManager.setReduceMotion(reduceMotionCheck.isSelected()));
    }

    @FXML
    private void savePrefs() {
        APIResponse<User> updateUserInfoResponse = apiController.updateUserInfo(
                nhsNumberBox.getText(),
                genBox.getSelectionModel().getSelectedItem().getId()
        );

        if (updateUserInfoResponse.isSuccessful()) {
            showAlert("Success", "Successfullyu updated user info", Alert.AlertType.INFORMATION);
            viewController.activateView("home");
        } else {
            showAlert("Error", updateUserInfoResponse.getErrorMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void resetAccessibility() {
        themeManager.setFontScale(FontScale.MEDIUM);
        themeManager.setSpacing(Spacing.COMFORTABLE);
        themeManager.setTheme(Theme.LIGHT);
        themeManager.setDyslexiaFont(false);
        themeManager.setEnhancedFocus(false);
        themeManager.setReduceMotion(false);

        fontScaleBox.getSelectionModel().select(FontScale.MEDIUM);
        spacingBox.getSelectionModel().select(Spacing.COMFORTABLE);
        themeBox.getSelectionModel().select(Theme.LIGHT);
        dyslexiaCheck.setSelected(false);
        enhancedFocusCheck.setSelected(false);
        reduceMotionCheck.setSelected(false);
    }

    protected void load() {
        userModel.update();

        APIResponse<List<GenderIdentity>> genderIdentities = apiController.getGenderIdentities();
        if (!genderIdentities.isSuccessful()) {
            viewController.activateView("home");
            return;
        }

        genBox.setItems(FXCollections.observableList(genderIdentities.getResponse()));
        nhsNumberBox.setText(userModel.getUserInfoModel().getNhsNumber());
        genBox.getSelectionModel().select(userModel.getUserInfoModel().getGenderIdentity());

        fontScaleBox.getSelectionModel().select(settings.getFontScale());
        spacingBox.getSelectionModel().select(settings.getSpacing());
        themeBox.getSelectionModel().select(settings.getTheme());
        dyslexiaCheck.setSelected(settings.isDyslexiaFont());
        enhancedFocusCheck.setSelected(settings.isEnhancedFocus());
        reduceMotionCheck.setSelected(settings.isReduceMotion());
    }

    // nothing to clean up when leaving this page
    protected void unload() {}
}
