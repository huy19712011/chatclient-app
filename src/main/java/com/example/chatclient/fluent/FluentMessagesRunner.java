package com.example.chatclient.fluent;

import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.util.MimeTypeUtils;

/**
 * FLUENT API - user, system and message variants.
 *
 * <ul>
 *   <li>{@code user(String)}, {@code user(Resource)}, {@code user(Resource, Charset)}</li>
 *   <li>{@code user(Consumer<PromptUserSpec>)} - text, param, params, media, metadata</li>
 *   <li>{@code system(String)}, {@code system(Resource)}, {@code system(Consumer<PromptSystemSpec>)}</li>
 *   <li>{@code messages(Message...)}, {@code messages(List<Message>)} - seed the conversation history</li>
 * </ul>
 *
 * Optional: set fluent.image-url to a public image URL to run the media(...) example.
 *
 * Run:  mvn spring-boot:run -Dspring-boot.run.profiles=fluent-messages
 */
@Profile("fluent-messages")
@Component
class FluentMessagesRunner implements CommandLineRunner {

    private final ChatClient chatClient;
    private final String sampleImageUrl;

    FluentMessagesRunner(ChatClient.Builder builder,
            @Value("${fluent.image-url:}") String sampleImageUrl) {
        this.chatClient = builder.build();
        this.sampleImageUrl = sampleImageUrl;
    }

    @Override
    public void run(String... args) throws Exception {

        // ---- user(...) variants ----

        // user(String)
        String u1 = this.chatClient.prompt()
                .user("Tell me a joke about Java.")
                .call()
                .content();
        System.out.println("user(String)                 -> " + u1);

        // user(Resource) - the user text is read from a file on the classpath
        Resource jokeRequest = new ClassPathResource("prompts/joke-request.txt");
        String u2 = this.chatClient.prompt()
                .user(jokeRequest)
                .call()
                .content();
        System.out.println("user(Resource)               -> " + u2);

        // user(Resource, Charset)
        String u3 = this.chatClient.prompt()
                .user(jokeRequest, StandardCharsets.UTF_8)
                .call()
                .content();
        System.out.println("user(Resource, Charset)      -> " + u3);

        // user(Consumer<PromptUserSpec>) - text + param
        String u4 = this.chatClient.prompt()
                .user(u -> u.text("Tell me a joke about {topic}.")
                        .param("topic", "records"))
                .call()
                .content();
        System.out.println("user(Consumer) text+param    -> " + u4);

        // user(Consumer<PromptUserSpec>) - text(Resource) + params(Map)
        String u5 = this.chatClient.prompt()
                .user(u -> u.text(new ClassPathResource("prompts/soundtrack-question.txt"))
                        .params(Map.of("composer", "Hans Zimmer")))
                .call()
                .content();
        System.out.println("user(Consumer) text(Res)+params -> " + u5);

        // user(Consumer<PromptUserSpec>) - media(MimeType, URL): multimodal input (needs a vision model)
        if (this.sampleImageUrl != null && !this.sampleImageUrl.isBlank()) {
            URL imageUrl = URI.create(this.sampleImageUrl).toURL();
            String u6 = this.chatClient.prompt()
                    .user(u -> u.text("Describe this image in one sentence.")
                            .media(MimeTypeUtils.IMAGE_PNG, imageUrl))
                    .call()
                    .content();
            System.out.println("user(Consumer) media         -> " + u6);
        }
        else {
            System.out.println("user(Consumer) media         -> skipped (set fluent.image-url)");
        }

        // ---- system(...) variants ----

        // system(String)
        String s1 = this.chatClient.prompt()
                .system("You answer in exactly one sentence.")
                .user("What is Spring AI?")
                .call()
                .content();
        System.out.println("system(String)               -> " + s1);

        // system(Resource)
        String s2 = this.chatClient.prompt()
                .system(new ClassPathResource("prompts/pirate-persona.txt"))
                .user("How do I learn Java?")
                .call()
                .content();
        System.out.println("system(Resource)             -> " + s2);

        // system(Consumer<PromptSystemSpec>) - text + param
        String s3 = this.chatClient.prompt()
                .system(s -> s.text("You are a {role}. Keep it short.")
                        .param("role", "Spring Boot expert"))
                .user("What does @SpringBootApplication do?")
                .call()
                .content();
        System.out.println("system(Consumer)             -> " + s3);

        // ---- messages(...) variants: seed the history, then add the new user message ----

        // messages(Message...)
        String m1 = this.chatClient.prompt()
                .messages(new UserMessage("My name is Ana."),
                        new AssistantMessage("Nice to meet you, Ana!"))
                .user("What is my name?")
                .call()
                .content();
        System.out.println("messages(Message...)         -> " + m1);

        // messages(List<Message>)
        List<Message> history = List.of(
                new UserMessage("I am learning Spring AI."),
                new AssistantMessage("Great choice! Ask me anything about it."));
        String m2 = this.chatClient.prompt()
                .messages(history)
                .user("What am I learning?")
                .call()
                .content();
        System.out.println("messages(List)               -> " + m2);
    }
}
