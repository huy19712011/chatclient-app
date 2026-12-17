package com.example.chatclient.fluent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.metadata.ChatGenerationMetadata;
import org.springframework.ai.chat.metadata.FinishReasonCategory;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * FLUENT API - call() return values.
 *
 * <ul>
 *   <li>{@code content()}            - response text as a String</li>
 *   <li>{@code chatResponse()}       - full ChatResponse: generations + metadata (usage, finish reason)</li>
 *   <li>{@code chatClientResponse()} - ChatResponse + the advisor execution context</li>
 * </ul>
 *
 * Calling call() does not invoke the model; content()/chatResponse()/... do.
 *
 * Run:  mvn spring-boot:run -Dspring-boot.run.profiles=fluent-call
 */
@Profile("fluent-call")
@Component
class FluentCallRunner implements CommandLineRunner {

    private final ChatClient chatClient;

    FluentCallRunner(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @Override
    public void run(String... args) {

        // 1) content() - the simplest form
        String text = this.chatClient.prompt()
                .user("Tell me a joke")
                .call()
                .content();
        System.out.println("content():\n" + text + "\n");

        // 2) chatResponse() - metadata about the call
        ChatResponse chatResponse = this.chatClient.prompt()
                .user("Tell me a joke")
                .call()
                .chatResponse();

        System.out.println("chatResponse() text: " + chatResponse.getResult().getOutput().getText());

        Usage usage = chatResponse.getMetadata().getUsage();
        System.out.println("  tokens prompt=" + usage.getPromptTokens()
                + " completion=" + usage.getCompletionTokens()
                + " total=" + usage.getTotalTokens());

        ChatGenerationMetadata generationMetadata = chatResponse.getResult().getMetadata();
        System.out.println("  finishReason=" + generationMetadata.getFinishReason()
                + " category=" + generationMetadata.getFinishReasonCategory());

        if (chatResponse.hasFinishReasonCategory(FinishReasonCategory.TRUNCATED)) {
            System.out.println("  answer was cut off by a token limit");
        }
        System.out.println();

        // 3) chatClientResponse() - ChatResponse plus the execution context of advisors
        ChatClientResponse clientResponse = this.chatClient.prompt()
                .user("Tell me a joke")
                .call()
                .chatClientResponse();

        System.out.println("chatClientResponse() text: "
                + clientResponse.chatResponse().getResult().getOutput().getText());
        System.out.println("  context keys: " + clientResponse.context().keySet());
    }
}
