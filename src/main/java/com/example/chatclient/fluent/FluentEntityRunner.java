package com.example.chatclient.fluent;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ContentFilteredException;
import org.springframework.ai.chat.client.ResponseEntity;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;

/**
 * FLUENT API - entity() and responseEntity() return values (structured output).
 *
 * <ul>
 *   <li>{@code entity(Class<T>)}                          - single entity</li>
 *   <li>{@code entity(ParameterizedTypeReference<T>)}     - generic collections</li>
 *   <li>{@code entity(StructuredOutputConverter<T>)}      - explicit converter (you add the format to the prompt)</li>
 *   <li>{@code entity(..., Consumer<EntityParamSpec>)}    - validateSchema() / useProviderStructuredOutput()</li>
 *   <li>{@code responseEntity(...)}                       - ResponseEntity with both ChatResponse and entity</li>
 *   <li>ContentFilteredException                          - thrown when a safety filter stopped the answer</li>
 * </ul>
 *
 * Run:  mvn spring-boot:run -Dspring-boot.run.profiles=fluent-entity
 */
@Profile("fluent-entity")
@Component
class FluentEntityRunner implements CommandLineRunner {

    /** Target type for the examples. Public so Jackson can bind it. */
    public record ActorFilms(String actor, List<String> movies) {
    }

    private final ChatClient chatClient;

    FluentEntityRunner(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @Override
    public void run(String... args) {

        // 1) entity(Class<T>)
        ActorFilms actorFilms = this.chatClient.prompt()
                .user("Generate the filmography for a random actor.")
                .call()
                .entity(ActorFilms.class);
        System.out.println("entity(Class): " + actorFilms);

        // 2) entity(ParameterizedTypeReference<T>) - a generic List
        List<ActorFilms> list = this.chatClient.prompt()
                .user("Generate the filmography of 2 movies for Tom Hanks and Bill Murray.")
                .call()
                .entity(new ParameterizedTypeReference<List<ActorFilms>>() {
                });
        System.out.println("entity(ParameterizedTypeReference): " + list);

        // 3) entity(StructuredOutputConverter<T>) - you insert the format instructions yourself
        BeanOutputConverter<List<ActorFilms>> converter =
                new BeanOutputConverter<>(new ParameterizedTypeReference<List<ActorFilms>>() {
                });
        List<ActorFilms> viaConverter = this.chatClient.prompt()
                .user(u -> u.text("Generate the filmography of 2 movies for Meryl Streep.\n{format}")
                        .param("format", converter.getFormat()))
                .call()
                .entity(converter);
        System.out.println("entity(StructuredOutputConverter): " + viaConverter);

        // 4) entity(Class<T>, Consumer<EntityParamSpec>) - reliability switches
        ActorFilms validated = this.chatClient.prompt()
                .user("Generate the filmography for a random actor.")
                .call()
                .entity(ActorFilms.class, spec -> spec.validateSchema());
        System.out.println("entity(Class, validateSchema()): " + validated);

        ActorFilms providerStructured = this.chatClient.prompt()
                .user("Generate the filmography for a random actor.")
                .call()
                .entity(ActorFilms.class, spec -> spec
                        .useProviderStructuredOutput()
                        .validateSchema());
        System.out.println("entity(Class, useProviderStructuredOutput() + validateSchema()): " + providerStructured);

        // 5) entity(ParameterizedTypeReference<T>, Consumer<EntityParamSpec>)
        List<ActorFilms> listValidated = this.chatClient.prompt()
                .user("Generate the filmography of 2 movies for Tom Hanks and Bill Murray.")
                .call()
                .entity(new ParameterizedTypeReference<List<ActorFilms>>() {
                }, spec -> spec.validateSchema());
        System.out.println("entity(ParameterizedTypeReference, spec): " + listValidated);

        // 6) entity(StructuredOutputConverter<T>, Consumer<EntityParamSpec>)
        List<ActorFilms> converterValidated = this.chatClient.prompt()
                .user(u -> u.text("Generate the filmography of 2 movies for Denzel Washington.\n{format}")
                        .param("format", converter.getFormat()))
                .call()
                .entity(converter, spec -> spec.validateSchema());
        System.out.println("entity(StructuredOutputConverter, spec): " + converterValidated);

        // 7) responseEntity(Class<T>) - entity AND the full ChatResponse (metadata, usage)
        ResponseEntity<ChatResponse, ActorFilms> responseEntity = this.chatClient.prompt()
                .user("Generate the filmography for a random actor.")
                .call()
                .responseEntity(ActorFilms.class);
        System.out.println("responseEntity(Class) entity: " + responseEntity.entity());
        System.out.println("  total tokens: " + responseEntity.response().getMetadata().getUsage().getTotalTokens());

        // 8) responseEntity(ParameterizedTypeReference<T>)
        ResponseEntity<ChatResponse, List<ActorFilms>> responseList = this.chatClient.prompt()
                .user("Generate the filmography of 2 movies for Tom Hanks and Bill Murray.")
                .call()
                .responseEntity(new ParameterizedTypeReference<List<ActorFilms>>() {
                });
        System.out.println("responseEntity(ParameterizedTypeReference) entity: " + responseList.entity());

        // 9) responseEntity(StructuredOutputConverter<T>) and responseEntity(..., spec)
        ResponseEntity<ChatResponse, List<ActorFilms>> responseConverter = this.chatClient.prompt()
                .user(u -> u.text("Generate the filmography of 2 movies for Cate Blanchett.\n{format}")
                        .param("format", converter.getFormat()))
                .call()
                .responseEntity(converter, spec -> spec.validateSchema());
        System.out.println("responseEntity(StructuredOutputConverter, spec) entity: " + responseConverter.entity());

        // 10) ContentFilteredException - the answer was filtered, so entity() cannot convert it
        try {
            ActorFilms filtered = this.chatClient.prompt()
                    .user("Generate the filmography for a random actor.")
                    .call()
                    .entity(ActorFilms.class);
            System.out.println("entity(Class) returned normally: " + filtered);
        }
        catch (ContentFilteredException ex) {
            System.out.println("filtered: finishReason=" + ex.getFinishReason() + " text=" + ex.getText());
        }
    }
}
