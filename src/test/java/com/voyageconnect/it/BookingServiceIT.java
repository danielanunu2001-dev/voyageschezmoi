package com.voyageconnect.it;

import com.voyageconnect.booking.ReservationRepository;
import com.voyageconnect.booking.service.BookingService;
import com.voyageconnect.user.UserRepository;
import com.voyageconnect.voyage.VoyageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.voyageconnect.voyage.Voyage;
import com.voyageconnect.user.User;
import com.voyageconnect.booking.Reservation;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class BookingServiceIT extends AbstractIntegrationTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private VoyageRepository voyageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    private Voyage voyage;
    private User user;

    @BeforeEach
    void setup() {
        user = userRepository.findByEmail("ituser@example.com").orElseGet(() -> {
            User u = new User();
            u.setUsername("ituser");
            u.setEmail("ituser@example.com");
            u.setPasswordHash("$2a$10$testhashplaceholder"); // not used in this test
            return userRepository.save(u);
        });

        voyage = new Voyage();
        voyage.setTitle("IT Book Voyage");
        voyage.setType("CIRCUIT");
        voyage.setPrice(new BigDecimal("200.00"));
        voyage.setStartDate(LocalDate.of(2026,7,1));
        voyage.setEndDate(LocalDate.of(2026,7,8));
        voyage.setSeatsAvailable(2);
        voyage = voyageRepository.save(voyage);
    }

    @Test
    void reserveVoyage_success() {
        Reservation r = bookingService.reserveVoyage(user.getId(), voyage.getId());
        assertNotNull(r);
        assertEquals("CONFIRMED", r.getStatus());
        Voyage v2 = voyageRepository.findById(voyage.getId()).orElseThrow();
        assertEquals(1, v2.getSeatsAvailable());
    }

    @Test
    void reserveVoyage_insufficient() {
        voyage.setSeatsAvailable(0);
        voyageRepository.save(voyage);
        assertThrows(RuntimeException.class, () -> bookingService.reserveVoyage(user.getId(), voyage.getId()));
    }
}
