package com.example.chatclient;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * VARIANT 5 - Creating a ChatClient programmatically from a ChatModel
 *
 * Two factory styles:
 *   ChatClient.create(chatModel)   - one-liner, all defaults
 *   ChatClient.builder(chatModel)  - builder, lets you set defaults before build()
 *
 * Handy for plain Java / scripts / tests. In a Spring Boot app, prefer the
 * auto-configured ChatClient.Builder (V1/V2) so observability and customizers apply.
 *
 * Run:  --spring.profiles.active=v5
 */
@Profile("v5")
@Component
class ProgrammaticCreateRunner implements CommandLineRunner {

    private final ChatModel chatModel;   // auto-configured by the starter

    ProgrammaticCreateRunner(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public void run(String... args) {
        // 5a) Shortest form
        ChatClient simple = ChatClient.create(this.chatModel);
        System.out.println("5a: " + simple.prompt("Say hi in one short sentence.").call().content());

        // 5b) Builder form with a default system prompt
        ChatClient withSystem = ChatClient.builder(this.chatModel)
                .defaultSystem("You answer in exactly one sentence.")
                .build();
        System.out.println("5b: " + withSystem.prompt("What is Spring AI?").call().content());

        // 5c) Prompt templates work the same way, via the fluent API
        String answer = ChatClient.create(this.chatModel).prompt()
                .user(u -> u
                        .text("Tell me the names of 3 movies whose soundtrack was composed by {composer}")
                        .param("composer", "John Williams"))
                .call()
                .content();
        System.out.println("5c: " + answer);
    }
}
