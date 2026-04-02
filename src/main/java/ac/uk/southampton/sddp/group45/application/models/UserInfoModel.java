package ac.uk.southampton.sddp.group45.application.models;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class UserInfoModel {
    private final StringProperty nhsNumber = new SimpleStringProperty();

    public String getNhsNumber() {
        return nhsNumber.get();
    }

    public StringProperty nhsNumberProperty() {
        return nhsNumber;
    }

    public void setNhsNumber(String nhsNumber) {
        nhsNumberProperty().set(nhsNumber);
    }
}
