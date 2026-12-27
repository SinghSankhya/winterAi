package winterv2.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import winterv2.api.ChatCompletionResponse;
import winterv2.api.Message;
import winterv2.api.Messages;
import winterv2.api.Usage;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class HistoricalChat {
    final public Messages messages;
    final public HttpClient httpClient;
    final ObjectMapper mapper;
    public Usage usage;

    public HistoricalChat(String model, HttpClient httpClient) {
        messages = new Messages();
        messages.setModel(model);
        mapper = new ObjectMapper();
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

        System.out.println(messages.getMessages().getLast());
    }

    public void addSystemMessage(String content) {
        messages.addMessage("system", content);
    }
}
