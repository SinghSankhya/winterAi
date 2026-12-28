package winterv2.api;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
public class Messages {

    private String model;
    private Map<String, List<MemoryEntry>> conversations;
    private List<Message> messages;
    int inMemoryTurns;

    public Messages() {
        messages = new ArrayList<>();
        conversations = new HashMap<>();
        inMemoryTurns = 2;
    }

    private void addConversation(String role, String content) {
        if (conversations == null) {
            conversations = new HashMap<>();
        }

        MemoryEntry memoryEntry = createMemoryEntry(role, content);
        if (conversations.get(role) != null) {
            List<MemoryEntry> memoryEntries = conversations.get(role);
            if (memoryEntries.size() > inMemoryTurns) {
                cleanupConversation();
            }

            memoryEntries.add(memoryEntry);
            conversations.put(role, memoryEntries);
        } else {
            List<MemoryEntry> memoryEntries = new ArrayList<>();
            memoryEntries.add(memoryEntry);
            conversations.put(role, memoryEntries);
        }
    }

    public void removeLastConversation(String role) {
        conversations.get(role).removeLast();
    }

    public void addSystemConversation(String content) {
        addConversation("system", content);
    }

    public void addAssistantConversation(String content) {
        addConversation("assistant", content);
    }

    public void setMessages(String role, String content) {
        if (messages == null) {
            messages = new ArrayList<>();
        }
        addMessage(role, content);
    }

    public void clearConversations() {
        conversations.clear();
    }

    private MemoryEntry createMemoryEntry(String role, String content) {
        List<MemoryEntry> memoryEntries = conversations.get(role);
        MemoryEntry memoryEntry = new MemoryEntry();
        long seqIdToBeSet = 1;
        if (memoryEntries != null && !memoryEntries.isEmpty()) {
            MemoryEntry last = memoryEntries.getLast();
            seqIdToBeSet += last.getSequenceId();

        }

        memoryEntry.setMessage(new Message(role, content));
        memoryEntry.setSequenceId(seqIdToBeSet);
        memoryEntry.setTimestamp(Instant.now());

        return memoryEntry;
    }

    private void cleanupConversation() {
        List<MemoryEntry> userMemoryEntries = conversations.get("user");
        List<MemoryEntry> assistantMemoryEntries = conversations.get("assistant");

        if (userMemoryEntries.size() > inMemoryTurns) {
            while (userMemoryEntries.size() > inMemoryTurns) {
                userMemoryEntries.removeFirst();
                assistantMemoryEntries.removeFirst();
            }
        }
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

            int extraLen = (totalLen - i) - 4;
            if (extraLen > 0) {
                for (int j = 0; j < extraLen; j++) {
                    messages.remove(i);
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

