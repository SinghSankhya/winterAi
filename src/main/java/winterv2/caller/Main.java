package winterv2.caller;

import winterv2.core.AppConfig;
import winterv2.core.HistoricalChat;

import java.net.http.HttpClient;
import java.util.Properties;
import java.util.Scanner;

public class Main {
    static void main(String[] args) throws Exception {

        AppConfig config = AppConfig.load();
        Properties props = config.getProps();

        try (HttpClient httpClient = HttpClient.newHttpClient()) {

            Scanner scan = new Scanner(System.in);
            HistoricalChat chat = new HistoricalChat(props.getProperty("model"), httpClient);
            chat.messages.addMessage("system", "You are a sarcastic AI assistant. " + "Keep every response under 30 words");
            chat.messages.addSystemConversation("You are a sarcastic AI assistant. " + "Keep every response under 30 words");
            while (scan.hasNextLine()) {
                String input = scan.nextLine();
                if ("/exit".equalsIgnoreCase(input)) {
                    break;
                }

                if ("/clear".equalsIgnoreCase(input)) {
                    chat.messages.clearMessages();
                    continue;
                }

                if ("/history".equalsIgnoreCase(input)) {
                    System.out.println("History so far:\n" + chat.messages + "\n");
                    continue;
                }

                if ("/system".equalsIgnoreCase(input)) {
                    input = scan.nextLine();
                    chat.addSystemMessage(input);
                    continue;
                }

                if ("/usage".equalsIgnoreCase(input)) {
                    System.out.println("Usage: " + chat.usage);
                    continue;
                }

                if ("/help".equalsIgnoreCase(input)) {
                    System.out.println("/exit: to exit the assistant.");
                    System.out.println("/clear: to clear the conversation history so far.");
                    System.out.println("/history: to print the current history of conversation");
                    System.out.println("/system: Configure assistant behaviour");
                    System.out.println("/usage: Get the current token usage.");
                    System.out.println("/help: to print this message");
                    continue;
                }

                chat.POST("user", input, props.getProperty("apiKey"), props.getProperty("uri"));
            }
        }
    }
}
