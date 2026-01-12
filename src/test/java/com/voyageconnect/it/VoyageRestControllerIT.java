package com.voyageconnect.it;

import com.voyageconnect.voyage.DestinationRepository;
import com.voyageconnect.voyage.VoyageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.voyageconnect.voyage.Destination;
import com.voyageconnect.voyage.Voyage;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@AutoConfigureMockMvc
public class VoyageRestControllerIT extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VoyageRepository voyageRepository;

    @Autowired
    private DestinationRepository destinationRepository;

    private Destination dest;

    @BeforeEach
    void setup() {
        dest = new Destination("TestCountry","TestCity");
        dest.setDescription("desc");
        dest = destinationRepository.save(dest);

        Voyage v = new Voyage();
        v.setTitle("IT Voyage");
        v.setType("CIRCUIT");
        v.setPrice(new BigDecimal("123.45"));
        v.setStartDate(LocalDate.of(2026,6,1));
        v.setEndDate(LocalDate.of(2026,6,10));
        v.setSeatsAvailable(5);
        v.setDestination(dest);
        voyageRepository.save(v);
    }

    @Test
    void searchByCity_returnsResults() throws Exception {
        mockMvc.perform(get("/api/voyages?dest=TestCity&from=2026-06-01&to=2026-06-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("IT Voyage"));
    }
}
