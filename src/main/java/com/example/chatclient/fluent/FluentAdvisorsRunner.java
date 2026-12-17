package com.example.chatclient.fluent;

import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.api.MemoryAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * FLUENT API - advisors: advisors(...), AdvisorSpec.param(...) and AdvisorSpec.params(...).
 *
 * Advisors run in the order they are added (or by their getOrder() value).
 * Memory advisors need a conversation id, passed as an advisor parameter on every call.
 *
 * Note: MessageChatMemoryAdvisor, MessageWindowChatMemory and InMemoryChatMemoryRepository are
 * deprecated since Spring AI 2.1.0 (removal in 3.0.0) in favor of session memory
 * (spring-ai-session). They are kept here because the reference documentation still shows them.
 *
 * Run:  mvn spring-boot:run -Dspring-boot.run.profiles=fluent-advisors
 */
@Profile("fluent-advisors")
@Component
class FluentAdvisorsRunner implements CommandLineRunner {

    private final ChatClient chatClient;
    private final MessageWindowChatMemory chatMemory;

    FluentAdvisorsRunner(ChatClient.Builder builder) {
        this.chatClient = builder.build();
        this.chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(10)
                .build();
    }

    @Override
    public void run(String... args) {

        // 1) advisors(Consumer<AdvisorSpec>) - several advisors and a conversation id parameter
        String a1 = this.chatClient.prompt()
                .advisors(a -> a
                        .advisors(
                                MessageChatMemoryAdvisor.builder(this.chatMemory).build(),
                                new SimpleLoggerAdvisor())
                        .param(MemoryAdvisor.CONVERSATION_ID, "conversation-ana"))
                .user("My name is Ana.")
                .call()
                .content();
        System.out.println("1) advisors(Consumer)  -> " + a1);

        String a2 = this.chatClient.prompt()
                .advisors(a -> a
                        .advisors(MessageChatMemoryAdvisor.builder(this.chatMemory).build())
                        .param(MemoryAdvisor.CONVERSATION_ID, "conversation-ana"))
                .user("What is my name?")
                .call()
                .content();
        System.out.println("   same conversation id -> " + a2);

        // A different conversation id has its own history
        String a3 = this.chatClient.prompt()
                .advisors(a -> a
                        .advisors(MessageChatMemoryAdvisor.builder(this.chatMemory).build())
                        .param(MemoryAdvisor.CONVERSATION_ID, "conversation-bob"))
                .user("What is my name?")
                .call()
                .content();
        System.out.println("   other conversation id -> " + a3);

        // 2) advisors(Advisor...) - advisors directly, without a spec
        String a4 = this.chatClient.prompt()
                .advisors(new SimpleLoggerAdvisor())
                .user("Tell me a joke")
                .call()
                .content();
        System.out.println("2) advisors(Advisor...) -> " + a4);

        // 3) advisors(List<Advisor>)
        List<Advisor> advisors = List.of(
                MessageChatMemoryAdvisor.builder(this.chatMemory).build(),
                new SimpleLoggerAdvisor());
        // Memory advisors still need the conversation id, set on the same call
        String a5 = this.chatClient.prompt()
                .advisors(advisors)
                .advisors(a -> a.param(MemoryAdvisor.CONVERSATION_ID, "conversation-ana"))
                .user("Which city do I live in? Answer only if you know it.")
                .call()
                .content();
        System.out.println("3) advisors(List<Advisor>) -> " + a5);

        // 4) AdvisorSpec.params(Map) - several advisor parameters at once
        String a6 = this.chatClient.prompt()
                .advisors(a -> a
                        .advisors(MessageChatMemoryAdvisor.builder(this.chatMemory).build())
                        .params(Map.of(MemoryAdvisor.CONVERSATION_ID, "conversation-ana")))
                .user("Remind me of my name in one word.")
                .call()
                .content();
        System.out.println("4) params(Map)        -> " + a6);

        // 5) Streaming works with the same advisors
        System.out.print("5) stream with advisors -> ");
        this.chatClient.prompt()
                .advisors(a -> a
                        .advisors(MessageChatMemoryAdvisor.builder(this.chatMemory).build())
                        .param(MemoryAdvisor.CONVERSATION_ID, "conversation-ana"))
                .user("Say my name in a fun way.")
                .stream()
                .content()
                .doOnNext(System.out::print)
                .blockLast();
        System.out.println();
    }
}
