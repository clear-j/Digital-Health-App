package ac.uk.southampton.sddp.group45.application.jsonobjects;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInfo {
    private Integer id;
    private String nhsNumber;
    private Integer genderIdentity;
}
