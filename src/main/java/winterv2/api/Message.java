package winterv2.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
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

    public String toString(){
        return role + ":" + content;
    }
}
