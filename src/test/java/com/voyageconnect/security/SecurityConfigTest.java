package com.voyageconnect.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void postPanier_withoutAuth_shouldRedirectToLoginOrUnauthorized() throws Exception {
        mockMvc.perform(post("/api/panier/add").contentType(MediaType.APPLICATION_JSON).content("{\"voyageId\":1}"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @WithMockUser(username = "client1", roles = {"CLIENT"})
    public void postPanier_withAuth_withoutCsrf_forbidden() throws Exception {
        mockMvc.perform(post("/api/panier/add").contentType(MediaType.APPLICATION_JSON).content("{\"voyageId\":1}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "client1", roles = {"CLIENT"})
    public void postPanier_withAuth_withCsrf_ok() throws Exception {
        mockMvc.perform(post("/api/panier/add").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"voyageId\":1}"))
                .andExpect(status().isOk());
    }
}
