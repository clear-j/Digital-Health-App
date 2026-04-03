package ac.uk.southampton.sddp.group45.application;

import ac.uk.southampton.sddp.group45.application.controllers.Controller;
import javafx.scene.Scene;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SceneControllerPair {
    private Scene scene;
    private Controller controller;
}
