package com.voyageconnect.web;

import com.voyageconnect.voyage.Voyage;
import com.voyageconnect.voyage.service.VoyageService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
public class SearchController {

    private final VoyageService voyageService;

    public SearchController(VoyageService voyageService) {
        this.voyageService = voyageService;
    }

    @GetMapping("/search")
    public String search(@RequestParam(name = "city", required = false) String city,
                         @RequestParam(name = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                         @RequestParam(name = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                         @RequestParam(name = "maxPrice", required = false) BigDecimal maxPrice,
                         Model model) {
        List<Voyage> results = voyageService.search(city, from, to, maxPrice);
        model.addAttribute("results", results);
        return "search/list";
    }
}