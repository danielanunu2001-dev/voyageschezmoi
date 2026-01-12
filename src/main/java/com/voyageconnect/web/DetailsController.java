package com.voyageconnect.web;

import com.voyageconnect.voyage.Voyage;
import com.voyageconnect.voyage.service.VoyageService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class DetailsController {

    private final VoyageService voyageService;

    public DetailsController(VoyageService voyageService) {
        this.voyageService = voyageService;
    }

    @GetMapping("/details/{id}")
    public String details(@PathVariable Long id, Model model) {
        Voyage v = voyageService.findById(id);
        model.addAttribute("voyage", v);
        return "search/details";
    }
}