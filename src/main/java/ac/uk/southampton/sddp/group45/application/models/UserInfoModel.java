package ac.uk.southampton.sddp.group45.application.models;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class UserInfoModel {
    private final StringProperty nhsNumber = new SimpleStringProperty();
    private final IntegerProperty genderIdentity = new SimpleIntegerProperty();

    public String getNhsNumber() {
        return nhsNumber.get();
    }

    public StringProperty nhsNumberProperty() {
        return nhsNumber;
    }

    public void setNhsNumber(String nhsNumber) {
        nhsNumberProperty().set(nhsNumber);
    }

    public int getGenderIdentity() {
        return genderIdentity.get();
    }

    public IntegerProperty genderIdentityProperty() {
        return genderIdentity;
    }

    public void setGenderIdentity(Integer genderIdentity) {
        genderIdentityProperty().set(genderIdentity);
    }
}
