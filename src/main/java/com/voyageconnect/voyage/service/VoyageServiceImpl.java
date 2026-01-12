package com.voyageconnect.voyage.service;

import com.voyageconnect.common.exception.NotFoundException;
import com.voyageconnect.voyage.Voyage;
import com.voyageconnect.voyage.VoyageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Implementation of business logic for Voyages (search, retrieval).
 */
@Service
public class VoyageServiceImpl implements VoyageService {

    private final VoyageRepository voyageRepository;

    public VoyageServiceImpl(VoyageRepository voyageRepository) {
        this.voyageRepository = voyageRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Voyage> search(String city, LocalDate from, LocalDate to, BigDecimal maxPrice) {
        if (city == null || from == null || to == null) {
            return Collections.emptyList();
        }
        List<Voyage> results = voyageRepository.findByDestination_CityIgnoreCaseAndStartDateBetween(city, from, to);
        if (maxPrice != null) {
            results = results.stream().filter(v -> v.getPrice().compareTo(maxPrice) <= 0).collect(java.util.stream.Collectors.toList());
        }
        return results;
    }

    @Override
    @Transactional(readOnly = true)
    public Voyage findById(Long id) {
        Optional<Voyage> v = voyageRepository.findById(id);
        return v.orElseThrow(() -> new NotFoundException("Voyage not found: " + id));
    }
}