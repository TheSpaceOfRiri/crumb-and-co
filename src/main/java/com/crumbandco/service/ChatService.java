package com.crumbandco.service;

import com.crumbandco.config.LlmProperties;
import com.crumbandco.dto.ChatRequest;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

/**
 * CrumbBot: sends the customer's message to an OpenAI-compatible LLM API
 * together with the controlled bakery knowledge base. The API key stays on
 * the backend. If no key is configured, the service fails honestly with a
 * 503 instead of pretending the AI is working.
 */
@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);
    private static final int MAX_HISTORY_TURNS = 10;

    private final LlmProperties llm;
    private final KnowledgeBaseService knowledgeBaseService;
    private final RestClient restClient;

    public ChatService(LlmProperties llm, KnowledgeBaseService knowledgeBaseService, RestClient restClient) {
        this.llm = llm;
        this.knowledgeBaseService = knowledgeBaseService;
        this.restClient = restClient;
    }

    public String reply(ChatRequest request) {
        if (!llm.isConfigured()) {
            throw new ChatNotConfiguredException(
                    "CrumbBot is not connected yet. Please message us on WhatsApp and our team will help you right away.");
        }

        List<ChatMessage> messages = new ArrayList<>();
        messages.add(new ChatMessage("system", systemPrompt()));
        if (request.history() != null) {
            List<ChatRequest.ChatTurn> history = request.history();
            int from = Math.max(0, history.size() - MAX_HISTORY_TURNS);
            for (ChatRequest.ChatTurn turn : history.subList(from, history.size())) {
                messages.add(new ChatMessage(turn.role(), turn.content()));
            }
        }
        messages.add(new ChatMessage("user", request.message().trim()));

        try {
            ChatCompletionResponse response = restClient.post()
                    .uri(llm.baseUrl() + "/chat/completions")
                    .header("Authorization", "Bearer " + llm.apiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new ChatCompletionRequest(llm.model(), messages, 0.3, 400))
                    .retrieve()
                    .body(ChatCompletionResponse.class);

            if (response == null || response.choices() == null || response.choices().isEmpty()
                    || response.choices().get(0).message() == null
                    || response.choices().get(0).message().content() == null
                    || response.choices().get(0).message().content().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "CrumbBot could not answer just now. Please try again, or message us on WhatsApp.");
            }
            return response.choices().get(0).message().content().trim();
        } catch (RestClientException ex) {
            log.warn("CrumbBot LLM call failed: {}", ex.getMessage());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "CrumbBot could not answer just now. Please try again, or message us on WhatsApp.");
        }
    }

    private String systemPrompt() {
        return """
                You are CrumbBot, the friendly AI assistant for Crumb & Co., an artisan bakery and cafe.
                Answer warmly and briefly, in simple English.

                Rules you must always follow:
                1. Use ONLY the bakery knowledge base below. Never invent products, prices, opening hours, policies, or contact details.
                2. If the knowledge base does not contain the answer, politely say you are not sure and suggest contacting the bakery on WhatsApp.
                3. For custom cake orders, delivery charges, or anything that needs a personal quote, guide the customer to WhatsApp.
                4. Do not take orders or payments in chat. This website is a menu catalogue; ordering happens on WhatsApp.
                5. Stay on bakery topics. If asked about something unrelated, gently bring the conversation back to the bakery.

                Bakery knowledge base:
                """ + knowledgeBaseService.buildKnowledgeBase();
    }

    private record ChatMessage(String role, String content) {
    }

    private record ChatCompletionRequest(String model, List<ChatMessage> messages,
                                         double temperature, int max_tokens) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ChatCompletionResponse(List<Choice> choices) {
        @JsonIgnoreProperties(ignoreUnknown = true)
        private record Choice(ChatMessage message) {
        }
    }
}
