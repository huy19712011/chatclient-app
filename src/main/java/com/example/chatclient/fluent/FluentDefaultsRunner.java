package com.example.chatclient.fluent;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.template.st.StTemplateRenderer;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/**
 * FLUENT API - defaults set on the ChatClient.Builder, and runtime overrides on the request.
 *
 * Defaults apply to every request made by the built client. A request can override them
 * with the same method name without the "default" prefix.
 *
 * <ul>
 *   <li>defaultSystem(String | Resource | Consumer&lt;PromptSystemSpec&gt;)</li>
 *   <li>defaultUser(String | Resource | Consumer&lt;PromptUserSpec&gt;)</li>
 *   <li>defaultOptions(ChatOptions.Builder)</li>
 *   <li>defaultTools(Object...), defaultToolCallbacks(...), defaultToolContext(Map)</li>
 *   <li>defaultTemplateRenderer(TemplateRenderer)</li>
 *   <li>defaultAdvisors(Advisor...), defaultAdvisors(List), defaultAdvisors(Consumer&lt;AdvisorSpec&gt;)</li>
 * </ul>
 *
 * Run:  mvn spring-boot:run -Dspring-boot.run.profiles=fluent-defaults
 */
@Profile("fluent-defaults")
@Component
class FluentDefaultsRunner implements CommandLineRunner {

    private final ChatClient.Builder builder;

    FluentDefaultsRunner(ChatClient.Builder builder) {
        this.builder = builder;
    }

    @Override
    public void run(String... args) {

        // 1) defaultSystem(String) + defaultUser(String): no user() needed per request
        ChatClient jokeBot = this.builder.clone()
                .defaultSystem("You answer in one short sentence.")
                .defaultUser("Tell me a joke about Spring Boot.")
                .build();
        System.out.println("1) defaultUser, no user() call -> " + jokeBot.prompt().call().content());

        // 2) defaultSystem(Resource) + defaultSystem(Consumer) with a placeholder
        ChatClient pirate = this.builder.clone()
                .defaultSystem(new ClassPathResource("prompts/pirate-persona.txt"))
                .build();
        System.out.println("2) defaultSystem(Resource)    -> "
                + pirate.prompt().user("What is a database index?").call().content());

        ChatClient voiced = this.builder.clone()
                .defaultSystem(s -> s.text("You are a friendly chat bot that answers in the voice of a {voice}.")
                        .param("voice", "pirate"))
                .build();
        System.out.println("   defaultSystem(Consumer)    -> "
                + voiced.prompt().user("What is a loop?").call().content());

        // 3) defaultOptions(ChatOptions.Builder) and defaultTemplateRenderer(...)
        ChatClient strict = this.builder.clone()
                .defaultOptions(ChatOptions.builder().temperature(0.0).maxTokens(80))
                .defaultTemplateRenderer(StTemplateRenderer.builder()
                        .startDelimiterToken('<')
                        .endDelimiterToken('>')
                        .build())
                .defaultSystem("You answer in short JSON objects.")
                .build();
        System.out.println("3) defaultOptions + renderer  -> "
                + strict.prompt()
                        .user(u -> u.text("Give the key facts about <topic>.").param("topic", "Java records"))
                        .call().content());

        // 4) defaultTools(...) and defaultToolContext(...)
        ChatClient assistant = this.builder.clone()
                .defaultSystem("Use the tools when they help answer the question.")
                .defaultTools(new FluentOptionsToolsRunner.WeatherTools())
                .defaultToolContext(Map.of("tenantId", "acme"))
                .build();
        System.out.println("4) defaultTools + context     -> "
                + assistant.prompt().user("What is the weather in Berlin?").call().content());

        // 5) defaultAdvisors(...) - logging advisor on every request (see logging level in application-fluent.properties)
        ChatClient logged = this.builder.clone()
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
        System.out.println("5) defaultAdvisors(Advisor)   -> "
                + logged.prompt().user("Name one Java collection.").call().content());

        // 6) Runtime overrides: the request replaces the defaults of the same kind.
        //    system(String) replaces the default system text; options(...) replaces the default options.
        String overridden = voiced.prompt()
                .system("You are a formal professor. Answer in one sentence.")
                .options(ChatOptions.builder().temperature(0.1))
                .user("What is a loop?")
                .call()
                .content();
        System.out.println("6) runtime override           -> " + overridden);
    }
}
