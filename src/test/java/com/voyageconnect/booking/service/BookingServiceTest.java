package com.voyageconnect.booking.service;

import com.voyageconnect.booking.Reservation;
import com.voyageconnect.booking.ReservationRepository;
import com.voyageconnect.common.exception.BookingException;
import com.voyageconnect.common.exception.InsufficientAvailabilityException;
import com.voyageconnect.payment.PaymentService;
import com.voyageconnect.user.User;
import com.voyageconnect.user.UserRepository;
import com.voyageconnect.voyage.Voyage;
import com.voyageconnect.voyage.VoyageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.OptimisticLockingFailureException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookingServiceTest {

    private VoyageRepository voyageRepository;
    private UserRepository userRepository;
    private ReservationRepository reservationRepository;
    private PaymentService paymentService;
    private BookingServiceImpl bookingService;
    private com.voyageconnect.booking.StripeWebhookEventRepository stripeWebhookEventRepository;

    @BeforeEach
    void setUp() {
        voyageRepository = mock(VoyageRepository.class);
        userRepository = mock(UserRepository.class);
        reservationRepository = mock(ReservationRepository.class);
        paymentService = mock(PaymentService.class);
        stripeWebhookEventRepository = mock(com.voyageconnect.booking.StripeWebhookEventRepository.class);
        bookingService = new BookingServiceImpl(voyageRepository, userRepository, reservationRepository, paymentService, stripeWebhookEventRepository);
    }

    @Test
    void reserveVoyage_success() {
        User u = new User(); u.setId(1L);
        Voyage v = new Voyage(); v.setId(2L); v.setSeatsAvailable(2); v.setPrice(new BigDecimal("100.00"));

        when(userRepository.findById(1L)).thenReturn(Optional.of(u));
        when(voyageRepository.findById(2L)).thenReturn(Optional.of(v));
        when(paymentService.charge(anyString(), any())).thenReturn("MOCK-123");

        Reservation r = bookingService.reserveVoyage(1L, 2L);
        assertNotNull(r);
        assertEquals("CONFIRMED", r.getStatus());
        verify(voyageRepository, times(1)).save(v);
        verify(reservationRepository, times(1)).save(any());

        // test createReservationPaymentIntent
        when(paymentService.createPaymentIntent(anyLong(), anyString(), anyMap())).thenReturn(new com.voyageconnect.payment.PaymentIntentResponse("cs_123", "pi_123", 10000L, 42L));
        com.voyageconnect.payment.PaymentIntentResponse pir = bookingService.createReservationPaymentIntent(1L, 2L);
        assertNotNull(pir);
        assertEquals("pi_123", pir.getPaymentIntentId());
        verify(reservationRepository, times(3)).save(any());
    }

    @Test
    void reserveVoyage_noSeats() {
        User u = new User(); u.setId(1L);
        Voyage v = new Voyage(); v.setId(2L); v.setSeatsAvailable(0); v.setPrice(new BigDecimal("100.00"));

        when(userRepository.findById(1L)).thenReturn(Optional.of(u));
        when(voyageRepository.findById(2L)).thenReturn(Optional.of(v));

        assertThrows(InsufficientAvailabilityException.class, () -> bookingService.reserveVoyage(1L, 2L));
    }

    @Test
    void reserveVoyage_optimisticLock() {
        User u = new User(); u.setId(1L);
        Voyage v = new Voyage(); v.setId(2L); v.setSeatsAvailable(1); v.setPrice(new BigDecimal("100.00"));

        when(userRepository.findById(1L)).thenReturn(Optional.of(u));
        when(voyageRepository.findById(2L)).thenReturn(Optional.of(v));
        when(voyageRepository.save(v)).thenThrow(new OptimisticLockingFailureException("conflict"));

        assertThrows(BookingException.class, () -> bookingService.reserveVoyage(1L, 2L));
    }
}