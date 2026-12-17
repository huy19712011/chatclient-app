package com.example.chatclient.fluent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * FLUENT API - mutate() on the client and on a request.
 *
 * <ul>
 *   <li>{@code ChatClient.mutate()} returns a ChatClient.Builder initialized with the client defaults.</li>
 *   <li>{@code ChatClientRequestSpec.mutate()} returns a ChatClient.Builder initialized with the request settings.</li>
 * </ul>
 *
 * The original client is not changed, so derived clients can be created from one shared base.
 *
 * Run:  mvn spring-boot:run -Dspring-boot.run.profiles=fluent-mutate
 */
@Profile("fluent-mutate")
@Component
class FluentMutateRunner implements CommandLineRunner {

    private final ChatClient.Builder builder;

    FluentMutateRunner(ChatClient.Builder builder) {
        this.builder = builder;
    }

    @Override
    public void run(String... args) {

        // Base client shared by the derived clients below
        ChatClient base = this.builder.clone()
                .defaultSystem("You are a helpful assistant.")
                .defaultOptions(ChatOptions.builder().temperature(0.7))
                .build();

        // 1) ChatClient.mutate() - copy the defaults, then change some of them
        ChatClient formal = base.mutate()
                .defaultSystem("You are a formal assistant. Keep answers under two sentences.")
                .build();
        System.out.println("1) mutate() client      -> "
                + formal.prompt("What is dependency injection?").call().content());

        // The base client is unchanged
        System.out.println("   base client still uses its own defaults -> "
                + base.prompt("What is dependency injection?").call().content());

        // 2) ChatClientRequestSpec.mutate() - copy the settings of one request
        ChatClient lowTemperature = base.prompt()
                .options(ChatOptions.builder().temperature(0.0))
                .user("Summarize what a monad is.")
                .mutate()
                .build();
        System.out.println("2) request mutate()     -> "
                + lowTemperature.prompt().call().content());

        // 3) mutate() on a client to add a default user text for every call made by the derived client
        ChatClient withLogging = base.mutate()
                .defaultUser("Explain the Java memory model in one sentence.")
                .build();
        System.out.println("3) mutate() + defaultUser -> "
                + withLogging.prompt().call().content());
    }
}
