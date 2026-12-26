package winterv1.caller;

import winterv1.api.ChatCompletionResponse;
import winterv1.api.Message;
import winterv1.api.Messages;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class HistoricalChat {
    final Messages messages;
    final HttpClient httpClient;
    final ObjectMapper mapper;

    HistoricalChat(String model, HttpClient httpClient) {
        messages = new Messages();
        messages.setModel(model);
        mapper = new ObjectMapper();
        this.httpClient = httpClient;
    }

    void POST(String role, String content, String token, String url) throws Exception {
        HttpResponse<String> response;
        messages.updateMessages(role, content);
        String postBody = mapper.writeValueAsString(messages);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .POST(HttpRequest.BodyPublishers.ofString(postBody))
                .header("Content-Type", "application/json")
                .header("Authorization", token)
                .build();

        response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if(response.statusCode() < 200 || response.statusCode() >= 400) {
            System.out.println("the call failed with error status code: " + response.statusCode());
            System.out.println("The error body: "+ response.body());
            throw new RuntimeException("API call failed: ");
        }
        ChatCompletionResponse chatCompletionResponse = mapper.readValue(response.body(), ChatCompletionResponse.class);
        Message msg = chatCompletionResponse.getChoices().getFirst().getMessage();
        messages.updateMessages(msg);

        System.out.println(messages.getMessages().getLast());
    }
}
