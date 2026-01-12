package com.voyageconnect.booking;

import com.voyageconnect.booking.service.BookingService;
import com.voyageconnect.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class BookingServiceWebhookIdempotenceTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private StripeWebhookEventRepository stripeWebhookEventRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    @Transactional
    void processing_same_event_twice_has_single_effect() {
        // create a user to satisfy non-null constraint
        com.voyageconnect.user.User user = new com.voyageconnect.user.User();
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPasswordHash("x");
        userRepository.save(user);

        // create a reservation with a paymentIntent
        Reservation r = new Reservation();
        r.setStatus("PENDING");
        r.setAmount(new java.math.BigDecimal("100.00"));
        r.setPaymentIntentId("pi_test_1");
        r.setUser(user);
        reservationRepository.save(r);

        // First processing should confirm
        bookingService.processStripeWebhookEvent("evt_1", "payment_intent.succeeded", "pi_test_1");

        Reservation after = reservationRepository.findById(r.getId()).orElseThrow();
        assertThat(after.getStatus()).isEqualTo("CONFIRMED");
        assertThat(stripeWebhookEventRepository.existsById("evt_1")).isTrue();

        // Second processing should be no-op
        bookingService.processStripeWebhookEvent("evt_1", "payment_intent.succeeded", "pi_test_1");

        // ensure still one processed event
        assertThat(stripeWebhookEventRepository.findAll()).hasSize(1);

        Reservation after2 = reservationRepository.findById(r.getId()).orElseThrow();
        assertThat(after2.getStatus()).isEqualTo("CONFIRMED");
    }
}
