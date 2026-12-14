package com.codereview.github.service;

import com.codereview.github.dto.GitHubWebhookEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Service for verifying and processing incoming GitHub webhook events.
 */
@Service
public class GitHubWebhookService {

    private static final Logger logger = LoggerFactory.getLogger(GitHubWebhookService.class);
    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final String SIGNATURE_PREFIX = "sha256=";

    private final ObjectMapper objectMapper;
    private final String webhookSecret;

    public GitHubWebhookService(
            ObjectMapper objectMapper,
            @Value("${github.webhook.secret:}") String webhookSecret) {
        this.objectMapper = objectMapper;
        this.webhookSecret = webhookSecret;
    }

    /**
     * Verifies the webhook signature and processes the event payload.
     *
     * @param eventType the GitHub event type header (e.g., "pull_request", "push")
     * @param signature the X-Hub-Signature-256 header value
     * @param payload   the raw JSON webhook payload
     */
    public void processWebhook(String eventType, String signature, String payload) {
        if (!verifySignature(payload, signature)) {
            throw new SecurityException("Invalid GitHub webhook signature");
        }

        try {
            GitHubWebhookEvent event = objectMapper.readValue(payload, GitHubWebhookEvent.class);
            String repoName = event.getRepository() != null ? event.getRepository().getFullName() : "unknown";
            logger.info("Processed GitHub '{}' event (action='{}') for repository '{}'",
                    eventType, event.getAction(), repoName);
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to parse GitHub webhook payload", e);
        }
    }

    /**
     * Verifies the HMAC-SHA256 signature against the configured webhook secret.
     */
    public boolean verifySignature(String payload, String signature) {
        if (webhookSecret == null || webhookSecret.isBlank()) {
            logger.warn("GitHub webhook secret is not configured; skipping signature verification");
            return true;
        }
        if (signature == null || !signature.startsWith(SIGNATURE_PREFIX)) {
            return false;
        }
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            SecretKeySpec keySpec = new SecretKeySpec(webhookSecret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256);
            mac.init(keySpec);
            byte[] expectedHash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            String expectedSignature = SIGNATURE_PREFIX + HexFormat.of().formatHex(expectedHash);
            return MessageDigest.isEqual(
                    expectedSignature.getBytes(StandardCharsets.UTF_8),
                    signature.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            logger.error("Error verifying webhook signature", e);
            return false;
        }
    }
}
