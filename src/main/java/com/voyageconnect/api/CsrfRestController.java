package com.voyageconnect.api;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/csrf")
public class CsrfRestController {

    @GetMapping
    public Map<String, String> csrf(HttpServletRequest request) {
        Map<String,String> map = new HashMap<>();
        Object token = request.getAttribute("_csrf");
        if (token != null) {
            // The actual CsrfToken has methods; stringify token for now
            map.put("_csrf", token.toString());
        }
        return map;
    }
}
