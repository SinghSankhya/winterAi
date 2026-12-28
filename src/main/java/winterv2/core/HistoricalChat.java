package winterv2.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import winterv2.api.*;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

@Getter
public class HistoricalChat {
    final public Messages messages;
    final public HttpClient httpClient;
    final private ObjectMapper mapper;
    public Usage usage;
    private int unwrittenSystemCounter = 0;
    private final MemoryStore memoryStore;

    public HistoricalChat(String model, HttpClient httpClient) {
        messages = new Messages();
        messages.setModel(model);
        mapper = new ObjectMapper();
        memoryStore = new MemoryStore();
        this.httpClient = httpClient;
    }

    public void POST(String role, String content, String token, String url) throws Exception {
        HttpResponse<String> response;
        messages.addMessage(role, content);
        messages.addMessage("user", content);
        String postBody = mapper.writeValueAsString(messages);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .POST(HttpRequest.BodyPublishers.ofString(postBody))
                .header("Content-Type", "application/json")
                .header("Authorization", token)
                .build();

        response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 400) {
            System.out.println("the call failed with error status code: " + response.statusCode());
            System.out.println("The error body: " + response.body());
            messages.getMessages().removeLast();//Removing the last one since the call has failed.
            messages.removeLastConversation("user");
            throw new RuntimeException("API call failed: ");
        }
        ChatCompletionResponse chatCompletionResponse = mapper.readValue(response.body(), ChatCompletionResponse.class);
        usage = chatCompletionResponse.getUsage();
        Message msg = chatCompletionResponse.getChoices().getFirst().getMessage();
        messages.addAssistantMessage(msg.getContent());
        messages.addAssistantConversation(msg.getContent());

        persistMessages();
        persistConversations();

        System.out.println(messages.getMessages().getLast());
    }

    public void addSystemMessage(String content) {
        messages.addSystemMessage(content);
        incrementUnwrittenSystemCounter();
    }

    public void incrementUnwrittenSystemCounter() {
        unwrittenSystemCounter += 1;
    }

    public void decrementUnwrittenSystemCounter() {
        unwrittenSystemCounter -= 1;
    }

    private void persistConversations() throws IOException {
        final String path = memoryStore.getFileName();
        final Map<String, List<MemoryEntry>> conversations = messages.getConversations();

        if (memoryStore.ifFileExists(path)) {
            memoryStore.createFile(path);
        }

        if (unwrittenSystemCounter > 0) {
            List<MemoryEntry> systemMsgs = conversations.get("system");
            int size = systemMsgs.size() - 1;
            for (int i = 0; i < unwrittenSystemCounter; i++) {
                memoryStore.appendToFile(path, mapper.writeValueAsString(systemMsgs.get(size - i)));
            }
            unwrittenSystemCounter = 0;
        }

        final MemoryEntry assistantMsg = conversations.get("assistant").getLast();
        final MemoryEntry userMsg = conversations.get("user").getLast();

        memoryStore.appendToFile(path, mapper.writeValueAsString(userMsg));
        memoryStore.appendToFile(path, mapper.writeValueAsString(assistantMsg));
    }

    private void persistMessages() throws IOException {
        final String path = memoryStore.getFileName();
        final List<Message> msgList = messages.getMessages();

        if (unwrittenSystemCounter > 0) {
            for (int i = 0; i < unwrittenSystemCounter; i++) {
                if (memoryStore.ifFileExists(path)) {
                    memoryStore.createFile(path);
                }

                memoryStore.appendToFile(path, mapper.writeValueAsString(msgList.get(i)));
            }
            unwrittenSystemCounter = 0;
        }

        final Message assistantMsg = msgList.getLast();
        final Message userMsg = msgList.get(msgList.size() - 2);

        if (memoryStore.ifFileExists(path)) {
            memoryStore.createFile(path);
        }

        memoryStore.appendToFile(path, mapper.writeValueAsString(userMsg));
        memoryStore.appendToFile(path, mapper.writeValueAsString(assistantMsg));
    }
}
