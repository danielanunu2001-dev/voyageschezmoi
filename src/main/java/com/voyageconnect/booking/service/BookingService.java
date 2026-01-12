package com.voyageconnect.booking.service;

import com.voyageconnect.booking.Reservation;
import com.voyageconnect.payment.PaymentIntentResponse;

public interface BookingService {
    Reservation reserveVoyage(Long userId, Long voyageId);

    /**
     * Create a pending reservation and a payment intent for client confirmation.
     * Returns PaymentIntentResponse which contains clientSecret and reservationId.
     */
    PaymentIntentResponse createReservationPaymentIntent(Long userId, Long voyageId);

    void confirmReservationByPaymentIntent(String paymentIntentId);

    void cancelReservationByPaymentIntent(String paymentIntentId);

    /**
     * Process a Stripe webhook event in an idempotent manner.
     * If the event id was already processed this should be a no-op.
     */
    void processStripeWebhookEvent(String eventId, String type, String paymentIntentId);
}