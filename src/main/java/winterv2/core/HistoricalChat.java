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

import static winterv2.api.Roles.*;

@Getter
public class HistoricalChat {
    final public ConversationHistory conversationHistory;
    final public HttpClient httpClient;
    final private ObjectMapper mapper;
    public Usage usage;
    private int unwrittenSystemCounter = 0;
    private final MemoryStore memoryStore;

    public HistoricalChat(String model, HttpClient httpClient) {
        conversationHistory = new ConversationHistory();
        conversationHistory.setModel(model);
        mapper = new ObjectMapper();
        memoryStore = new MemoryStore();
        this.httpClient = httpClient;
    }

    public void POST(String role, String content, String token, String url) throws Exception {
        final ChatCompletionRequest chatCompletionRequest = conversationHistory.addUserConversation(content);
        final String postBody = mapper.writeValueAsString(chatCompletionRequest);

        final HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .POST(HttpRequest.BodyPublishers.ofString(postBody))
                .header("Content-Type", "application/json")
                .header("Authorization", token)
                .build();

        final HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 400) {
            System.out.println("the call failed with error status code: " + response.statusCode());
            System.out.println("The error body: " + response.body());
            conversationHistory.removeLastConversation(Roles.USER);//Removing the last one since the call has failed.
            throw new RuntimeException("API call failed: ");
        }
        ChatCompletionResponse chatCompletionResponse = mapper.readValue(response.body(), ChatCompletionResponse.class);
        usage = chatCompletionResponse.getUsage();
        Message msg = chatCompletionResponse.getChoices().getFirst().getMessage();
        conversationHistory.addAssistantConversation(msg.getContent());

        persistConversations();

        System.out.println(msg);
    }

    public void addSystemMessage(String content) {
        conversationHistory.addSystemConversation(content);
        incrementUnwrittenSystemCounter();
    }

    private void incrementUnwrittenSystemCounter() {
        unwrittenSystemCounter += 1;
    }

    private void persistConversations() throws IOException {
        final String path = memoryStore.getFileName();
        final Map<String, List<MemoryEntry>> conversations = conversationHistory.getConversations();

        if (memoryStore.ifFileExists(path)) {
            memoryStore.createFile(path);
        }

        if (unwrittenSystemCounter > 0) {
            List<MemoryEntry> systemMsgs = conversations.get(SYSTEM);
            int size = systemMsgs.size() - 1;
            for (int i = 0; i < unwrittenSystemCounter; i++) {
                memoryStore.appendToFile(path, mapper.writeValueAsString(systemMsgs.get(size - i)));
            }
            unwrittenSystemCounter = 0;
        }

        final MemoryEntry assistantMsg = conversations.get(ASSISTANT).getLast();
        final MemoryEntry userMsg = conversations.get(USER).getLast();

        memoryStore.appendToFile(path, mapper.writeValueAsString(userMsg));
        memoryStore.appendToFile(path, mapper.writeValueAsString(assistantMsg));
    }

}
