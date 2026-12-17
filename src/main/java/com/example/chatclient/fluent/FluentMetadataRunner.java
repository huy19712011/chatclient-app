package com.example.chatclient.fluent;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.messages.Message;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

/**
 * FLUENT API - message metadata.
 *
 * <ul>
 *   <li>{@code user(u -> u.text(...).metadata(key, value))} and {@code metadata(Map)}</li>
 *   <li>{@code system(s -> s.text(...).metadata(key, value))}</li>
 *   <li>Default metadata set on the builder: defaultSystem(...), defaultUser(...)</li>
 *   <li>Reading the metadata back, inside an advisor, from {@code message.getMetadata()}</li>
 * </ul>
 *
 * Metadata is attached to the UserMessage/SystemMessage objects. It is not sent to the model as text.
 *
 * Run:  mvn spring-boot:run -Dspring-boot.run.profiles=fluent-metadata
 */
@Profile("fluent-metadata")
@Component
class FluentMetadataRunner implements CommandLineRunner {

    private final ChatClient.Builder builder;

    FluentMetadataRunner(ChatClient.Builder builder) {
        this.builder = builder;
    }

    @Override
    public void run(String... args) {

        // 1) Metadata on the user message, one key at a time
        String m1 = builder.clone().build().prompt()
                .user(u -> u.text("What's the weather like?")
                        .metadata("messageId", "msg-123")
                        .metadata("userId", "user-456")
                        .metadata("priority", "high"))
                .advisors(new MetadataInspector())
                .call()
                .content();
        System.out.println("1) user metadata one by one  -> " + m1 + "\n");

        // 2) Metadata on the user message as a Map
        Map<String, Object> userMetadata = Map.of(
                "messageId", "msg-124",
                "userId", "user-456",
                "timestamp", System.currentTimeMillis());
        String m2 = builder.clone().build().prompt()
                .user(u -> u.text("What's the weather like?")
                        .metadata(userMetadata))
                .advisors(new MetadataInspector())
                .call()
                .content();
        System.out.println("2) user metadata as Map      -> " + m2 + "\n");

        // 3) Metadata on the system message
        String m3 = builder.clone().build().prompt()
                .system(s -> s.text("You are a helpful assistant.")
                        .metadata("version", "1.0")
                        .metadata("model", "gpt-4o-mini"))
                .user("Tell me a joke")
                .advisors(new MetadataInspector())
                .call()
                .content();
        System.out.println("3) system metadata           -> " + m3 + "\n");

        // 4) Default metadata configured on the builder, applied to every request
        ChatClient defaults = builder.clone()
                .defaultSystem(s -> s.text("You are a helpful assistant")
                        .metadata("assistantType", "general")
                        .metadata("version", "1.0"))
                .defaultUser(u -> u.text("Default user context")
                        .metadata("sessionId", "default-session"))
                .defaultAdvisors(new MetadataInspector())
                .build();

        String m4 = defaults.prompt()
                .user("Say hello in three languages.")
                .call()
                .content();
        System.out.println("4) default metadata          -> " + m4);
    }

    /**
     * Advisor that prints the metadata of every message in the prompt before the model is called.
     * CallAdvisor has two abstract methods: getName() and adviseCall() (plus getOrder() from Ordered).
     */
    static class MetadataInspector implements CallAdvisor {

        @Override
        public String getName() {
            return "MetadataInspector";
        }

        @Override
        public int getOrder() {
            return Ordered.LOWEST_PRECEDENCE;
        }

        @Override
        public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
            for (Message message : request.prompt().getInstructions()) {
                System.out.println("   [" + message.getMessageType() + "] metadata=" + message.getMetadata());
            }
            return chain.nextCall(request);
        }
    }
}
