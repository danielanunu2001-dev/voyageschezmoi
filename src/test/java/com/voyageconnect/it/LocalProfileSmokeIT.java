package com.voyageconnect.it;

import com.voyageconnect.api.VoyageRestController;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
public class LocalProfileSmokeIT {

    @Autowired
    private VoyageRestController voyageRestController;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private com.voyageconnect.voyage.DestinationRepository destinationRepository;

    @Autowired
    private com.voyageconnect.voyage.VoyageRepository voyageRepository;

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void contextLoads_andSeedsArePresent_andApiReturnsVoyages() throws Exception {
        // bean is present
        assertThat(voyageRestController).isNotNull();

        // repository-level checks for seeds
        long destCount = destinationRepository.count();
        long voyageCount = voyageRepository.count();
        assertThat(destCount).isGreaterThanOrEqualTo(3);
        assertThat(voyageCount).isGreaterThanOrEqualTo(4);

        // Query for Paris voyage (should be seeded)
        ResponseEntity<String> respParis = restTemplate.getForEntity("/api/voyages?dest=Paris&from=2026-06-01&to=2026-06-10", String.class);
        assertThat(respParis.getStatusCode().is2xxSuccessful()).isTrue();
        JsonNode rootParis = mapper.readTree(respParis.getBody());
        assertThat(rootParis.isArray()).isTrue();
        assertThat(rootParis.size()).isGreaterThanOrEqualTo(1);
        boolean foundParis = false;
        for (JsonNode node : rootParis) {
            if (node.hasNonNull("title") && "Paris Week-end".equals(node.get("title").asText())) {
                foundParis = true;
                // price > 0
                if (node.hasNonNull("price")) {
                    BigDecimal price = new BigDecimal(node.get("price").asText());
                    assertThat(price).isGreaterThan(BigDecimal.ZERO);
                }
            }
        }
        assertThat(foundParis).isTrue();

        // Query for Barcelone voyage (should be seeded)
        ResponseEntity<String> respBar = restTemplate.getForEntity("/api/voyages?dest=Barcelone&from=2026-07-01&to=2026-07-10", String.class);
        assertThat(respBar.getStatusCode().is2xxSuccessful()).isTrue();
        JsonNode rootBar = mapper.readTree(respBar.getBody());
        assertThat(rootBar.isArray()).isTrue();
        boolean foundBar = false;
        for (JsonNode node : rootBar) {
            if (node.hasNonNull("title") && "Barcelone Soleil".equals(node.get("title").asText())) {
                foundBar = true;
            }
        }
        assertThat(foundBar).isTrue();
    }
}
