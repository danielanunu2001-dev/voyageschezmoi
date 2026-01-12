package com.voyageconnect.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.voyageconnect.booking.Reservation;
import com.voyageconnect.booking.service.BookingService;
import com.voyageconnect.user.User;
import com.voyageconnect.voyage.Voyage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = BookingRestController.class)
class BookingRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookingService bookingService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @org.springframework.security.test.context.support.WithMockUser(roles = {"CLIENT"})
    void checkout_singleVoyage_returnsReservation() throws Exception {
        Reservation r = new Reservation();
        r.setId(10L);
        User u = new User(); u.setId(1L);
        r.setUser(u);
        Voyage v = new Voyage(); v.setId(2L);
        v.setPrice(new BigDecimal("100.00"));
        r.setVoyage(v);
        r.setStatus("CONFIRMED");
        r.setAmount(v.getPrice());

        when(bookingService.createReservationPaymentIntent(anyLong(), anyLong())).thenReturn(new com.voyageconnect.payment.PaymentIntentResponse("cs_123","pi_123",10000L,10L));

        String payload = "{\"userId\":1,\"voyageIds\":[2]}";

        mockMvc.perform(post("/api/booking/checkout").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].paymentIntentId").value("pi_123"));
    }
}
