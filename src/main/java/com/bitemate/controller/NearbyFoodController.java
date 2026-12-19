package com.bitemate.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class NearbyFoodController {

    private final String placesApiKey;

    public NearbyFoodController(@Value("${GOOGLE_PLACES_API_KEY:}") String placesApiKey) {
        this.placesApiKey = placesApiKey;
    }

    @GetMapping("/nearby-food")
    public String nearbyFood(Model model, HttpSession session) {
        if (!(session.getAttribute("userId") instanceof Long)) return "redirect:/login";
        model.addAttribute("userName", session.getAttribute("userName"));
        model.addAttribute("placesConfigured", !placesApiKey.isBlank());
        return "nearby-food";
    }
}
