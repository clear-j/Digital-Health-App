package ac.uk.southampton.sddp.group45.application.models;

import ac.uk.southampton.sddp.group45.application.controllers.APIController;
import ac.uk.southampton.sddp.group45.application.jsonobjects.User;
import ac.uk.southampton.sddp.group45.application.jsonobjects.UserInfo;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserModel extends Model {
    private final StringProperty id = new SimpleStringProperty();
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty email = new SimpleStringProperty();
    private final IntegerProperty type = new SimpleIntegerProperty();
    private final StringProperty nhsNumber = new SimpleStringProperty();
    private UserInfoModel userInfoModel = new UserInfoModel();

    public UserModel(APIController apiController) {
        super(apiController);
    }

    public String getId() {
        return id.get();
    }

    public StringProperty idProperty() {
        return id;
    }

    public void setId(String id) {
        this.id.set(id);
    }

    public String getName() {
        return name.get();
    }

    public StringProperty nameProperty() {
        return name;
    }

    public void setName(String name) {
        this.name.set(name);
    }

    public String getEmail() {
        return email.get();
    }

    public StringProperty emailProperty() {
        return email;
    }

    public void setEmail(String email) {
        this.email.set(email);
    }

    public int getType() {
        return type.get();
    }

    public IntegerProperty typeProperty() {
        return type;
    }

    public void setType(int type) {
        this.type.set(type);
    }

    public String getNhsNumber() {
        return nhsNumber.get();
    }

    public StringProperty nhsNumberProperty() {
        return nhsNumber;
    }

    public void setNhsNumber(String nhsNumber) {
        this.nhsNumber.set(nhsNumber);
    }

    public void update() {
        User user = apiController.getUser().getResponse();

        id.set(user.getId());
        name.set(user.getName());
        email.set(user.getEmail());
        type.set(user.getType());
        System.out.println(user.getUserInfo());
        userInfoModel.setNhsNumber(user.getUserInfo().getNhsNumber());
        userInfoModel.setGenderIdentity(user.getUserInfo().getGenderIdentity());
    }
}
