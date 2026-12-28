package winterv2.api;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static winterv2.api.Roles.*;

@Getter
@Setter
public class ConversationHistory {

    private String model;
    private Map<String, List<MemoryEntry>> conversations;
    int inMemoryTurns;
    private long sequenceId = 0;

    public ConversationHistory() {
        conversations = new HashMap<>();
        inMemoryTurns = 2;
    }

    public ConversationHistory(int inMemoryTurns) {
        conversations = new HashMap<>();
        this.inMemoryTurns = inMemoryTurns;
    }

    public void removeLastConversation(String role) {
        conversations.get(role).removeLast();
    }

    public ChatCompletionRequest addUserConversation(String content) {

        if (conversations.get(USER) != null) {
            List<MemoryEntry> memoryEntries = conversations.get(USER);
            if (memoryEntries.size() > inMemoryTurns) {
                cleanupConversation();
            }
        }

        addConversation(USER, content);
        return buildChatCompletionRequest();

    }

    public void addSystemConversation(String content) {
        addConversation(SYSTEM, content);
    }

    public void addAssistantConversation(String content) {
        addConversation(ASSISTANT, content);
    }

    public void clearConversations() {
        conversations.clear();
    }

    private void addConversation(String role, String content) {
        if (conversations == null) {
            conversations = new HashMap<>();
        }

        final MemoryEntry memoryEntry = createMemoryEntry(role, content);
        List<MemoryEntry> memoryEntries;
        if (conversations.get(role) != null) {
            memoryEntries = conversations.get(role);
        } else {
            memoryEntries = new ArrayList<>();
        }
        memoryEntries.add(memoryEntry);
        conversations.put(role, memoryEntries);
    }

    private MemoryEntry createMemoryEntry(String role, String content) {

        MemoryEntry memoryEntry = new MemoryEntry();
        memoryEntry.setMessage(new Message(role, content));
        memoryEntry.setSequenceId(sequenceId++);
        memoryEntry.setTimestamp(Instant.now());

        return memoryEntry;
    }

    private void cleanupConversation() {
        List<MemoryEntry> userMemoryEntries = conversations.get(USER);
        List<MemoryEntry> assistantMemoryEntries = conversations.get(ASSISTANT);

        if (userMemoryEntries.size() > inMemoryTurns) {
            while (userMemoryEntries.size() > inMemoryTurns) {
                userMemoryEntries.removeFirst();
                assistantMemoryEntries.removeFirst();
            }
        }
    }

    private ChatCompletionRequest buildChatCompletionRequest() {

        ChatCompletionRequest chatCompletionRequest = new ChatCompletionRequest();
        chatCompletionRequest.setModel(model);
        final List<Message> msgs = new ArrayList<>();
        conversations.get(SYSTEM).forEach(m -> msgs.add(m.getMessage()));
        int assistantSize = conversations.get(ASSISTANT).size();
        List<MemoryEntry> assistantMsgs = conversations.get(ASSISTANT);
        List<MemoryEntry> userMsgs = conversations.get(USER);

        for (int i = 0; i < assistantSize; i++) {
            msgs.add(userMsgs.get(i).getMessage());
            msgs.add(assistantMsgs.get(i).getMessage());
        }

        msgs.add(userMsgs.getLast().getMessage());
        chatCompletionRequest.setMessages(msgs);
        return chatCompletionRequest;
    }

    public String toString() {

        return "Model:" + model + "\n" +
                "Conversations:" + conversations;
    }
}

