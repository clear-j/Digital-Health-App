package ac.uk.southampton.sddp.group45.application.jsonobjects;

public class ChatMessage {
    private String content;
    private String from;
    private String to;

    public ChatMessage(String content, String from, String to) {
        this.content = content;
        this.from = from;
        this.to = to;
    }

    public ChatMessage() {}

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    @Override
    public String toString() {
        return "ChatMessage{" +
                "content='" + content + '\'' +
                ", from='" + from + '\'' +
                ", to='" + to + '\'' +
                '}';
    }
}