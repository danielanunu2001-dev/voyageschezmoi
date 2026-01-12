package com.voyageconnect.it;

import com.voyageconnect.booking.ReservationRepository;
import com.voyageconnect.booking.service.BookingService;
import com.voyageconnect.user.UserRepository;
import com.voyageconnect.voyage.VoyageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.voyageconnect.voyage.Voyage;
import com.voyageconnect.user.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

public class BookingConcurrencyIT extends AbstractIntegrationTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private VoyageRepository voyageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    private Voyage voyage;
    private User user1;
    private User user2;

    @BeforeEach
    void setup() {
        user1 = new User(); user1.setUsername("u1"); user1.setEmail("u1@example.com"); user1.setPasswordHash("ph"); user1 = userRepository.save(user1);
        user2 = new User(); user2.setUsername("u2"); user2.setEmail("u2@example.com"); user2.setPasswordHash("ph"); user2 = userRepository.save(user2);

        voyage = new Voyage();
        voyage.setTitle("Concurrency Voyage");
        voyage.setType("CIRCUIT");
        voyage.setPrice(new BigDecimal("300.00"));
        voyage.setStartDate(LocalDate.of(2026,8,1));
        voyage.setEndDate(LocalDate.of(2026,8,8));
        voyage.setSeatsAvailable(1); // only 1 seat
        voyage = voyageRepository.save(voyage);
    }

    @Test
    void twoConcurrentReservations_oneSucceeds_otherFails() throws Exception {
        ExecutorService ex = Executors.newFixedThreadPool(2);
        CountDownLatch latch = new CountDownLatch(1);

        Callable<String> t1 = () -> {
            latch.await();
            try { bookingService.reserveVoyage(user1.getId(), voyage.getId()); return "OK"; }
            catch (Exception e) { return "FAIL:" + e.getClass().getSimpleName(); }
        };
        Callable<String> t2 = () -> {
            latch.await();
            try { bookingService.reserveVoyage(user2.getId(), voyage.getId()); return "OK"; }
            catch (Exception e) { return "FAIL:" + e.getClass().getSimpleName(); }
        };

        List<Callable<String>> tasks = List.of(t1, t2);
        List<Future<String>> futures = new ArrayList<>();
        tasks.forEach(task -> futures.add(ex.submit(task)));
        latch.countDown(); // start

        int success = 0; int fail = 0;
        for (Future<String> f : futures) {
            String r = f.get();
            if (r.equals("OK")) success++; else fail++;
        }

        assertEquals(1, success);
        assertEquals(1, fail);

        Voyage vFinal = voyageRepository.findById(voyage.getId()).orElseThrow();
        assertEquals(0, vFinal.getSeatsAvailable());
    }
}
