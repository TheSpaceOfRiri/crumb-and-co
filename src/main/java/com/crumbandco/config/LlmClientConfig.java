package com.crumbandco.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/** HTTP client used for CrumbBot's LLM calls, with bounded timeouts. */
@Configuration
public class LlmClientConfig {

    @Bean
    public RestClient llmRestClient() {
        // Bounded timeouts: a slow LLM provider must fail gracefully with a
        // friendly error instead of hanging the customer's chat request.
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(10));
        requestFactory.setReadTimeout(Duration.ofSeconds(30));
        return RestClient.builder().requestFactory(requestFactory).build();
    }
}
