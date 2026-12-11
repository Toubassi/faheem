package com.axsos.faheem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import com.axsos.faheem.services.GeminiClient;
import com.axsos.faheem.services.AiText;
import com.sun.net.httpserver.HttpServer;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class GeminiClientTest {
    @Test
    void displaysWorkedExamplesWithoutMarkdownOrLatexDelimiters() {
        assertEquals("""
                Step 1: Identify what you know.
                • Frequency (f) = 500 Hz
                • Wavelength (λ) = 0.68 m
                • v = 500 × 0.68
                """.strip(), AiText.readable("""
                **Step 1: Identify what you know.**
                *   Frequency ($f$) = 500 Hz
                *   Wavelength ($\\lambda$) = 0.68 m
                *   $v = 500 \\times 0.68$
                """));
        assertEquals("Costs $5 or $10. Formula: (a + b)/(c).", AiText.readable(
                "Costs $5 or $10. Formula: $\\frac{a + b}{c}$."));
    }

    @Test
    void retriesOnceAfterGeminiReturns503() throws Exception {
        var requests = new AtomicInteger();
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1beta/models/gemini-3.5-flash-lite:generateContent", exchange -> {
            try (exchange) {
                exchange.getRequestBody().readAllBytes();
                // Simulate Gemini recovering after one temporary outage.
                if (requests.incrementAndGet() == 1) {
                    exchange.sendResponseHeaders(503, -1);
                    return;
                }
                byte[] response = """
                        {"candidates":[{"finishReason":"STOP","content":{"parts":[{"text":"OK"}]}}]}
                        """.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, response.length);
                exchange.getResponseBody().write(response);
            }
        });
        server.start();
        try {
            var client = new GeminiClient("test-key", "http://127.0.0.1:" + server.getAddress().getPort() + "/v1beta");
            assertEquals("OK", client.respond("Help the student.", List.of(GeminiClient.Content.user("Hello")), 256));
            assertEquals(2, requests.get());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void usesNativeGeminiEndpointAndSendsInlineCurriculum() throws Exception {
        // Capture the actual HTTP request without contacting Google or using a real key.
        var requestBody = new AtomicReference<JsonNode>();
        var headers = new AtomicReference<com.sun.net.httpserver.Headers>();
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1beta/models/gemini-3.5-flash-lite:generateContent", exchange -> {
            try (exchange) {
                headers.set(exchange.getRequestHeaders());
                requestBody.set(JsonMapper.builder().build().readTree(exchange.getRequestBody()));
                byte[] response = """
                        {"candidates":[{"finishReason":"STOP","content":{"parts":[
                          {"thought":true,"text":"hidden"},{"text":"[]"}
                        ]}}]}
                        """.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, response.length);
                exchange.getResponseBody().write(response);
            }
        });
        server.start();
        try {
            var client = new GeminiClient("test-key", "http://127.0.0.1:" + server.getAddress().getPort() + "/v1beta");
            var prompt = new GeminiClient.Content("user", List.of(GeminiClient.text("Make questions."),
                    Map.of("inlineData", Map.of("mimeType", "application/pdf", "data", "ZmlsZQ=="))));

            // Verify the model response and the native format for authentication, documents, and JSON.
            assertEquals("[]", client.respondJson("Use the teaching material.", List.of(prompt), 256));
            assertEquals("test-key", headers.get().getFirst("x-goog-api-key"));
            assertNull(headers.get().getFirst("Authorization"));
            assertEquals("application/json", requestBody.get().at("/generationConfig/responseMimeType").asText());
            assertEquals("application/pdf", requestBody.get().at("/contents/0/parts/1/inlineData/mimeType").asText());
            assertEquals("Use the teaching material.", requestBody.get().at("/systemInstruction/parts/0/text").asText());
        } finally {
            server.stop(0);
        }
    }
}
