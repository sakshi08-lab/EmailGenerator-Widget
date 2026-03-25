package com.EmailAssistant.EmailAssistant;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.util.retry.Retry;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.List;
import java.util.Map;
@Service
public class EmailResponceService {


    private String apiUrl= "https://api.groq.com/openai/v1/chat/completions";


    private String apiKey = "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";


    private String model="llama-3.1-8b-instant";

    private final WebClient webClient;

    public EmailResponceService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    public String generateEmail(Email email) {

        String prompt = buildPrompt(email);

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of(
                                "role", "user",
                                "content", prompt
                        )
                )
        );

        String response = webClient.post()
                .uri(apiUrl)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .retryWhen(
                        Retry.fixedDelay(3, Duration.ofSeconds(2))
                                .filter(ex -> ex instanceof WebClientResponseException.TooManyRequests)
                )
                .block();

        return extractReply(response);
    }

    private String extractReply(String response) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode json = mapper.readTree(response);

            return json
                    .path("choices")
                    .get(0)
                    .path("message")
                    .path("content")
                    .asText();

        } catch (Exception e) {
            return "Parsing error: " + e.getMessage();
        }
    }

    private String buildPrompt(Email email) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Generate a professional reply to this email. Do NOT include a subject.\n");

        if (email.getTone() != null && !email.getTone().isEmpty()) {
            prompt.append("Tone: ").append(email.getTone()).append("\n");
        }

        prompt.append("Email content:\n").append(email.getText());
        return prompt.toString();
    }
}

