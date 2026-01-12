package com.voyageconnect.voyage;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface VoyageRepository extends JpaRepository<Voyage, Long> {
    List<Voyage> findByDestination_CityIgnoreCaseAndStartDateBetween(String city, LocalDate from, LocalDate to);
}