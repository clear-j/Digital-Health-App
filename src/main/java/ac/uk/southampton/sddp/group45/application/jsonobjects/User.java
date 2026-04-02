package ac.uk.southampton.sddp.group45.application.jsonobjects;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private String id;
    private String name;
    private String email;
    private Integer type;
    private boolean registered;
    private UserInfo userInfo;
}
