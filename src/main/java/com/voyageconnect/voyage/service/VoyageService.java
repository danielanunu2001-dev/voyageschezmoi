package com.voyageconnect.voyage.service;

import com.voyageconnect.voyage.Voyage;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface VoyageService {
    List<Voyage> search(String city, LocalDate from, LocalDate to, BigDecimal maxPrice);
    Voyage findById(Long id);
}