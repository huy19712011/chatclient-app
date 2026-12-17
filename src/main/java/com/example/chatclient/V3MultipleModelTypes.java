package com.example.chatclient;

import java.util.Scanner;

import io.micrometer.observation.ObservationRegistry;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.ToolCallingAdvisor;
import org.springframework.ai.chat.client.advisor.observation.AdvisorObservationConvention;
import org.springframework.ai.chat.client.observation.ChatClientObservationConvention;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.model.chat.client.autoconfigure.ChatClientBuilderConfigurer;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

/**
 * VARIANT 3 - ChatClients for DIFFERENT model types (OpenAI + Anthropic)
 *
 * Requires BOTH starters on the classpath (see README).
 *
 * Why not just ChatClient.create(chatModel) / ChatClient.builder(chatModel)?
 * Doing so bypasses the auto-configured ChatClient.Builder, so observability and any
 * ChatClientBuilderCustomizer beans are silently ignored. Instead we inject
 * ChatClientBuilderConfigurer, which applies all registered customizers, and pass the
 * observation pieces to ChatClient.builder(...) ourselves.
 *
 * @Primary on one ChatClient bean resolves the ambiguity when several exist.
 *
 * Run:  --spring.profiles.active=v3   (interactive: pick a model on the console)
 */
@Profile("v3")
@Configuration
class MultipleModelTypesConfig {

    @Bean
    @Primary
    ChatClient openAiChatClient(OpenAiChatModel chatModel, ChatClientBuilderConfigurer configurer,
            ObjectProvider<ObservationRegistry> observationRegistry,
            ObjectProvider<ChatClientObservationConvention> chatClientObservationConvention,
            ObjectProvider<AdvisorObservationConvention> advisorObservationConvention,
            ObjectProvider<ToolCallingAdvisor.Builder<?>> toolCallingAdvisorBuilder) {
        return buildChatClient(chatModel, configurer, observationRegistry,
                chatClientObservationConvention, advisorObservationConvention, toolCallingAdvisorBuilder);
    }

    @Bean
    ChatClient anthropicChatClient(AnthropicChatModel chatModel, ChatClientBuilderConfigurer configurer,
            ObjectProvider<ObservationRegistry> observationRegistry,
            ObjectProvider<ChatClientObservationConvention> chatClientObservationConvention,
            ObjectProvider<AdvisorObservationConvention> advisorObservationConvention,
            ObjectProvider<ToolCallingAdvisor.Builder<?>> toolCallingAdvisorBuilder) {
        return buildChatClient(chatModel, configurer, observationRegistry,
                chatClientObservationConvention, advisorObservationConvention, toolCallingAdvisorBuilder);
    }

    private ChatClient buildChatClient(ChatModel chatModel, ChatClientBuilderConfigurer configurer,
            ObjectProvider<ObservationRegistry> observationRegistry,
            ObjectProvider<ChatClientObservationConvention> chatClientObservationConvention,
            ObjectProvider<AdvisorObservationConvention> advisorObservationConvention,
            ObjectProvider<ToolCallingAdvisor.Builder<?>> toolCallingAdvisorBuilder) {

        ChatClient.Builder builder = ChatClient.builder(chatModel,
                observationRegistry.getIfUnique(() -> ObservationRegistry.NOOP),
                chatClientObservationConvention.getIfUnique(),
                advisorObservationConvention.getIfUnique(),
                toolCallingAdvisorBuilder.getIfAvailable());

        // Applies every ChatClientBuilderCustomizer bean, mirroring the auto-configuration.
        return configurer.configure(builder).build();
    }
}

/** Console demo: choose which model answers. */
@Profile("v3")
@Configuration
class ModelPickerRunner {

    @Bean
    CommandLineRunner modelPicker(
            @Qualifier("openAiChatClient") ChatClient openAiChatClient,
            @Qualifier("anthropicChatClient") ChatClient anthropicChatClient) {

        return args -> {
            var scanner = new Scanner(System.in);

            System.out.println("\nSelect your AI model:");
            System.out.println("1. OpenAI");
            System.out.println("2. Anthropic");
            System.out.print("Enter your choice (1 or 2): ");

            ChatClient chat = scanner.nextLine().trim().equals("1") ? openAiChatClient : anthropicChatClient;

            System.out.print("\nEnter your question: ");
            String input = scanner.nextLine();
            System.out.println("ASSISTANT: " + chat.prompt(input).call().content());
        };
    }
}
