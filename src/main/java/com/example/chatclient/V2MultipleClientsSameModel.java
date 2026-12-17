package com.example.chatclient;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * VARIANT 2 - Multiple ChatClients with a single model type
 *
 * Same underlying ChatModel, different configuration per client.
 * This works because the auto-configured ChatClient.Builder is prototype-scoped:
 * every injection point receives its own fresh builder, so one client's defaults
 * never leak into another.
 *
 * Run:  --spring.profiles.active=v2
 * Try:  curl "localhost:8080/ai/default?q=Hello"
 *       curl "localhost:8080/ai/custom?q=Hello"
 */
@Profile("v2")
@Configuration
class MultipleClientsConfig {

    @Bean
    ChatClient defaultChatClient(ChatClient.Builder builder) {
        return builder.build();
    }

    @Bean
    ChatClient customChatClient(ChatClient.Builder builder) {
        return builder.defaultSystem("You are a helpful assistant.").build();
    }
}

@Profile("v2")
@RestController
class MultipleClientsController {

    private final ChatClient defaultClient;
    private final ChatClient customClient;

    // Two ChatClient beans exist, so disambiguate with @Qualifier (bean name = @Bean method name).
    MultipleClientsController(@Qualifier("defaultChatClient") ChatClient defaultClient,
                              @Qualifier("customChatClient") ChatClient customClient) {
        this.defaultClient = defaultClient;
        this.customClient = customClient;
    }

    @GetMapping("/ai/default")
    String useDefault(@RequestParam(defaultValue = "Hello") String q) {
        return defaultClient.prompt().user(q).call().content();
    }

    @GetMapping("/ai/custom")
    String useCustom(@RequestParam(defaultValue = "Hello") String q) {
        return customClient.prompt().user(q).call().content();
    }
}
