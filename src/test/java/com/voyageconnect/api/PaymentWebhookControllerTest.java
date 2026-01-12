package com.voyageconnect.api;

import com.voyageconnect.booking.Reservation;
import com.voyageconnect.booking.ReservationRepository;
import com.voyageconnect.booking.service.BookingService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

@WebMvcTest(PaymentWebhookController.class)
@AutoConfigureMockMvc(addFilters = false)
class PaymentWebhookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookingService bookingService;

    @MockBean
    private StripeWebhookVerifier stripeWebhookVerifier;

    @Test
    void webhook_payment_intent_succeeded_calls_confirm() throws Exception {
        String payload = "{\"type\":\"payment_intent.succeeded\", \"data\": {\"object\": {\"id\": \"pi_123\"}}}";

        mockMvc.perform(post("/api/payment/webhook").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf()).with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous())
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(status().isOk());

        verify(bookingService, times(1)).processStripeWebhookEvent(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.eq("payment_intent.succeeded"), org.mockito.ArgumentMatchers.eq("pi_123"));
    }

    @Test
    void webhook_payment_intent_failed_calls_cancel() throws Exception {
        String payload = "{\"type\":\"payment_intent.payment_failed\", \"data\": {\"object\": {\"id\": \"pi_999\"}}}";

        mockMvc.perform(post("/api/payment/webhook").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf()).with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous())
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(status().isOk());

        verify(bookingService, times(1)).processStripeWebhookEvent(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.eq("payment_intent.payment_failed"), org.mockito.ArgumentMatchers.eq("pi_999"));
    }
}