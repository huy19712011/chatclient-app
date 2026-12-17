package com.example.chatclient;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * VARIANT 1 - Using the auto-configured ChatClient.Builder
 *
 * Spring Boot auto-configuration exposes a prototype-scoped ChatClient.Builder bean
 * (backed by whichever ChatModel starter is on the classpath). Inject it and call build().
 *
 * Run:  --spring.profiles.active=v1
 * Try:  curl "localhost:8080/ai?userInput=Tell%20me%20a%20joke"
 */
@Profile("v1")
@RestController
class AutoConfiguredBuilderController {

    private final ChatClient chatClient;

    AutoConfiguredBuilderController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @GetMapping("/ai")
    String generation(@RequestParam(defaultValue = "Tell me a joke") String userInput) {
        return this.chatClient.prompt()
                .user(userInput)   // sets the user message
                .call()            // synchronous call (stream() for reactive)
                .content();        // response body as a String
    }
}
