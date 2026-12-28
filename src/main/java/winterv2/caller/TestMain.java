package winterv2.caller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import winterv2.api.*;
import winterv2.core.*;

import java.net.http.HttpClient;
import java.util.List;
import java.util.Properties;

import static winterv2.api.Roles.*;

public class TestMain {

    public static void main(String[] args) throws Exception {

        testConversationHistory();
        testSystemMessages();
        testSerialization();
        testClearHistory();
        testCustomWindowSize();

        // Uncomment to test actual API calls.
         testApiIntegration();

        System.out.println("\nALL TESTS COMPLETED");
    }

    private static void testConversationHistory() {

        System.out.println("\n--- Sliding Window Test ---");

        ConversationHistory history = new ConversationHistory();
        history.setModel("test-model");
        history.addSystemConversation("System instruction");

        for (int i = 1; i <= 5; i++) {

            ChatCompletionRequest request =
                    history.addUserConversation("Question " + i);

            int expectedSize = Math.min(i * 2, 6);

            check(
                    request.getMessages().size() == expectedSize,
                    "Correct context size for turn " + i
            );

            check(
                    request.getMessages().getFirst()
                            .getRole().equals(SYSTEM),
                    "System message preserved"
            );

            check(
                    request.getMessages().getLast()
                            .getContent().equals("Question " + i),
                    "Latest user message preserved"
            );

            System.out.println(request.getMessages());

            history.addAssistantConversation("Answer " + i);
        }

        check(
                history.getConversations().get(USER).size() == 3,
                "User memory bounded"
        );

        check(
                history.getConversations().get(ASSISTANT).size() == 3,
                "Assistant memory bounded"
        );

        check(
                history.getConversations().get(USER)
                        .getFirst().getMessage()
                        .getContent().equals("Question 3"),
                "Oldest user messages evicted"
        );

        check(
                history.getConversations().get(ASSISTANT)
                        .getFirst().getMessage()
                        .getContent().equals("Answer 3"),
                "Oldest assistant messages evicted"
        );
    }

    private static void testSystemMessages() {

        System.out.println("\n--- System Messages Test ---");

        ConversationHistory history = new ConversationHistory();
        history.setModel("test-model");

        history.addSystemConversation("Instruction 1");
        history.addSystemConversation("Instruction 2");

        history.addUserConversation("Question 1");
        history.addAssistantConversation("Answer 1");

        history.addSystemConversation("Instruction 3");

        ChatCompletionRequest request =
                history.addUserConversation("Question 2");

        List<Message> messages = request.getMessages();

        check(messages.size() == 6,
                "Multiple system messages included");

        for (int i = 0; i < 3; i++) {

            check(
                    messages.get(i).getRole().equals(SYSTEM),
                    "System role at index " + i
            );

            check(
                    messages.get(i).getContent()
                            .equals("Instruction " + (i + 1)),
                    "System instruction order preserved"
            );
        }

        check(
                messages.get(3).getContent().equals("Question 1")
                        && messages.get(4).getContent().equals("Answer 1")
                        && messages.get(5).getContent().equals("Question 2"),
                "Conversation ordering preserved"
        );
    }

    private static void testSerialization() throws Exception {

        System.out.println("\n--- Serialization Test ---");

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(
                SerializationFeature.WRITE_DATES_AS_TIMESTAMPS
        );

        ConversationHistory history = new ConversationHistory();
        history.setModel("test-model");
        history.addSystemConversation("Instruction 1");

        ChatCompletionRequest request =
                history.addUserConversation("Hello");

        String requestJson = mapper.writeValueAsString(request);

        System.out.println("API payload:");
        System.out.println(requestJson);

        check(
                !mapper.readTree(requestJson).has("conversations"),
                "Internal Map excluded from API payload"
        );

        check(
                !mapper.readTree(requestJson)
                        .get("messages").get(0).has("timestamp"),
                "Memory metadata excluded from API payload"
        );

        MemoryEntry entry =
                history.getConversations().get(USER).getLast();

        String memoryJson = mapper.writeValueAsString(entry);

        System.out.println("Persistent memory record:");
        System.out.println(memoryJson);

        MemoryEntry restored =
                mapper.readValue(memoryJson, MemoryEntry.class);

        check(
                restored.getSequenceId() == entry.getSequenceId(),
                "Sequence ID round trip"
        );

        check(
                restored.getTimestamp().equals(entry.getTimestamp()),
                "Timestamp round trip"
        );

        check(
                restored.getMessage().getContent().equals("Hello"),
                "Message content round trip"
        );
    }

    private static void testClearHistory() {

        System.out.println("\n--- Clear History Test ---");

        ConversationHistory history = new ConversationHistory();
        history.setModel("test-model");

        history.addSystemConversation("Instruction 1");
        history.addUserConversation("Question 1");
        history.addAssistantConversation("Answer 1");

        history.clearConversations();

        check(history.getConversations().get(SYSTEM).isEmpty(),
                "System history cleared");

        check(history.getConversations().get(USER).isEmpty(),
                "User history cleared");

        check(history.getConversations().get(ASSISTANT).isEmpty(),
                "Assistant history cleared");

        ChatCompletionRequest request =
                history.addUserConversation("New question");

        check(
                request.getMessages().size() == 1,
                "New conversation after clearing history"
        );
    }

    private static void testCustomWindowSize() {

        System.out.println("\n--- Custom Window Size Test ---");

        ConversationHistory history = new ConversationHistory(3);
        history.setModel("test-model");
        history.addSystemConversation("Instruction");

        for (int i = 1; i <= 6; i++) {

            ChatCompletionRequest request =
                    history.addUserConversation("Question " + i);

            check(
                    request.getMessages().size() == Math.min(i * 2, 8),
                    "Custom window size for turn " + i
            );

            history.addAssistantConversation("Answer " + i);
        }
    }

    private static void testApiIntegration() throws Exception {

        System.out.println("\n--- API Integration Test ---");

        AppConfig config = AppConfig.load();
        Properties props = config.getProps();

        try (HttpClient client = HttpClient.newHttpClient()) {

            HistoricalChat chat = new HistoricalChat(
                    props.getProperty("model"),
                    client
            );

            chat.addSystemConversation("You are a helpful assistant.");
            chat.addSystemConversation("Keep responses under 30 words.");

            String[] questions = {
                    "Remember that my secret code is BLUE-729.",
                    "What is Java?",
                    "What is polymorphism?",
                    "What is encapsulation?",
                    "What is my secret code?"
            };

            for (String question : questions) {

                System.out.println("\nUSER: " + question);

                chat.POST(
                        question,
                        props.getProperty("apiKey"),
                        props.getProperty("uri")
                );

                System.out.println("Usage: " + chat.usage);

                check(chat.usage != null,
                        "Usage received from API");
            }

            System.out.println("\nFinal ephemeral memory:");
            System.out.println(chat.conversationHistory);
        }
    }

    private static void check(boolean condition, String description) {

        if (!condition) {
            throw new AssertionError("FAIL: " + description);
        }

        System.out.println("PASS: " + description);
    }
}
