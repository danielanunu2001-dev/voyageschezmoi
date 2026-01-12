package com.voyageconnect.voyage.service;

import com.voyageconnect.voyage.Destination;
import com.voyageconnect.voyage.Voyage;
import com.voyageconnect.voyage.VoyageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VoyageServiceTest {

    private VoyageRepository voyageRepository;
    private VoyageServiceImpl voyageService;

    @BeforeEach
    void setUp() {
        voyageRepository = mock(VoyageRepository.class);
        voyageService = new VoyageServiceImpl(voyageRepository);
    }

    @Test
    void search_filtersByCityAndDateAndPrice() {
        Destination d = new Destination("France", "Paris");
        Voyage v = new Voyage();
        v.setId(1L);
        v.setDestination(d);
        v.setPrice(new BigDecimal("300.00"));
        v.setStartDate(LocalDate.of(2026,6,5));

        when(voyageRepository.findByDestination_CityIgnoreCaseAndStartDateBetween(eq("Paris"), any(), any()))
                .thenReturn(List.of(v));

        List<Voyage> results = voyageService.search("Paris", LocalDate.of(2026,6,1), LocalDate.of(2026,6,10), new BigDecimal("350.00"));
        assertEquals(1, results.size());

        // price filter
        results = voyageService.search("Paris", LocalDate.of(2026,6,1), LocalDate.of(2026,6,10), new BigDecimal("250.00"));
        assertEquals(0, results.size());
    }

    @Test
    void findById_notFound() {
        when(voyageRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> voyageService.findById(99L));
    }
}