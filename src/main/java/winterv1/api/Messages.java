package winterv1.api;

import java.util.ArrayList;
import java.util.List;

public class Messages {

    private String model;
    private List<Message> messages;

    public Messages() {
        messages = new ArrayList<>();
    }

    private Messages(String m, String role, String content) {
        model = m;
        Message msg = new Message();
        msg.setRole(role);
        msg.setContent(content);
        messages = new ArrayList<>();
        messages.add(msg);
    }

    public void setModel(String m) {
        model = m;
    }

    public void setMessages(String role, String content){
        if(messages == null) {
            messages = new ArrayList<>();
        }
        updateMessages(role, content);
    }

    public void updateMessages(String role, String content) {
        Message msg = new Message();
        msg.setRole(role);
        msg.setContent(content);
        messages.add(msg);
    }

    public void updateMessages(Message message) {
        messages.add(message);
    }

    public String getModel() {
        return model;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public void clearMessages() {
        messages.clear();
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
         sb.append("Model:").append(model).append("\n");
         sb.append("Messages:").append(messages);

         return sb.toString();
    }
}

