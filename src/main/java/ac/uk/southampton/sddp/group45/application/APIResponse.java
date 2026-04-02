package ac.uk.southampton.sddp.group45.application;

import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class APIResponse<T> {
    private boolean successful;
    private T response;
    private String errorMessage;

    public APIResponse(boolean successful, T response) {
        this.successful = successful;
        this.response = response;
        this.errorMessage = null;
    }

    public APIResponse(boolean successful, String errorMessage) {
        this.successful = successful;
        this.response = null;
        this.errorMessage = errorMessage;
    }
}
