package com.example.chatclient.fluent;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;

import reactor.core.publisher.Flux;

/**
 * FLUENT API - stream() return values.
 *
 * <ul>
 *   <li>{@code stream().content()}            - Flux&lt;String&gt; of text chunks</li>
 *   <li>{@code stream().chatResponse()}       - Flux&lt;ChatResponse&gt;</li>
 *   <li>{@code stream().chatClientResponse()} - Flux&lt;ChatClientResponse&gt;</li>
 *   <li>Structured output from a stream: aggregate the text, then convert it with a converter</li>
 * </ul>
 *
 * Blocking (.blockLast()/.block()) is used only so the console runner waits for the stream to finish.
 *
 * Run:  mvn spring-boot:run -Dspring-boot.run.profiles=fluent-stream
 */
@Profile("fluent-stream")
@Component
class FluentStreamRunner implements CommandLineRunner {

    /** Target type for the structured-output-from-stream example. */
    public record ActorFilms(String actor, List<String> movies) {
    }

    private final ChatClient chatClient;

    FluentStreamRunner(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @Override
    public void run(String... args) {

        // 1) stream().content() - print chunks as they arrive
        System.out.print("stream().content(): ");
        Flux<String> contentFlux = this.chatClient.prompt()
                .user("Tell me a short joke")
                .stream()
                .content();
        contentFlux.doOnNext(System.out::print).blockLast();
        System.out.println("\n");

        // 2) stream().chatResponse() - each chunk is a ChatResponse
        Flux<ChatResponse> responseFlux = this.chatClient.prompt()
                .user("Tell me a short joke")
                .stream()
                .chatResponse();
        List<ChatResponse> chunks = responseFlux.collectList().block();
        String assembled = chunks.stream()
                .filter(r -> r.getResult() != null)
                .map(r -> Objects.toString(r.getResult().getOutput().getText(), ""))
                .collect(Collectors.joining());
        System.out.println("stream().chatResponse(): " + chunks.size() + " chunks, text: " + assembled + "\n");

        // 3) stream().chatClientResponse() - each chunk with the advisor context
        Flux<ChatClientResponse> clientFlux = this.chatClient.prompt()
                .user("Tell me a short joke")
                .stream()
                .chatClientResponse();
        long count = clientFlux
                .doOnNext(r -> {
                    if (r.chatResponse() != null && r.chatResponse().getResult() != null) {
                        System.out.print(Objects.toString(r.chatResponse().getResult().getOutput().getText(), ""));
                    }
                })
                .count()
                .block();
        System.out.println("\nstream().chatClientResponse(): " + count + " chunks\n");

        // 4) Structured output from a stream: the stream has no entity() method.
        //    Aggregate the text, then convert it explicitly with a converter.
        BeanOutputConverter<List<ActorFilms>> converter =
                new BeanOutputConverter<>(new ParameterizedTypeReference<List<ActorFilms>>() {
                });

        Flux<String> flux = this.chatClient.prompt()
                .user(u -> u.text("Generate the filmography of 2 movies for Tom Hanks.\n{format}")
                        .param("format", converter.getFormat()))
                .stream()
                .content();

        String json = flux.collectList().block().stream().collect(Collectors.joining());
        List<ActorFilms> actorFilms = converter.convert(json);
        System.out.println("stream + converter: " + actorFilms);
    }
}
