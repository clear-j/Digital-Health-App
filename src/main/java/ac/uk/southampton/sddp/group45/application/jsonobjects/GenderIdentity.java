package ac.uk.southampton.sddp.group45.application.jsonobjects;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class GenderIdentity {
    private Integer id;

    private String name;

    public String toString() {
        return name;
    }
}
