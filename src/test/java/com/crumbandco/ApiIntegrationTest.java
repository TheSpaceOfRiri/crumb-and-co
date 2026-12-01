package com.crumbandco;

import com.crumbandco.repository.ContactMessageRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ContactMessageRepository contactMessageRepository;

    @Test
    void productCatalogueReturnsSeededMenu() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(15));
    }

    @Test
    void categoryFilterReturnsOnlyMatchingProducts() throws Exception {
        mockMvc.perform(get("/api/products").param("category", "CAKES"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].name").value("Red Velvet Cake"));
    }

    @Test
    void unknownCategoryReturnsEmptyListForEmptyState() throws Exception {
        mockMvc.perform(get("/api/products").param("category", "PIZZA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void featuredFilterReturnsFeaturedProducts() throws Exception {
        mockMvc.perform(get("/api/products").param("featured", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    void validContactSubmissionIsSavedAndReturnsReference() throws Exception {
        long before = contactMessageRepository.count();
        mockMvc.perform(post("/api/contact")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Test Customer",
                                  "email": "test@example.com",
                                  "phone": "+880 1700-000000",
                                  "subject": "Custom cake enquiry",
                                  "message": "Hello, I would like to order a birthday cake for next week."
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.referenceId").isNumber());
        assertThat(contactMessageRepository.count()).isEqualTo(before + 1);
    }

    @Test
    void invalidContactSubmissionReturnsFieldErrors() throws Exception {
        mockMvc.perform(post("/api/contact")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "",
                                  "email": "not-an-email",
                                  "phone": "",
                                  "subject": "",
                                  "message": "short"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.fullName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.subject").exists())
                .andExpect(jsonPath("$.fieldErrors.message").exists());
    }

    @Test
    void chatWithoutApiKeyReturnsHonestNotConfiguredError() throws Exception {
        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "message": "What are your opening hours?", "history": [] }
                                """))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("not connected")));
    }

    @Test
    void siteConfigExposesPublicBusinessDetails() throws Exception {
        mockMvc.perform(get("/api/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.businessName").value("Crumb & Co."))
                .andExpect(jsonPath("$.whatsappNumber").value("8801700000000"))
                .andExpect(jsonPath("$.mapEmbedUrl").value(org.hamcrest.Matchers.containsString("maps.google.com")));
    }

    @Test
    void cleanPageUrlsForwardToPages() throws Exception {
        mockMvc.perform(get("/menu")).andExpect(status().isOk());
        mockMvc.perform(get("/about")).andExpect(status().isOk());
        mockMvc.perform(get("/contact")).andExpect(status().isOk());
    }
}
