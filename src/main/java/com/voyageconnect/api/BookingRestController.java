package com.voyageconnect.api;

import com.voyageconnect.api.dto.CheckoutRequest;
import com.voyageconnect.api.dto.ReservationDto;
import com.voyageconnect.booking.Reservation;
import com.voyageconnect.booking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/booking")
public class BookingRestController {

    private final BookingService bookingService;

    public BookingRestController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(@Valid @RequestBody CheckoutRequest req) {
        List<Long> ids = req.getVoyageIds();
        List<com.voyageconnect.payment.PaymentIntentResponse> intents = ids.stream()
                .map(vId -> bookingService.createReservationPaymentIntent(req.getUserId(), vId))
                .collect(Collectors.toList());

        return ResponseEntity.ok(intents);
    }

    @PostMapping("/confirm")
    public ResponseEntity<?> confirmPayment(@Valid @RequestBody java.util.Map<String,String> body) {
        String paymentIntentId = body.get("paymentIntentId");
        if (paymentIntentId == null) return ResponseEntity.badRequest().body("paymentIntentId required");
        bookingService.confirmReservationByPaymentIntent(paymentIntentId);
        return ResponseEntity.ok().build();
    }
}
