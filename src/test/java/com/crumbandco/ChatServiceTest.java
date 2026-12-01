package com.crumbandco;

import com.crumbandco.config.LlmProperties;
import com.crumbandco.dto.ChatRequest;
import com.crumbandco.service.ChatNotConfiguredException;
import com.crumbandco.service.ChatService;
import com.crumbandco.service.KnowledgeBaseService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * Verifies CrumbBot's LLM integration against a mock OpenAI-compatible
 * endpoint: the request carries the API key and the bakery knowledge base,
 * and the provider's reply is returned to the customer.
 */
class ChatServiceTest {

    private final KnowledgeBaseService knowledgeBase = mock(KnowledgeBaseService.class);

    private ChatService serviceWithKey(RestClient client) {
        when(knowledgeBase.buildKnowledgeBase())
                .thenReturn("Menu: Sourdough Bread | Breads | ৳320 | Available");
        return new ChatService(
                new LlmProperties("test-key", "http://llm.test/v1", "test-model"),
                knowledgeBase, client);
    }

    @Test
    void sendsKnowledgeBaseAndReturnsProviderReply() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://llm.test/v1/chat/completions"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer test-key"))
                .andExpect(content().string(containsString("Sourdough Bread")))
                .andExpect(content().string(containsString("How much is the sourdough?")))
                .andRespond(withSuccess("""
                        {"choices":[{"message":{"role":"assistant","content":"Our sourdough bread is ৳320."}}]}
                        """, MediaType.APPLICATION_JSON));

        String reply = serviceWithKey(builder.build())
                .reply(new ChatRequest("How much is the sourdough?", List.of()));

        assertThat(reply).isEqualTo("Our sourdough bread is ৳320.");
        server.verify();
    }

    @Test
    void providerFailureBecomesFriendlyBadGateway() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://llm.test/v1/chat/completions"))
                .andRespond(withServerError());

        assertThatThrownBy(() -> serviceWithKey(builder.build())
                .reply(new ChatRequest("Hello", List.of())))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("could not answer");
        server.verify();
    }

    @Test
    void missingApiKeyFailsHonestly() {
        ChatService service = new ChatService(
                new LlmProperties("", "http://llm.test/v1", "test-model"),
                knowledgeBase, RestClient.create());
        assertThatThrownBy(() -> service.reply(new ChatRequest("Hello", List.of())))
                .isInstanceOf(ChatNotConfiguredException.class)
                .hasMessageContaining("not connected");
    }
}
