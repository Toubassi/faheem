package com.axsos.faheem.services;

import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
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
    private final ArrayDeque<TriviaQuestion> batch = new ArrayDeque<>();
    private Instant nextRequest = Instant.EPOCH;

    public OpenTriviaService(@Value("${faheem.opentdb.base-url}") String baseUrl) {
        var factory = new JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build());
        factory.setReadTimeout(Duration.ofSeconds(6));
        client = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    public synchronized Optional<TriviaQuestion> next() {
        if (batch.isEmpty() && !Instant.now().isBefore(nextRequest)) {
            nextRequest = Instant.now().plusSeconds(5);
            fetch();
        }
        return Optional.ofNullable(batch.pollFirst());
    }

    private void fetch() {
        JsonNode data;
        try {
            data = client.get().uri(uri -> uri.path("/api.php").queryParam("amount", 10)
                    .queryParam("type", "multiple")
                    .queryParam("encode", "base64").build()).retrieve().body(JsonNode.class);
        } catch (RestClientException exception) {
            return;
        }
        if (data == null || data.path("response_code").asInt(-1) != 0) return;
        for (JsonNode row : data.path("results")) {
            try {
                String prompt = decoded(row, "question").strip();
                String correct = decoded(row, "correct_answer").strip();
                List<String> choices = new ArrayList<>();
                for (JsonNode choice : row.path("incorrect_answers")) choices.add(decode(choice.asText()).strip());
                choices.add(correct);
                if (prompt.isEmpty() || prompt.length() > 2000 || choices.size() != 4
                        || choices.stream().anyMatch(choice -> choice.isEmpty() || choice.length() > 1000)
                        || choices.stream().distinct().count() != 4) continue;
                Collections.shuffle(choices);
                batch.add(new TriviaQuestion(prompt, List.copyOf(choices), choices.indexOf(correct)));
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

    public record TriviaQuestion(String prompt, List<String> choices, int correctIndex) {}
}
