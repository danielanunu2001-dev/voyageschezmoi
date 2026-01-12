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
import com.voyageconnect.booking.StripeWebhookEvent;
import com.voyageconnect.booking.StripeWebhookEventRepository;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Handles booking flow: availability check, decrement seats, persist reservation and charge payment.
 */
@Service
public class BookingServiceImpl implements BookingService {

    private final VoyageRepository voyageRepository;
    private final UserRepository userRepository;
    private final ReservationRepository reservationRepository;
    private final PaymentService paymentService;
    private final StripeWebhookEventRepository stripeWebhookEventRepository;

    public BookingServiceImpl(VoyageRepository voyageRepository, UserRepository userRepository, ReservationRepository reservationRepository, PaymentService paymentService, StripeWebhookEventRepository stripeWebhookEventRepository) {
        this.voyageRepository = voyageRepository;
        this.userRepository = userRepository;
        this.reservationRepository = reservationRepository;
        this.paymentService = paymentService;
        this.stripeWebhookEventRepository = stripeWebhookEventRepository;
    }

    @Override
    @Transactional
    public Reservation reserveVoyage(Long userId, Long voyageId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new BookingException("User not found: " + userId));
        Voyage voyage = voyageRepository.findById(voyageId).orElseThrow(() -> new BookingException("Voyage not found: " + voyageId));

        if (voyage.getSeatsAvailable() == null || voyage.getSeatsAvailable() <= 0) {
            throw new InsufficientAvailabilityException("No seats available for voyage " + voyageId);
        }

        voyage.setSeatsAvailable(voyage.getSeatsAvailable() - 1);
        try {
            voyageRepository.save(voyage);
        } catch (OptimisticLockingFailureException e) {
            throw new BookingException("Concurrent modification detected while reserving voyage " + voyageId, e);
        }

        // mock payment (legacy synchronous charge)
        String tx = paymentService.charge(user.getId().toString(), voyage.getPrice());

        Reservation r = new Reservation();
        r.setUser(user);
        r.setVoyage(voyage);
        r.setStatus("CONFIRMED");
        r.setAmount(voyage.getPrice());
        reservationRepository.save(r);

        // TODO: send confirmation email via NotificationService
        return r;
    }

    @Override
    @Transactional
    public com.voyageconnect.payment.PaymentIntentResponse createReservationPaymentIntent(Long userId, Long voyageId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new BookingException("User not found: " + userId));
        Voyage voyage = voyageRepository.findById(voyageId).orElseThrow(() -> new BookingException("Voyage not found: " + voyageId));

        if (voyage.getSeatsAvailable() == null || voyage.getSeatsAvailable() <= 0) {
            throw new InsufficientAvailabilityException("No seats available for voyage " + voyageId);
        }

        // decrement seats to hold the booking
        voyage.setSeatsAvailable(voyage.getSeatsAvailable() - 1);
        try {
            voyageRepository.save(voyage);
        } catch (OptimisticLockingFailureException e) {
            throw new BookingException("Concurrent modification detected while reserving voyage " + voyageId, e);
        }

        Reservation r = new Reservation();
        r.setUser(user);
        r.setVoyage(voyage);
        r.setStatus("PENDING");
        r.setAmount(voyage.getPrice());
        reservationRepository.save(r);

        // create payment intent with reservation metadata
        Long amountCents = voyage.getPrice().multiply(new java.math.BigDecimal(100)).longValue();
        java.util.Map<String, String> metadata = new java.util.HashMap<>();
        metadata.put("reservationId", String.valueOf(r.getId()));
        metadata.put("userId", String.valueOf(user.getId()));
        metadata.put("voyageId", String.valueOf(voyage.getId()));

        com.voyageconnect.payment.PaymentIntentResponse pir = paymentService.createPaymentIntent(amountCents, "eur", metadata);

        // persist paymentIntent id on reservation
        r.setPaymentIntentId(pir.getPaymentIntentId());
        reservationRepository.save(r);

        // include reservation id in response
        pir.setReservationId(r.getId());
        return pir;
    }

    @Override
    @Transactional
    public void confirmReservationByPaymentIntent(String paymentIntentId) {
        reservationRepository.findByPaymentIntentId(paymentIntentId).ifPresent(reservation -> {
            if ("CONFIRMED".equals(reservation.getStatus())) return;
            reservation.setStatus("CONFIRMED");
            reservationRepository.save(reservation);
            // TODO: send confirmation email
        });
    }

    @Override
    @Transactional
    public void cancelReservationByPaymentIntent(String paymentIntentId) {
        reservationRepository.findByPaymentIntentId(paymentIntentId).ifPresent(reservation -> {
            if ("CANCELLED".equals(reservation.getStatus())) return;
            reservation.setStatus("CANCELLED");
            // restore seats
            Voyage v = reservation.getVoyage();
            v.setSeatsAvailable(v.getSeatsAvailable() + 1);
            voyageRepository.save(v);
            reservationRepository.save(reservation);
            // TODO: notify user
        });
    }

    @Override
    @Transactional
    public void processStripeWebhookEvent(String eventId, String type, String paymentIntentId) {
        if (eventId == null || paymentIntentId == null) return;

        // Idempotency: if we already processed this event, do nothing
        if (stripeWebhookEventRepository.existsById(eventId)) {
            return;
        }

        // handle event types
        if ("payment_intent.succeeded".equals(type)) {
            confirmReservationByPaymentIntent(paymentIntentId);
        } else if ("payment_intent.payment_failed".equals(type)) {
            cancelReservationByPaymentIntent(paymentIntentId);
        } else {
            // unsupported event type, ignore
        }

        // persist processed event record
        StripeWebhookEvent ev = new StripeWebhookEvent(eventId);
        stripeWebhookEventRepository.save(ev);
    }
}