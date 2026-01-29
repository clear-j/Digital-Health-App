module ac.uk.southampton.sddp.group45.application {
    requires javafx.controls;
    requires javafx.fxml;


    opens ac.uk.southampton.sddp.group45.application to javafx.fxml;
    exports ac.uk.southampton.sddp.group45.application;
}