package winterv2.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Message {
    String role;
    String content;

    public Message() {
    }

    public Message(String r, String c) {
        role = r;
        content = c;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getContent() {
        return content;
    }

    public String getRole() {
        return role;
    }

    public String toString(){
        return role + ":" + content;
    }
}
