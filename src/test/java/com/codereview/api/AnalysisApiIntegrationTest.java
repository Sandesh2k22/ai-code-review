package com.codereview.api;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Full-stack test: real HTTP, real service, real engine. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AnalysisApiIntegrationTest {

    @Autowired
    private TestRestTemplate rest;

    @Test
    void analyzeEndpointReturnsStructuredReport() {
        String source = "class Demo { void run(){"
                + " String password = \"s3cr3t\";"
                + " for(int i=0;i<10;i++){ for(int j=0;j<10;j++){ System.out.println(i+j); } } } }";

        ResponseEntity<JsonNode> response = rest.postForEntity(
                "/api/v1/analyze",
                Map.of("fileName", "Demo.java", "source", source),
                JsonNode.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        JsonNode body = response.getBody();
        assertTrue(body.get("totalIssues").asInt() >= 2, "expected multiple issues");
        assertTrue(body.get("issues").toString().contains("HARDCODED_SECRET"));
        assertTrue(body.get("issues").toString().contains("NESTED_LOOP"));
    }

    @Test
    void invalidSourceReturns400() {
        ResponseEntity<JsonNode> response = rest.postForEntity(
                "/api/v1/analyze",
                Map.of("source", "class Broken { this is not valid "),
                JsonNode.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void healthEndpointIsUp() {
        ResponseEntity<JsonNode> response = rest.getForEntity("/actuator/health", JsonNode.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("UP", response.getBody().get("status").asText());
    }
}
