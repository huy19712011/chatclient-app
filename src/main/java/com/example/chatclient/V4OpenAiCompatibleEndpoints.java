package com.example.chatclient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/**
 * VARIANT 4 - Multiple OpenAI-compatible API endpoints
 *
 * Build several OpenAiChatModel instances programmatically (different base URL, key,
 * model, temperature) and wrap each in its own ChatClient. Useful for comparing or
 * mixing providers that speak the OpenAI protocol (Groq, OpenAI, etc.).
 *
 * Env vars:  GROQ_API_KEY, OPENAI_API_KEY
 * Run:       --spring.profiles.active=v4
 *
 * Note: ChatClient.builder(model) bypasses the auto-configured builder, so
 * observability and ChatClientBuilderCustomizer beans do not apply here (see V3).
 */
@Profile("v4")
@Service
class MultiEndpointService implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(MultiEndpointService.class);

    @Override
    public void run(String... args) {
        try {
            OpenAiChatModel groqModel = OpenAiChatModel.builder()
                    .options(OpenAiChatOptions.builder()
                            .baseUrl("https://api.groq.com/openai/v1")
                            .apiKey(System.getenv("GROQ_API_KEY"))
                            .model("llama3-70b-8192")   // example model name - use one your account offers
                            .temperature(0.5)
                            .build())
                    .build();

            OpenAiChatModel gpt4Model = OpenAiChatModel.builder()
                    .options(OpenAiChatOptions.builder()
                            .baseUrl("https://api.openai.com")
                            .apiKey(System.getenv("OPENAI_API_KEY"))
                            .model("gpt-4")             // example model name - use one your account offers
                            .temperature(0.7)
                            .build())
                    .build();

            String prompt = "What is the capital of France?";

            String groqResponse = ChatClient.builder(groqModel).build().prompt(prompt).call().content();
            String gpt4Response = ChatClient.builder(gpt4Model).build().prompt(prompt).call().content();

            logger.info("Groq (Llama3) response: {}", groqResponse);
            logger.info("OpenAI GPT-4 response: {}", gpt4Response);
        }
        catch (Exception e) {
            logger.error("Error in multi-client flow", e);
        }
    }
}
