//package org.example;
//
//import api.Messages;
//import com.fasterxml.jackson.core.JsonProcessingException;
//import com.fasterxml.jackson.databind.ObjectMapper;
//
//import java.io.IOException;
//import java.net.URI;
//import java.net.http.HttpClient;
//import java.net.http.HttpRequest;
//import java.net.http.HttpResponse;
//
//public class FirstCall {
//
//    String model;
//    Messages messages;
//
//    FirstCall(String model) {
//        this.model = model;
//        messages = new Messages();
//        messages.setModel(this.model);
//    }
//
//    String POST(String role, String content) {
//        HttpResponse<String> response;
//        ObjectMapper mapper = new ObjectMapper();
//        try (HttpClient client = HttpClient.newHttpClient()) {
//            messages.updateMessages(role, content);
//            String postBody = mapper.writeValueAsString(messages);
//
//            HttpRequest request = HttpRequest.newBuilder()
//                    .uri(URI.create("https://openrouter.ai/api/v1/chat/completions"))
//                    .POST(HttpRequest.BodyPublishers.ofString(postBody))
//                    .header("Content-Type", "application/json")
//                    .header("Authorization", "BEARER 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")
//                    .build();
//
//            response = client.send(request, HttpResponse.BodyHandlers.ofString());
//            messages.updateMessages(response);
//        } catch (JsonProcessingException e) {
//            throw new RuntimeException(e);
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//        System.out.println(response.body());
//
//        return response.toString();
//    }
//
//    String makePostCall() throws Exception {
//        HttpResponse<String> response;
//        try (HttpClient client = HttpClient.newHttpClient()) {
//
//            String postBody = """
//                    {
//                       "model": "openrouter/free",
//                       "messages": [
//                         {
//                           "role": "user",
//                           "content": "My name is Alex. My favourite language is Java."
//                         },
//                         {
//                           "role": "assistant",
//                           "content": "Nice to meet you, Alex!"
//                         },
//                         {
//                           "role": "user",
//                           "content": "What is my favourite programming language?"
//                         }
//                       ]
//                     }
//                    """;
//
//            HttpRequest request = HttpRequest.newBuilder()
//                    .uri(URI.create("https://openrouter.ai/api/v1/chat/completions"))
//                    .POST(HttpRequest.BodyPublishers.ofString(postBody))
//                    .header("Content-Type", "application/json")
//                    .header("Authorization", "BEARER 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")
//                    .build();
//
//            response = client.send(request, HttpResponse.BodyHandlers.ofString());
//        }
//        System.out.println(response.body());
//
//        return response.toString();
//    }
//
//    String makeInfoPostCall(String postBody) throws Exception {
//        HttpResponse<String> response;
//        try (HttpClient client = HttpClient.newHttpClient()) {
//
////            String postBody = """
////                    {
////                        "model": "nvidia/nemotron-3.5-super-vl:free",
////                        "messages": [
////                            {
////                                "role": "user",
////                                "content": "My name is Ethan. My favorite language is Python."
////                            }
////                        ]
////                    }
////                    """;
//
//            HttpRequest request = HttpRequest.newBuilder()
//                    .uri(URI.create("https://openrouter.ai/api/v1/chat/completions"))
//                    .POST(HttpRequest.BodyPublishers.ofString(postBody))
//                    .header("Content-Type", "application/json")
//                    .header("Authorization", "BEARER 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")
//                    .build();
//
//            response = client.send(request, HttpResponse.BodyHandlers.ofString());
//        }
//        System.out.println(response.body());
//
//        return response.toString();
//    }
//
//    String makeMemoryPostCall() throws Exception {
//        HttpResponse<String> response;
//        try (HttpClient client = HttpClient.newHttpClient()) {
//
//            String postBody = """
//                    {
//                        "model": "nvidia/nemotron-3.5-super-vl:free",
//                        "messages": [
//                            {
//                                "role": "user",
//                                "content": "What is my favorite programming language?"
//                            }
//                        ]
//                    }
//                    """;
//
//            HttpRequest request = HttpRequest.newBuilder()
//                    .uri(URI.create("https://openrouter.ai/api/v1/chat/completions"))
//                    .POST(HttpRequest.BodyPublishers.ofString(postBody))
//                    .header("Content-Type", "application/json")
//                    .header("Authorization", "BEARER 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")
//                    .build();
//
//            response = client.send(request, HttpResponse.BodyHandlers.ofString());
//        }
//        System.out.println(response.body());
//
//        return response.toString();
//    }
//
//
//}
