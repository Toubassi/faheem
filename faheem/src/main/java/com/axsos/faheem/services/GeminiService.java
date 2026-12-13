package com.axsos.faheem.services;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.databind.JsonNode;

@Service
public class GeminiService {
    private static final String MODEL = "gemini-3.5-flash-lite";
    private final RestClient client;
    private final String apiKey;

    public GeminiService(@Value("${faheem.gemini.api-key:}") String apiKey,
            @Value("${faheem.gemini.base-url}") String baseUrl) {
        this.apiKey = apiKey.strip();
        var factory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build());
        factory.setReadTimeout(Duration.ofSeconds(90));
        this.client = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    public boolean configured() {
        return !apiKey.isBlank();
    }

    public String respond(String instructions, List<Content> contents, int maxTokens) {
        return AiTextService.readable(request(instructions + "\n" + AiTextService.FORMAT, contents, maxTokens, "text/plain"));
    }

    public String respondJson(String instructions, List<Content> contents, int maxTokens) {
        return request(instructions, contents, maxTokens, "application/json");
    }

    // Use the native Gemini API for all text, chat, and curriculum requests.
    private String request(String instructions, List<Content> contents, int maxTokens, String mimeType) {
        if (!configured()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Gemini is not configured on this server.");
        }
        try {
            var body = Map.of("systemInstruction", Map.of("parts", List.of(text(instructions))),
                    "contents", contents, "generationConfig", Map.of("maxOutputTokens", maxTokens,
                            "responseMimeType", mimeType));
            return completeText(generateWithRetry(body));
        } catch (RestClientResponseException exception) {
            // Keep provider response bodies and API credentials out of user-facing errors.
            switch (exception.getStatusCode().value()) {
                case 401, 403 -> throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "Gemini denied access. Check the server key and its project's Gemini API permissions.");
                case 429 -> throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "Gemini quota or rate limit reached. Check the project's limits and try again later.");
                case 503 -> throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "Gemini is temporarily unavailable. Try again later.");
                default -> throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "Gemini could not complete the request.");
            }
        } catch (RestClientException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Faheem could not reach Gemini. Try again later.");
        }
    }

    // Retry one temporary outage, or leave the retry to the user if Google asks for a delay.
    private JsonNode generateWithRetry(Map<String, Object> body) {
        try {
            return generate(body);
        } catch (HttpServerErrorException.ServiceUnavailable exception) {
            HttpHeaders headers = exception.getResponseHeaders();
            if (headers != null && headers.getFirst(HttpHeaders.RETRY_AFTER) != null) throw exception;
            try {
                Thread.sleep(ThreadLocalRandom.current().nextLong(1000, 1250));
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw exception;
            }
            return generate(body);
        }
    }

    private JsonNode generate(Map<String, Object> body) {
        return client.post().uri("/models/" + MODEL + ":generateContent")
                .header("x-goog-api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve().body(JsonNode.class);
    }

    // Ignore internal reasoning and discard incomplete or blocked output.
    private String completeText(JsonNode response) {
        if (response != null) {
            JsonNode candidate = response.path("candidates").path(0);
            if ("STOP".equals(candidate.path("finishReason").asText())) {
                StringBuilder answer = new StringBuilder();
                for (JsonNode part : candidate.path("content").path("parts")) {
                    if (!part.path("thought").asBoolean(false) && part.path("text").isTextual()) {
                        answer.append(part.path("text").asText());
                    }
                }
                if (!answer.toString().isBlank()) return answer.toString().strip();
            }
        }
        throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Gemini did not return a complete response. Try again.");
    }

    public static Map<String, Object> text(String value) {
        return Map.of("text", value);
    }

    public record Content(String role, List<Map<String, Object>> parts) {
        public static Content user(String value) { return new Content("user", List.of(text(value))); }
        public static Content model(String value) { return new Content("model", List.of(text(value))); }
    }
}
