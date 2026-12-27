package winterv2.api;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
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

    public void setMessages(String role, String content) {
        if (messages == null) {
            messages = new ArrayList<>();
        }
        addMessage(role, content);
    }

    public void addMessage(String role, String content) {
        Message msg = new Message();
        if (!role.equalsIgnoreCase("system")) {
            //hardcoded 2 turns
            int totalLen = messages.size();
            int i = 0;
            for (; i < totalLen; i++) {
                if (messages.get(i).role.equalsIgnoreCase("user")) {
                    break;
                }
            }

            int extraLen = (totalLen - i - 1) - 4;
            if (extraLen > 0) {
                for (int j = 0; j < extraLen; j++) {
                    messages.remove(i++);
                }
            }
        }

        msg.setRole(role);
        msg.setContent(content);
        messages.add(msg);

    }

    public void addSystemMessage(String content) {
        messages.addFirst(new Message("system", content));
    }

    public void addAssistantMessage(String content) {
        messages.add(new Message("assistant", content));
    }

    public void clearMessages() {
        messages.clear();
    }

    public String toString() {

        return "Model:" + model + "\n" +
                "Messages:" + messages;
    }
}

