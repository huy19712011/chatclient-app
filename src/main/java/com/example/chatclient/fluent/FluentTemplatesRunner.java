package com.example.chatclient.fluent;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.template.NoOpTemplateRenderer;
import org.springframework.ai.template.st.StTemplateRenderer;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/**
 * FLUENT API - prompt templates: param(...), params(...), templateRenderer(...).
 *
 * Placeholders in system/user text are replaced at runtime. The default renderer is
 * StTemplateRenderer with {} delimiters. Use templateRenderer(...) to change the delimiters
 * (for example when the prompt contains JSON) or to disable substitution.
 *
 * Run:  mvn spring-boot:run -Dspring-boot.run.profiles=fluent-templates
 */
@Profile("fluent-templates")
@Component
class FluentTemplatesRunner implements CommandLineRunner {

    private final ChatClient chatClient;

    FluentTemplatesRunner(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @Override
    public void run(String... args) {

        // 1) user(Consumer) with text + param
        String a1 = this.chatClient.prompt()
                .user(u -> u.text("Tell me the names of 5 movies whose soundtrack was composed by {composer}")
                        .param("composer", "John Williams"))
                .call()
                .content();
        System.out.println("1) user + param      -> " + a1);

        // 2) user(Consumer) with params(Map)
        String a2 = this.chatClient.prompt()
                .user(u -> u.text("Give one sentence about the movie {movie}, released in {year}.")
                        .params(Map.of("movie", "Inception", "year", 2010)))
                .call()
                .content();
        System.out.println("2) user + params(Map) -> " + a2);

        // 3) system(Consumer) with params - the system text is templated too
        String a3 = this.chatClient.prompt()
                .system(s -> s.text("You are a {persona}. Answer in at most {sentences} sentences.")
                        .param("persona", "film critic")
                        .param("sentences", 2))
                .user("Review the movie Jaws.")
                .call()
                .content();
        System.out.println("3) system + params   -> " + a3);

        // 4) user(Consumer) with text(Resource) - the template lives in a file
        String a4 = this.chatClient.prompt()
                .user(u -> u.text(new ClassPathResource("prompts/soundtrack-question.txt"))
                        .param("composer", "Hans Zimmer"))
                .call()
                .content();
        System.out.println("4) text(Resource)    -> " + a4);

        // 5) templateRenderer(...) with custom delimiters < >. Braces are left alone,
        //    so the JSON in the prompt does not clash with the template syntax.
        String a5 = this.chatClient.prompt()
                .user(u -> u.text("Return JSON like {\"title\": \"<movie>\", \"year\": <year>} for the film <movie>.")
                        .param("movie", "Jaws")
                        .param("year", 1975))
                .templateRenderer(StTemplateRenderer.builder()
                        .startDelimiterToken('<')
                        .endDelimiterToken('>')
                        .build())
                .call()
                .content();
        System.out.println("5) custom delimiters -> " + a5);

        // 6) templateRenderer(NoOpTemplateRenderer) - no substitution at all
        String a6 = this.chatClient.prompt()
                .user("Explain what the placeholder {name} means in a template engine.")
                .templateRenderer(new NoOpTemplateRenderer())
                .call()
                .content();
        System.out.println("6) NoOpTemplateRenderer -> " + a6);
    }
}
