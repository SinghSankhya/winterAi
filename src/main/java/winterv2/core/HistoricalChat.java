package winterv2.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import winterv2.api.ChatCompletionResponse;
import winterv2.api.Message;
import winterv2.api.Messages;
import winterv2.api.Usage;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.List;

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
            throw new RuntimeException("API call failed: ");
        }
        ChatCompletionResponse chatCompletionResponse = mapper.readValue(response.body(), ChatCompletionResponse.class);
        usage = chatCompletionResponse.getUsage();
        Message msg = chatCompletionResponse.getChoices().getFirst().getMessage();
        messages.addAssistantMessage(msg.getContent());

        persistConversation();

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

    private void persistConversation() throws IOException {
        final String path = memoryStore.getFileName();
        final List<Message> msgList = messages.getMessages();

        if (unwrittenSystemCounter > 0) {
            for (int i = 0; i < unwrittenSystemCounter; i++) {
                if (!memoryStore.ifFileExists(path)) {
                    memoryStore.createFile(path);
                }

                memoryStore.appendToFile(path, msgList.get(i).toString());
            }
            unwrittenSystemCounter = 0;
        }

        String assistantMsg = msgList.getLast().toString();
        String userMsg = msgList.get(msgList.size() - 2).toString();

        if (!memoryStore.ifFileExists(path)) {
            memoryStore.createFile(path);
        }

        memoryStore.appendToFile(path, userMsg);
        memoryStore.appendToFile(path, assistantMsg);
    }
}
