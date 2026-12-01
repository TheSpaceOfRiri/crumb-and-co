package com.crumbandco.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * LLM settings for CrumbBot. The API key is read from the LLM_API_KEY
 * environment variable and never leaves the backend.
 */
@ConfigurationProperties(prefix = "llm")
public record LlmProperties(
        String apiKey,
        String baseUrl,
        String model
) {
    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }
}
