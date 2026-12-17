package com.example.chatclient;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * VARIANT 6 - Builder with defaults, and deriving clients with mutate()
 *
 * - defaultSystem(...) bakes a system prompt into the client; {placeholders} are filled per call.
 * - defaultAdvisors(...) attaches advisors (here: request/response logging) to every call.
 * - client.mutate() returns a ChatClient.Builder pre-loaded with that client's defaults,
 *   so you can derive variants without repeating configuration.
 *
 * To see the advisor's output, add to application.properties:
 *   logging.level.org.springframework.ai.chat.client.advisor=DEBUG
 *
 * Run:  --spring.profiles.active=v6
 */
@Profile("v6")
@Configuration
class DefaultsAndMutateConfig {

    /** Base client: system prompt with a runtime parameter + logging advisor. */
    @Bean
    ChatClient baseChatClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem("You are a friendly chat bot that answers questions in the voice of a {voice}")
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }

    @Bean
    CommandLineRunner defaultsDemo(ChatClient baseChatClient) {
        return args -> {
            // 6a) Fill the {voice} placeholder at call time
            String pirate = baseChatClient.prompt()
                    .system(s -> s.param("voice", "Pirate"))
                    .user("Tell me a short joke")
                    .call()
                    .content();
            System.out.println("6a: " + pirate);

            // 6b) Derive a new client from the base one. It keeps the logging advisor,
            //     but replaces the system prompt with a fixed one.
            ChatClient formal = baseChatClient.mutate()
                    .defaultSystem("You are a formal assistant. Keep answers under two sentences.")
                    .build();
            System.out.println("6b: " + formal.prompt("What is dependency injection?").call().content());
        };
    }
}
