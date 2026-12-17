package com.example.chatclient.fluent;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * FLUENT API - the three overloads that start a request.
 *
 * <ul>
 *   <li>{@code prompt()}        - no arguments, add parts with system(), user(), options(), ...</li>
 *   <li>{@code prompt(String)}  - shorthand for {@code prompt().user(text)}</li>
 *   <li>{@code prompt(Prompt)}  - reuse a Prompt built with the non-fluent API</li>
 * </ul>
 *
 * Run:  mvn spring-boot:run -Dspring-boot.run.profiles=fluent-entry
 */
@Profile("fluent-entry")
@Component
class FluentEntryPointsRunner implements CommandLineRunner {

    private final ChatClient chatClient;

    FluentEntryPointsRunner(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @Override
    public void run(String... args) {

        // 1) prompt() - no arguments: build every part of the prompt in the chain
        String answer1 = this.chatClient.prompt()
                .system("You are a concise Java expert.")
                .user("What is a record in Java?")
                .call()
                .content();
        System.out.println("1) prompt()          -> " + answer1);

        // 2) prompt(String) - the text becomes the user message
        String answer2 = this.chatClient.prompt("What is a sealed class in Java?")
                .call()
                .content();
        System.out.println("2) prompt(String)    -> " + answer2);

        // 3) prompt(Prompt) - a Prompt created with the non-fluent API
        Prompt prompt = new Prompt(List.of(
                new SystemMessage("You are a concise Java expert."),
                new UserMessage("What is a virtual thread?")));
        String answer3 = this.chatClient.prompt(prompt)
                .call()
                .content();
        System.out.println("3) prompt(Prompt)    -> " + answer3);

        // 3b) A Prompt can also carry its own ChatOptions
        Prompt promptWithOptions = new Prompt(
                "Name three Spring Boot features in one line.",
                ChatOptions.builder().temperature(0.2).maxTokens(120).build());
        String answer4 = this.chatClient.prompt(promptWithOptions)
                .call()
                .content();
        System.out.println("3b) prompt(Prompt+opts) -> " + answer4);
    }
}
