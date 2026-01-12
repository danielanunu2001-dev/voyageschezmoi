package com.voyageconnect.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.voyageconnect.api.mapper.VoyageMapper;
import com.voyageconnect.voyage.Voyage;
import com.voyageconnect.voyage.service.VoyageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = VoyageRestController.class)
@org.springframework.context.annotation.Import(VoyageMapperTestConfig.class)
class VoyageRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VoyageService voyageService;


    @BeforeEach
    void setUp() {
    }

    @Test
    void search_returnsJson() throws Exception {
        Voyage v = new Voyage();
        v.setId(1L);
        v.setTitle("Test Voyage");
        v.setPrice(new BigDecimal("100.00"));
        v.setStartDate(LocalDate.of(2026,6,1));
        when(voyageService.search(any(), any(), any(), any())).thenReturn(List.of(v));

        mockMvc.perform(get("/api/voyages?dest=Paris&from=2026-06-01&to=2026-06-10").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("test").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }
}
