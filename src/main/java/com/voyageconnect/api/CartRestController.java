package com.voyageconnect.api;

import com.voyageconnect.api.dto.CartAddRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/panier")
public class CartRestController {

    private static final String SESSION_CART = "CART";

    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@Valid @RequestBody CartAddRequest req, HttpSession session) {
        List<Long> cart = (List<Long>) session.getAttribute(SESSION_CART);
        if (cart == null) { cart = new ArrayList<>(); }
        cart.add(req.getVoyageId());
        session.setAttribute(SESSION_CART, cart);
        return ResponseEntity.ok(cart);
    }

    @GetMapping
    public ResponseEntity<?> getCart(HttpSession session) {
        List<Long> cart = (List<Long>) session.getAttribute(SESSION_CART);
        if (cart == null) cart = new ArrayList<>();
        return ResponseEntity.ok(cart);
    }
}
