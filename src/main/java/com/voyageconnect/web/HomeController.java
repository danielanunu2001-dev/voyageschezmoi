package com.voyageconnect.web;

import com.voyageconnect.voyage.Voyage;
import com.voyageconnect.voyage.service.VoyageService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    private final VoyageService voyageService;

    public HomeController(VoyageService voyageService) {
        this.voyageService = voyageService;
    }

    @GetMapping({"/", "/index"})
    public String index(Model model) {
        // show latest voyages (placeholder: empty search)
        List<Voyage> voyages = voyageService.search("Paris", null, null, null);
        model.addAttribute("voyages", voyages);
        return "index";
    }
}