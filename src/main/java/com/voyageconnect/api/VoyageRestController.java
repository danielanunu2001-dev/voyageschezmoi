package com.voyageconnect.api;

import com.voyageconnect.api.dto.VoyageDto;
import com.voyageconnect.api.mapper.VoyageMapper;
import com.voyageconnect.voyage.Voyage;
import com.voyageconnect.voyage.service.VoyageService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/voyages")
public class VoyageRestController {

    private final VoyageService voyageService;
    private final VoyageMapper mapper;

    public VoyageRestController(VoyageService voyageService, VoyageMapper mapper) {
        this.voyageService = voyageService;
        this.mapper = mapper;
    }

    @GetMapping
    public List<VoyageDto> search(@RequestParam(name = "dest", required = false) String dest,
                                  @RequestParam(name = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                  @RequestParam(name = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                  @RequestParam(name = "maxPrice", required = false) BigDecimal maxPrice) {
        List<Voyage> results = voyageService.search(dest, from, to, maxPrice);
        return results.stream().map(mapper::toDto).collect(Collectors.toList());
    }
}
