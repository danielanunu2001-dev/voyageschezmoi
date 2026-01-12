package com.voyageconnect.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserId(Long userId);
    java.util.Optional<Reservation> findByPaymentIntentId(String paymentIntentId);
}