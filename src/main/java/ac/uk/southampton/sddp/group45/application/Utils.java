package ac.uk.southampton.sddp.group45.application;

import javafx.scene.control.Alert;

public class Utils {
    // Show alert dialog
    public static void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
