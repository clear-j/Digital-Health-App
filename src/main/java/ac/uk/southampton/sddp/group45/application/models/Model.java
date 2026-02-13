package ac.uk.southampton.sddp.group45.application.models;

import ac.uk.southampton.sddp.group45.application.controllers.APIController;

public class Model {
    protected APIController apiController;

    public Model(APIController apiController) {
        this.apiController = apiController;
    }
}
