package com.axsos.faheem.services;

import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import tools.jackson.databind.JsonNode;

@Service
public class OpenTriviaService {
    private final RestClient client;
    private final Map<Integer, ArrayDeque<PracticeQuestion>> batches = new HashMap<>();
    private Instant nextRequest = Instant.EPOCH;

    public OpenTriviaService(@Value("${faheem.opentdb.base-url}") String baseUrl) {
        var factory = new JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build());
        factory.setReadTimeout(Duration.ofSeconds(6));
        client = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    public synchronized Optional<PracticeQuestion> next(int category) {
        var batch = batches.computeIfAbsent(category, ignored -> new ArrayDeque<>());
        if (batch.isEmpty() && !Instant.now().isBefore(nextRequest)) {
            nextRequest = Instant.now().plusSeconds(5);
            fetch(category, batch);
        }
        return Optional.ofNullable(batch.pollFirst());
    }

    private void fetch(int category, ArrayDeque<PracticeQuestion> batch) {
        JsonNode data;
        try {
            data = client.get().uri(uri -> uri.path("/api.php").queryParam("amount", 10)
                    .queryParam("category", category).queryParam("type", "multiple")
                    .queryParam("encode", "base64").build()).retrieve().body(JsonNode.class);
        } catch (RestClientException exception) {
            return;
        }
        if (data == null || data.path("response_code").asInt(-1) != 0) return;
        for (JsonNode row : data.path("results")) {
            try {
                String correct = decoded(row, "correct_answer");
                List<String> choices = new ArrayList<>();
                for (JsonNode choice : row.path("incorrect_answers")) choices.add(decode(choice.asText()));
                choices.add(correct);
                if (choices.size() != 4 || choices.stream().distinct().count() != 4) continue;
                Collections.shuffle(choices);
                batch.add(new PracticeQuestion(decoded(row, "question"), choices, choices.indexOf(correct),
                        decoded(row, "category"), null));
            } catch (IllegalArgumentException exception) {
                // Skip an individual malformed question without losing the rest of the batch.
            }
        }
    }

    private String decoded(JsonNode row, String field) {
        return decode(row.path(field).asText());
    }

    private String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }

    // An unverified trivia category earns XP but does not change a specific topic's mastery.
    public record PracticeQuestion(String text, List<String> choices, int correctIndex, String category,
            String explanation, boolean topicAligned) implements java.io.Serializable {
        public PracticeQuestion(String text, List<String> choices, int correctIndex, String category, String explanation) {
            this(text, choices, correctIndex, category, explanation, category == null);
        }
    }
}
