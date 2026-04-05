package ac.uk.southampton.sddp.group45.application.jsonobjects;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatMessage {
    private String content;
    private String from;
    private String to;
}