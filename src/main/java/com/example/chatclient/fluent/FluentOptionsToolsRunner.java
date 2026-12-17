package com.example.chatclient.fluent;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * FLUENT API - per-request options and tools.
 *
 * <ul>
 *   <li>{@code options(ChatOptions.Builder)}      - portable options (temperature, maxTokens, ...)</li>
 *   <li>{@code options(OpenAiChatOptions.Builder)} - model-specific options (model, ...)</li>
 *   <li>{@code tools(Object...)}                  - objects with @Tool methods</li>
 *   <li>ToolCallback / ToolCallbackProvider       - also accepted by tools(...)</li>
 *   <li>{@code toolContext(Map)}                  - request-scoped data passed to tool methods</li>
 * </ul>
 *
 * Run:  mvn spring-boot:run -Dspring-boot.run.profiles=fluent-options
 */
@Profile("fluent-options")
@Component
class FluentOptionsToolsRunner implements CommandLineRunner {

    private final ChatClient chatClient;

    FluentOptionsToolsRunner(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @Override
    public void run(String... args) {

        // 1) options(ChatOptions.Builder) - portable options, valid for any ChatModel
        String o1 = this.chatClient.prompt()
                .options(ChatOptions.builder().temperature(0.0).maxTokens(60))
                .user("Write a haiku about the JVM.")
                .call()
                .content();
        System.out.println("1) options(ChatOptions)        -> " + o1);

        // 2) options(OpenAiChatOptions.Builder) - model-specific options
        String o2 = this.chatClient.prompt()
                .options(OpenAiChatOptions.builder()
                        .model("gpt-4o-mini")
                        .temperature(0.9)
                        .topP(0.95))
                .user("Write a haiku about the JVM.")
                .call()
                .content();
        System.out.println("2) options(OpenAiChatOptions)  -> " + o2);

        // 3) tools(Object...) - a POJO with @Tool methods
        String t1 = this.chatClient.prompt()
                .tools(new WeatherTools())
                .user("What is the weather in Lisbon right now?")
                .call()
                .content();
        System.out.println("3) tools(Object...)            -> " + t1);

        // 4) tools(...) with several objects
        String t2 = this.chatClient.prompt()
                .tools(new WeatherTools(), new ClockTools())
                .user("What is the weather in Tokyo, and what time is it in UTC?")
                .call()
                .content();
        System.out.println("4) tools(a, b)                 -> " + t2);

        // 5) tools(...) also accepts ToolCallbackProvider / ToolCallback instances.
        //    (toolCallbacks(...) is deprecated since 2.0.0 in favor of tools(...).)
        String t3 = this.chatClient.prompt()
                .tools(MethodToolCallbackProvider.builder()
                        .toolObjects(new WeatherTools())
                        .build())
                .user("What is the weather in Paris?")
                .call()
                .content();
        System.out.println("5) toolCallbacks(provider)     -> " + t3);

        // 6) toolContext(Map) + a tool method that receives ToolContext
        String t4 = this.chatClient.prompt()
                .tools(new OrderTools())
                .toolContext(Map.of("tenantId", "acme"))
                .user("List my recent orders.")
                .call()
                .content();
        System.out.println("6) toolContext(Map)           -> " + t4);
    }

    /** Tools with a parameter described for the model. */
    public static class WeatherTools {

        @Tool(description = "Get the current weather for a city")
        public String currentWeather(@ToolParam(description = "City name, for example Lisbon") String city) {
            return "It is 21 degrees and sunny in " + city + " (demo data).";
        }
    }

    /** A tool without parameters. */
    public static class ClockTools {

        @Tool(description = "Get the current time in UTC")
        public String currentTimeUtc() {
            return java.time.Instant.now().toString();
        }
    }

    /** A tool that reads the request-scoped context passed with toolContext(...). */
    public static class OrderTools {

        @Tool(description = "List the recent orders of the current tenant")
        public String recentOrders(ToolContext toolContext) {
            Object tenant = toolContext.getContext().get("tenantId");
            return "Recent orders for tenant " + tenant + ": #1001 (shipped), #1002 (pending) (demo data).";
        }
    }
}
